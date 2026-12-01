package app.dadsidekick.data

import android.content.Context

/**
 * The three people the app is about. Entered on first launch and kept only on the phone,
 * so no real names live in the code.
 */
data class Household(val plannerName: String, val doerName: String, val babyName: String)

enum class Role { PLANNER, DOER }

class HouseholdStore(context: Context) {
    private val prefs = context.getSharedPreferences("household", Context.MODE_PRIVATE)

    fun load(): Household? {
        val planner = prefs.getString(KEY_PLANNER, null) ?: return null
        val doer = prefs.getString(KEY_DOER, null) ?: return null
        val baby = prefs.getString(KEY_BABY, null) ?: return null
        return Household(planner, doer, baby)
    }

    fun save(household: Household) {
        prefs.edit()
            .putString(KEY_PLANNER, household.plannerName)
            .putString(KEY_DOER, household.doerName)
            .putString(KEY_BABY, household.babyName)
            .apply()
    }

    var role: Role
        get() = runCatching { Role.valueOf(prefs.getString(KEY_ROLE, Role.DOER.name)!!) }.getOrDefault(Role.DOER)
        set(value) { prefs.edit().putString(KEY_ROLE, value.name).apply() }

    var seeded: Boolean
        get() = prefs.getBoolean(KEY_SEEDED, false)
        set(value) { prefs.edit().putBoolean(KEY_SEEDED, value).apply() }

    private companion object {
        const val KEY_PLANNER = "planner"
        const val KEY_DOER = "doer"
        const val KEY_BABY = "baby"
        const val KEY_ROLE = "role"
        const val KEY_SEEDED = "seeded_need_to_know"
    }
}
