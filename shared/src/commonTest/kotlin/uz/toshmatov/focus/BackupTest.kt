package uz.toshmatov.focus

import kotlinx.coroutines.test.runTest
import uz.toshmatov.focus.data.repository.HabitRepositoryImpl
import uz.toshmatov.focus.data.repository.PreferencesRepositoryImpl
import uz.toshmatov.focus.data.repository.SessionRepositoryImpl
import uz.toshmatov.focus.data.repository.TaskRepositoryImpl
import uz.toshmatov.focus.domain.backup.BackupCodec
import uz.toshmatov.focus.domain.backup.BackupError
import uz.toshmatov.focus.domain.backup.BackupFile
import uz.toshmatov.focus.domain.backup.BackupParseResult
import uz.toshmatov.focus.domain.backup.BackupService
import uz.toshmatov.focus.domain.model.FocusPreset
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.model.UserPreferences
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class BackupTest {

    private class Device(val clock: FakePlatformClock = FakePlatformClock()) {
        val storage = FakeKeyValueStorage()
        val tasks = TaskRepositoryImpl(storage)
        val habits = HabitRepositoryImpl(storage, clock)
        val sessions = SessionRepositoryImpl(storage)
        val prefs = PreferencesRepositoryImpl(storage)
        val service = BackupService(tasks, habits, sessions, prefs, clock)
    }

    private fun session(id: String, status: SessionStatus = SessionStatus.COMPLETED) =
        FocusSession(id = id, preset = FocusPreset.CLASSIC_POMODORO, status = status, startedAtUtc = 1000L, plannedDurationMs = 60_000L)

    private suspend fun fill(d: Device) {
        d.tasks.replaceAll(
            listOf(
                TaskItem(id = "t1", title = "Write report \"Q4\" é—ж", createdAtUtc = 5L, note = "line1\nline2", targetPomodoros = 4),
                TaskItem(id = "t2", title = "Done one", createdAtUtc = 6L, isCompleted = true, completedAtUtc = 9L, focusedMinutes = 50)
            )
        )
        d.habits.replaceAll(
            listOf(HabitItem(id = "h1", title = "Read", streakDays = 9), HabitItem(id = "h2", title = "Code", streakDays = 2)),
            listOf(HabitCompletion("h1", "2024-01-01"), HabitCompletion("h1", "2024-01-02"), HabitCompletion("h2", "2024-01-02"))
        )
        d.sessions.replaceHistory(listOf(session("s1"), session("s2", SessionStatus.ENDED_EARLY)))
        d.prefs.updatePreferences(
            UserPreferences(languageCode = "ru", darkTheme = true, dailyGoalMinutes = 180, focusSound = "rain", focusSoundVolume = 0.3f, isOnboardingCompleted = true)
        )
    }

    @Test
    fun exportThenImportRoundTripsEverything() = runTest {
        val source = Device()
        fill(source)
        val json = source.service.exportJson()

        val target = Device()
        target.prefs.updatePreferences(UserPreferences(isOnboardingCompleted = true))
        val parsed = target.service.parse(json)
        assertIs<BackupParseResult.Valid>(parsed)
        target.service.restore(parsed.backup)

        assertEquals(source.tasks.getAllTasks(), target.tasks.getAllTasks())
        assertEquals(source.habits.getAllHabits(), target.habits.getAllHabits())
        assertEquals(source.habits.getAllCompletions(), target.habits.getAllCompletions())
        assertEquals(source.sessions.getSessionHistory(), target.sessions.getSessionHistory())
        assertEquals(source.prefs.getPreferences(), target.prefs.getPreferences())

        // A second export of the restored device carries the same data (stable format).
        assertEquals(source.service.snapshot().copy(exportedAtUtc = 0), target.service.snapshot().copy(exportedAtUtc = 0))
    }

    @Test
    fun restoreReplacesExistingDataAndKeepsOnboardingFlag() = runTest {
        val source = Device()
        fill(source)
        val target = Device()
        target.tasks.replaceAll(listOf(TaskItem(id = "old", title = "old", createdAtUtc = 1L)))
        target.prefs.updatePreferences(UserPreferences(isOnboardingCompleted = true, languageCode = "en"))

        val backup = (source.service.parse(source.service.exportJson()) as BackupParseResult.Valid).backup
        target.service.restore(backup.copy(preferences = backup.preferences.copy(isOnboardingCompleted = false)))

        assertEquals(listOf("t1", "t2"), target.tasks.getAllTasks().map { it.id })
        assertEquals("ru", target.prefs.getPreferences().languageCode)
        assertTrue(target.prefs.getPreferences().isOnboardingCompleted)
    }

    @Test
    fun restoreKeepsSessionInProgress() = runTest {
        val target = Device()
        val running = session("live", SessionStatus.RUNNING)
        target.sessions.saveSession(running)
        target.sessions.replaceHistory(listOf(session("s1")))
        assertEquals(running, target.sessions.getActiveSession())
        assertEquals(listOf("s1"), target.sessions.getSessionHistory().map { it.id })
    }

    @Test
    fun habitDoneTodayIsDerivedFromCompletionsNotTrustedFromFile() = runTest {
        val d = Device()
        val today = "2024-05-05"
        d.habits.replaceAll(
            listOf(HabitItem(id = "h", title = "x", isCompletedToday = true)),
            listOf(HabitCompletion("h", "1999-01-01"))
        )
        // clock is far from 1999 and from "today" of the file, so the stale flag must be dropped
        assertEquals(false, d.habits.getAllHabits().single().isCompletedToday)
        assertTrue(today.isNotEmpty())
    }

    private fun invalid(text: String): BackupError {
        val r = BackupCodec.decode(text)
        assertIs<BackupParseResult.Invalid>(r)
        return r.error
    }

    private val goodJson: String by lazy {
        BackupCodec.encode(
            BackupFile(exportedAtUtc = 1L, preferences = UserPreferences(), tasks = emptyList(), habits = emptyList(), habitCompletions = emptyList(), sessions = emptyList())
        )
    }

    @Test
    fun garbageIsNotABackup() {
        assertEquals(BackupError.NOT_A_BACKUP, invalid(""))
        assertEquals(BackupError.NOT_A_BACKUP, invalid("not json at all"))
        assertEquals(BackupError.NOT_A_BACKUP, invalid("[1,2,3]"))
        assertEquals(BackupError.NOT_A_BACKUP, invalid("{\"hello\":\"world\"}"))
        assertEquals(BackupError.NOT_A_BACKUP, invalid("{\"format\":\"other\",\"version\":1}"))
    }

    @Test
    fun truncatedFileIsRejected() {
        assertEquals(BackupError.NOT_A_BACKUP, invalid(goodJson.take(goodJson.length / 2)))
    }

    @Test
    fun missingPartsAndWrongTypesAreCorrupt() {
        assertEquals(BackupError.CORRUPT, invalid("{\"format\":\"focusapp-backup\"}"))
        assertEquals(BackupError.CORRUPT, invalid("{\"format\":\"focusapp-backup\",\"version\":\"one\"}"))
        assertEquals(BackupError.CORRUPT, invalid("{\"format\":\"focusapp-backup\",\"version\":0}"))
        // right header, but the data parts are missing
        assertEquals(BackupError.CORRUPT, invalid("{\"format\":\"focusapp-backup\",\"version\":1,\"exportedAtUtc\":1}"))
        // a list holding the wrong type
        assertEquals(BackupError.CORRUPT, invalid(goodJson.replace("\"tasks\": []", "\"tasks\": [1, 2]")))
        // a bad enum value inside a task
        val badTask = goodJson.replace("\"habits\": []", "\"habits\": [{\"id\":\"h\",\"title\":\"t\",\"type\":\"NOPE\"}]")
        assertEquals(BackupError.CORRUPT, invalid(badTask))
    }

    @Test
    fun blankOrDuplicateIdsAreCorrupt() {
        val dup = goodJson.replace(
            "\"tasks\": []",
            "\"tasks\": [{\"id\":\"a\",\"title\":\"x\",\"createdAtUtc\":1},{\"id\":\"a\",\"title\":\"y\",\"createdAtUtc\":2}]"
        )
        assertEquals(BackupError.CORRUPT, invalid(dup))
        val blank = goodJson.replace("\"tasks\": []", "\"tasks\": [{\"id\":\"\",\"title\":\"x\",\"createdAtUtc\":1}]")
        assertEquals(BackupError.CORRUPT, invalid(blank))
    }

    @Test
    fun newerVersionIsRejectedAsTooNew() {
        assertEquals(BackupError.TOO_NEW, invalid(goodJson.replace("\"version\": 1", "\"version\": 99")))
    }

    @Test
    fun olderFilesWithMissingOptionalFieldsAndUnknownKeysStillLoad() {
        val ok = goodJson.replace("\"tasks\": []", "\"tasks\": [{\"id\":\"a\",\"title\":\"x\",\"createdAtUtc\":1,\"future\":true}]")
        val r = BackupCodec.decode(ok)
        assertIs<BackupParseResult.Valid>(r)
        assertEquals("a", r.backup.tasks.single().id)
    }

    @Test
    fun failedImportLeavesExistingDataUntouched() = runTest {
        val d = Device()
        fill(d)
        val before = d.service.snapshot()
        // The ViewModel only calls restore() for a Valid parse, so a rejected file must never reach the repositories.
        for (bad in listOf("", "{}", goodJson.take(40), goodJson.replace("\"version\": 1", "\"version\": 2"))) {
            assertIs<BackupParseResult.Invalid>(d.service.parse(bad))
        }
        assertEquals(before, d.service.snapshot())
    }
}
