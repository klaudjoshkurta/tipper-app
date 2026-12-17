package com.klaudjoshkurta.tipper.fakes

import com.klaudjoshkurta.tipper.domain.model.TipRecord
import com.klaudjoshkurta.tipper.domain.model.UserPreferences
import com.klaudjoshkurta.tipper.domain.repository.TipRepository
import com.klaudjoshkurta.tipper.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

class FakeTipRepository : TipRepository {
    private val records = MutableStateFlow<List<TipRecord>>(emptyList())
    private var nextId = 1L

    override fun observeRecentTips(limit: Int): Flow<List<TipRecord>> {
        return records.map { list ->
            list.sortedByDescending { it.createdAtMillis }.take(limit)
        }
    }

    override suspend fun saveTip(record: TipRecord): Long {
        val id = if (record.id == 0L) nextId++ else record.id
        records.value = records.value + record.copy(id = id)
        return id
    }

    override suspend fun deleteTip(id: Long) {
        records.value = records.value.filterNot { it.id == id }
    }

    override suspend fun clearAllTips() {
        records.value = emptyList()
    }
}

class FakeUserPreferencesRepository(
    initial: UserPreferences = UserPreferences()
) : UserPreferencesRepository {
    private val prefs = MutableStateFlow(initial)

    override fun observePreferences(): Flow<UserPreferences> = prefs

    override suspend fun completeOnboarding(defaultTipPercent: Int) {
        prefs.value = UserPreferences(
            hasCompletedOnboarding = true,
            defaultTipPercent = defaultTipPercent
        )
    }

    override suspend fun updateDefaultTipPercent(defaultTipPercent: Int) {
        prefs.value = prefs.value.copy(defaultTipPercent = defaultTipPercent)
    }
}
