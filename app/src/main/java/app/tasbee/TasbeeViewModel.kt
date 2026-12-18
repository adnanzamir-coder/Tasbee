package app.tasbee

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import app.tasbee.data.Countable
import app.tasbee.data.Library
import app.tasbee.data.Routine
import java.time.LocalDate

enum class Tab { Counter, Dhikr, Surahs }

class TasbeeViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("tasbee", Context.MODE_PRIVATE)
    private val haptics = Haptics(app)

    var itemKey by mutableStateOf(
        prefs.getString(K_ITEM, null)?.takeIf { Library.find(it) != null } ?: Library.default.key
    )
        private set
    var count by mutableIntStateOf(prefs.getInt(K_COUNT, 0))
        private set
    var target by mutableIntStateOf(prefs.getInt(K_TARGET, Library.default.target))
        private set
    var rounds by mutableIntStateOf(prefs.getInt(K_ROUNDS, 0))
        private set
    var todayTotal by mutableIntStateOf(prefs.getInt(K_TODAY, 0))
        private set
    var allTimeTotal by mutableLongStateOf(prefs.getLong(K_ALL_TIME, 0L))
        private set
    var routineId by mutableStateOf(prefs.getString(K_ROUTINE, null)?.takeIf { Library.routine(it) != null })
        private set
    var routineStep by mutableIntStateOf(prefs.getInt(K_STEP, 0))
        private set

    /** Set when a routine has just been finished, to show a short congratulation. */
    var completedRoutine by mutableStateOf<Routine?>(null)
        private set

    var vibrate by mutableStateOf(prefs.getBoolean(K_VIBRATE, true))
        private set
    var keepScreenOn by mutableStateOf(prefs.getBoolean(K_SCREEN_ON, false))
        private set
    var volumeKeys by mutableStateOf(prefs.getBoolean(K_VOLUME_KEYS, false))
        private set

    var tab by mutableStateOf(Tab.Counter)
    var openPassageId by mutableStateOf<String?>(null)
    var tipIndex by mutableIntStateOf(Library.tipOfTheDay())
        private set

    private var day = prefs.getLong(K_DAY, LocalDate.now().toEpochDay())

    val item: Countable get() = Library.find(itemKey) ?: Library.default
    val routine: Routine? get() = Library.routine(routineId)
    val tip: Countable get() = Library.tips[tipIndex % Library.tips.size]

    init {
        rollDay()
    }

    fun increment() {
        rollDay()
        val active = routine
        // In free counting a full round stays on screen until the next tap starts a new one.
        if (active == null && target > 0 && count >= target) count = 0
        count += 1
        todayTotal += 1
        allTimeTotal += 1
        completedRoutine = null

        if (target > 0 && count == target) {
            if (active == null) {
                rounds += 1
                buzz { roundComplete() }
            } else if (routineStep + 1 < active.steps.size) {
                routineStep += 1
                val step = active.steps[routineStep]
                itemKey = step.key
                target = step.target
                count = 0
                rounds = 0
                buzz { roundComplete() }
            } else {
                routineId = null
                routineStep = 0
                rounds = 1
                completedRoutine = active
                buzz { finished() }
            }
        } else {
            buzz { tick() }
        }
        save()
    }

    fun undo() {
        if (count <= 0) return
        if (routine == null && target > 0 && count == target && rounds > 0) rounds -= 1
        count -= 1
        todayTotal = (todayTotal - 1).coerceAtLeast(0)
        allTimeTotal = (allTimeTotal - 1).coerceAtLeast(0)
        save()
    }

    fun reset() {
        count = 0
        rounds = 0
        completedRoutine = null
        save()
    }

    fun changeTarget(value: Int) {
        target = value.coerceAtLeast(0)
        save()
    }

    /** Count something new from the list or a tip. */
    fun select(countable: Countable) {
        routineId = null
        routineStep = 0
        itemKey = countable.key
        target = countable.target
        count = 0
        rounds = 0
        completedRoutine = null
        openPassageId = null
        tab = Tab.Counter
        save()
    }

    fun startRoutine(r: Routine) {
        val first = r.steps.first()
        routineId = r.id
        routineStep = 0
        itemKey = first.key
        target = first.target
        count = 0
        rounds = 0
        completedRoutine = null
        openPassageId = null
        tab = Tab.Counter
        save()
    }

    fun endRoutine() {
        routineId = null
        routineStep = 0
        save()
    }

    fun dismissCompleted() {
        completedRoutine = null
    }

    fun nextTip() {
        tipIndex = (tipIndex + 1) % Library.tips.size
    }

    fun openPassage(id: String) {
        openPassageId = id
        tab = Tab.Surahs
    }

    fun updateVibrate(on: Boolean) {
        vibrate = on
        save()
    }

    fun updateKeepScreenOn(on: Boolean) {
        keepScreenOn = on
        save()
    }

    fun updateVolumeKeys(on: Boolean) {
        volumeKeys = on
        save()
    }

    /** Volume buttons count only while the counter is on screen. */
    fun volumeKeysActive(): Boolean = volumeKeys && tab == Tab.Counter

    private fun rollDay() {
        val today = LocalDate.now().toEpochDay()
        if (today != day) {
            day = today
            todayTotal = 0
            save()
        }
    }

    private inline fun buzz(block: Haptics.() -> Unit) {
        if (vibrate) haptics.block()
    }

    private fun save() {
        prefs.edit()
            .putString(K_ITEM, itemKey)
            .putInt(K_COUNT, count)
            .putInt(K_TARGET, target)
            .putInt(K_ROUNDS, rounds)
            .putInt(K_TODAY, todayTotal)
            .putLong(K_ALL_TIME, allTimeTotal)
            .putLong(K_DAY, day)
            .putString(K_ROUTINE, routineId)
            .putInt(K_STEP, routineStep)
            .putBoolean(K_VIBRATE, vibrate)
            .putBoolean(K_SCREEN_ON, keepScreenOn)
            .putBoolean(K_VOLUME_KEYS, volumeKeys)
            .apply()
    }

    private companion object {
        const val K_ITEM = "item"
        const val K_COUNT = "count"
        const val K_TARGET = "target"
        const val K_ROUNDS = "rounds"
        const val K_TODAY = "today_total"
        const val K_ALL_TIME = "all_time_total"
        const val K_DAY = "day"
        const val K_ROUTINE = "routine"
        const val K_STEP = "routine_step"
        const val K_VIBRATE = "vibrate"
        const val K_SCREEN_ON = "keep_screen_on"
        const val K_VOLUME_KEYS = "volume_keys"
    }
}
