package app.dadsidekick.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.dadsidekick.capture.ItemFactory
import app.dadsidekick.data.Item
import app.dadsidekick.data.ItemRepository
import app.dadsidekick.parse.DueFormatter
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime

data class HomeRow(val item: Item, val dueLabel: String?, val overdue: Boolean)

class HomeViewModel(private val repo: ItemRepository) : ViewModel() {

    /** Re-labels once a minute so "Today 3pm" turns into "Overdue" without reopening the app. */
    private val minuteTicks = flow {
        while (true) {
            emit(Unit)
            delay(60_000)
        }
    }

    val rows: StateFlow<List<HomeRow>> = combine(repo.observeOpen(), minuteTicks) { items, _ ->
        val now = LocalDateTime.now()
        items.map { item ->
            val due = ItemFactory.dueLocal(item)
            HomeRow(
                item = item,
                dueLabel = due?.let { DueFormatter.label(it, item.hasTime, now) },
                overdue = due != null && DueFormatter.isOverdue(due, item.hasTime, now),
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addSpoken(text: String, onAdded: (Item) -> Unit) {
        val item = ItemFactory.fromSpeech(text)
        viewModelScope.launch {
            repo.save(item)
            onAdded(item)
        }
    }

    fun setDone(id: String, done: Boolean) {
        viewModelScope.launch { repo.setDone(id, done) }
    }

    /** Saving an edit clears the alert marker, so a changed deadline can be alerted again. */
    fun save(item: Item) {
        viewModelScope.launch { repo.save(item.copy(alertedAt = null)) }
    }

    fun delete(id: String) {
        viewModelScope.launch { repo.delete(id) }
    }

    companion object {
        fun factory(repo: ItemRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { HomeViewModel(repo) }
        }
    }
}
