package com.example

import com.example.data.Design
import com.example.data.DesignDao
import com.example.ui.viewmodel.DesignOperationFeedback
import com.example.ui.viewmodel.DesignsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * P1: DesignsViewModel races — draft survives DB emissions, deleting the
 * last design does not recreate a default, stale selection emissions are
 * cancelled, and save failure keeps the draft with honest feedback.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class P1DesignsViewModelTest {

    private class FakeDesignDao(initial: List<Design>) : DesignDao {
        val rows = MutableStateFlow(initial)
        var failNextInsert = false

        override fun getAllDesigns(): Flow<List<Design>> = rows
        override fun getDesignById(id: String): Flow<Design?> =
            rows.map { list -> list.firstOrNull { it.id == id } }

        override suspend fun insertDesign(design: Design) {
            if (failNextInsert) {
                failNextInsert = false
                throw IllegalStateException("disk full")
            }
            rows.update { list ->
                if (list.any { it.id == design.id }) {
                    list.map { if (it.id == design.id) design else it }
                } else list + design
            }
        }

        override suspend fun updateDesign(design: Design): Int {
            if (failNextInsert) {
                failNextInsert = false
                throw IllegalStateException("disk full")
            }
            if (rows.value.none { it.id == design.id }) return 0
            rows.update { list -> list.map { if (it.id == design.id) design else it } }
            return 1
        }
        override suspend fun updateBackground(
            id: String,
            bgOn: Boolean,
            bgUrl: String?,
            bgType: com.example.data.BackgroundType,
        ): Int {
            if (rows.value.none { it.id == id }) return 0
            rows.update { list ->
                list.map {
                    if (it.id == id) it.copy(bgOn = bgOn, bgUrl = bgUrl, bgType = bgType)
                    else it
                }
            }
            return 1
        }
        override suspend fun deleteDesign(design: Design) = deleteDesignById(design.id)
        override suspend fun deleteDesignById(id: String) {
            rows.update { list -> list.filter { it.id != id } }
        }
        override suspend fun getDesignCount(): Int = rows.value.size
    }

    private fun design(id: String, name: String = id) = Design(id = id, name = name)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `db emission does not wipe the draft`() = runTest {
        val dao = FakeDesignDao(listOf(design("d1", "one")))
        val vm = DesignsViewModel(dao)
        assertEquals("d1", vm.selectedDesign.value?.id)

        vm.updateDraft(design("d1", "my draft"))
        // Room re-emits (e.g. another write) while editing.
        dao.insertDesign(design("d1", "changed in db"))

        assertEquals("my draft", vm.draftDesign.value?.name)
        assertEquals("changed in db", vm.selectedDesign.value?.name)
        assertEquals("my draft", vm.getActiveDesign()?.name)
    }

    @Test
    fun `background save writes only background columns and keeps draft edits unsaved`() = runTest {
        val dao = FakeDesignDao(listOf(design("d1", "saved name")))
        val vm = DesignsViewModel(dao)
        // Unsaved draft edit that must NOT ride along with the background.
        vm.updateDraft(design("d1", "unsaved draft name"))

        vm.saveBackground(
            "d1", bgOn = true, bgUrl = "bg.png",
            bgType = com.example.data.BackgroundType.CUSTOM,
        )

        val row = dao.rows.value.single()
        assertEquals("saved name", row.name)
        assertEquals("bg.png", row.bgUrl)
        assertTrue(row.bgOn)
        // Draft keeps its unsaved edit; only its background fields follow.
        assertEquals("unsaved draft name", vm.draftDesign.value?.name)
        assertEquals("bg.png", vm.draftDesign.value?.bgUrl)
        assertEquals(DesignOperationFeedback.Saved("d1"), vm.feedback.value)

        // Deleted meanwhile: failure, no resurrection.
        vm.deleteDesign("d1")
        vm.saveBackground(
            "d1", bgOn = true, bgUrl = "bg2.png",
            bgType = com.example.data.BackgroundType.CUSTOM,
        )
        assertTrue(dao.rows.value.isEmpty())
        assertTrue(vm.feedback.value is DesignOperationFeedback.Failed)
    }

    @Test
    fun `deleting the last design stays deleted`() = runTest {
        val dao = FakeDesignDao(listOf(design("only")))
        val vm = DesignsViewModel(dao)

        vm.deleteDesign("only")

        assertTrue(vm.designs.value.isEmpty())
        assertNull(vm.selectedDesign.value)
        assertEquals(0, dao.getDesignCount()) // no default recreated
        assertEquals(DesignOperationFeedback.Deleted("only"), vm.feedback.value)
    }

    @Test
    fun `switching selection cancels stale emissions`() = runTest {
        val dao = FakeDesignDao(listOf(design("d1"), design("d2")))
        val vm = DesignsViewModel(dao)
        vm.selectDesign("d1")
        vm.updateDraft(design("d1", "draft of d1"))

        vm.selectDesign("d2")
        assertNull(vm.draftDesign.value) // explicit switch discards old draft
        assertEquals("d2", vm.selectedDesign.value?.id)

        dao.insertDesign(design("d1", "stale change"))
        assertEquals("d2", vm.selectedDesign.value?.id)
    }

    @Test
    fun `save failure keeps draft and reports failure, success clears it`() = runTest {
        val dao = FakeDesignDao(listOf(design("d1")))
        val vm = DesignsViewModel(dao)
        vm.updateDraft(design("d1", "edited"))

        dao.failNextInsert = true
        vm.saveDesign(design("d1", "edited"))
        assertEquals("edited", vm.draftDesign.value?.name)
        assertTrue(vm.feedback.value is DesignOperationFeedback.Failed)

        vm.saveDesign(design("d1", "edited"))
        assertNull(vm.draftDesign.value)
        assertEquals(DesignOperationFeedback.Saved("d1"), vm.feedback.value)
    }

    @Test
    fun `saving a deleted design does not resurrect it`() = runTest {
        val dao = FakeDesignDao(listOf(design("d1")))
        val vm = DesignsViewModel(dao)
        vm.deleteDesign("d1")
        assertEquals(0, dao.getDesignCount())

        // A background copy finishing after the delete lands here.
        vm.saveDesign(design("d1", "zombie"))
        assertEquals(0, dao.getDesignCount())
        assertTrue(vm.designs.value.isEmpty())
        assertTrue(vm.feedback.value is DesignOperationFeedback.Failed)
    }

    @Test
    fun `empty list is honest and create works from empty`() = runTest {
        val dao = FakeDesignDao(emptyList())
        val vm = DesignsViewModel(dao)
        assertTrue(vm.designs.value.isEmpty())
        assertNull(vm.selectedDesign.value)
        assertEquals(0, dao.getDesignCount()) // nothing auto-created

        vm.createNewDesign("جديد")
        assertEquals(1, dao.getDesignCount())
        assertEquals("جديد", vm.selectedDesign.value?.name)
        assertTrue(vm.feedback.value is DesignOperationFeedback.Created)
    }
}
