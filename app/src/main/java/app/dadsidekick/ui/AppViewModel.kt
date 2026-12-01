package app.dadsidekick.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.dadsidekick.alerts.AlertWorker
import app.dadsidekick.alerts.Notifications
import app.dadsidekick.capture.ItemFactory
import app.dadsidekick.data.Category
import app.dadsidekick.data.Household
import app.dadsidekick.data.HouseholdStore
import app.dadsidekick.data.InfoEntry
import app.dadsidekick.data.Item
import app.dadsidekick.data.ItemRepository
import app.dadsidekick.data.Message
import app.dadsidekick.data.Role
import app.dadsidekick.data.Urgency
import app.dadsidekick.logic.Categoriser
import app.dadsidekick.logic.Mood
import app.dadsidekick.logic.MoodEngine
import app.dadsidekick.parse.DateReader
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime

data class UiState(
    val household: Household? = null,
    val role: Role = Role.DOER,
    val items: List<Item> = emptyList(),
    val messages: Map<String, List<Message>> = emptyMap(),
    val info: List<InfoEntry> = emptyList(),
    val moods: List<Mood> = emptyList(),
    val nowMillis: Long = System.currentTimeMillis(),
    val loaded: Boolean = false,
)

/** What a voice or typed note turns into before it is saved, so the person can check it. */
data class Draft(val text: String, val dueAt: Long?, val hasTime: Boolean, val category: Category, val info: String?)

class AppViewModel(
    private val repo: ItemRepository,
    private val store: HouseholdStore,
    private val appContext: Context,
) : ViewModel() {

    private val household = MutableStateFlow(store.load())
    private val role = MutableStateFlow(store.role)

    /** Re-checks once a minute so labels and moods move on without reopening the app. */
    private val minuteTicks = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(60_000)
        }
    }

    private val data = combine(repo.observeItems(), repo.observeMessages(), repo.observeInfo()) { items, msgs, info ->
        Triple(items, msgs.groupBy { it.itemId }, info)
    }

    val state: StateFlow<UiState> = combine(data, household, role, minuteTicks) { (items, msgs, info), h, r, now ->
        UiState(
            household = h, role = r, items = items, messages = msgs, info = info,
            moods = if (h != null) MoodEngine.moods(items, now, h, r) else emptyList(),
            nowMillis = now, loaded = true,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    fun saveHousehold(h: Household) {
        store.save(h)
        household.value = h
    }

    fun setRole(r: Role) {
        store.role = r
        role.value = r
    }

    /** Reads a spoken or typed note: title, due date, best-guess category and any Need-to-know match. */
    fun draft(raw: String, fromPlanner: Boolean): Draft {
        val h = household.value
        val parsed = DateReader.parse(raw, LocalDateTime.now())
        val partner = if (fromPlanner) h?.doerName.orEmpty() else h?.plannerName.orEmpty()
        return Draft(
            text = parsed.title,
            dueAt = parsed.due?.let(ItemFactory::toMillis),
            hasTime = parsed.hasTime,
            category = Categoriser.guess(raw, h?.babyName.orEmpty(), partner, fromPlanner),
            info = Categoriser.matchInfo(raw, state.value.info),
        )
    }

    /** Saves the task and returns it, so the screen can offer Undo. */
    fun send(draft: Draft, fromPlanner: Boolean, urgency: Urgency?): Item {
        val item = Item(
            text = draft.text, dueAt = draft.dueAt, hasTime = draft.hasTime, fromPlanner = fromPlanner,
            category = draft.category, urgency = if (fromPlanner) urgency ?: Urgency.SOON else null, info = draft.info,
        )
        viewModelScope.launch {
            repo.save(item)
            AlertWorker.checkSoon(appContext) // an urgent item is nudged straight away
        }
        return item
    }

    fun setDone(id: String, done: Boolean) = launch { repo.setDone(id, done) }
    fun delete(id: String) = launch { repo.delete(id) }
    fun ask(id: String, question: String) = launch { repo.ask(id, question) }
    fun answer(id: String, reply: String) = launch { repo.answer(id, reply) }
    fun saveInfo(entry: InfoEntry) = launch { repo.saveInfo(entry) }
    fun deleteInfo(id: String) = launch { repo.deleteInfo(id) }

    // ----- Missed urgent deadline: the planner's three choices -----

    fun moveToTomorrow(item: Item) = launch {
        val base = maxOf(item.dueAt ?: System.currentTimeMillis(), System.currentTimeMillis())
        repo.save(item.copy(dueAt = base + DAY, missedPrompted = false, nudges = 0, lastNudgeAt = null))
    }

    fun takeItOver(item: Item) = launch { repo.setDone(item.id, true) }

    fun nudgeAgain(item: Item) = launch {
        val h = household.value ?: return@launch
        if (Notifications.canPost(appContext)) Notifications.showDoerNudge(appContext, listOf(item), h)
        repo.markNudged(item.id, System.currentTimeMillis())
    }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    companion object {
        private const val DAY = 24 * 3_600_000L

        fun factory(repo: ItemRepository, store: HouseholdStore, context: Context): ViewModelProvider.Factory =
            viewModelFactory { initializer { AppViewModel(repo, store, context.applicationContext) } }
    }
}
