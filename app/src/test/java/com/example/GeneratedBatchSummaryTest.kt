package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.GeneratedBatchEntity
import com.example.data.local.fromCards
import com.example.data.model.UserManagerUser
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GeneratedBatchSummaryTest {

    @Test
    fun `summaries carry metadata without cards and getById loads one batch`() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
            val cards = listOf(
                UserManagerUser(
                    username = "1001", password = "secret1",
                    profile = "1M", comment = "",
                ),
                UserManagerUser(
                    username = "1002", password = "secret2",
                    profile = "1M", comment = "",
                ),
            )
            db.generatedBatchDao().insert(
                GeneratedBatchEntity.fromCards(
                    batchId = "B1", routerKey = "rk1:test",
                    date = "2026/12/25 21:00", profileName = "1M",
                    pricePerCard = 100, prefix = "A",
                    routerHost = "192.168.1.1", cards = cards,
                    createdAtEpochMs = 123L, printedAtEpochMs = 456L,
                )
            )
            val summaries = db.generatedBatchDao()
                .getForRouterSummaries("rk1:test").first()
            assertEquals(1, summaries.size)
            assertEquals("B1", summaries[0].batchId)
            assertEquals(2, summaries[0].count)
            assertEquals(456L, summaries[0].printedAtEpochMs)
            // On-demand single-batch load still returns the entity.
            assertEquals(
                "B1",
                db.generatedBatchDao().getById("B1")?.batchId,
            )
            assertEquals(
                0,
                db.generatedBatchDao().countLegacy("legacy:%"),
            )
            db.close()
        }
}
