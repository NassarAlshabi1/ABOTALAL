package com.example

import com.example.core.common.UiState
import com.example.core.common.contentOrNull
import com.example.core.common.listUiState
import com.example.core.common.map
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UiStateTest {

    @Test
    fun `error beats loading and empty`() {
        assertEquals(
            UiState.Error("boom"),
            listUiState(loading = true, error = "boom", items = emptyList<Int>()),
        )
    }

    @Test
    fun `confirmed empty is empty, failed load is never empty`() {
        assertEquals(UiState.Empty, listUiState(false, null, emptyList<Int>()))
        assertEquals(UiState.Loading, listUiState<Int>(true, null, null))
        assertEquals(
            UiState.Content(listOf(1, 2)),
            listUiState(false, null, listOf(1, 2)),
        )
    }

    @Test
    fun `map preserves non-content states`() {
        assertEquals(UiState.Loading, UiState.Loading.map { it.toString() })
        assertEquals(UiState.Empty, UiState.Empty.map { it.toString() })
        assertEquals(UiState.Error("x"), UiState.Error("x").map { it.toString() })
        assertEquals(
            UiState.Content("3"),
            UiState.Content(3).map { it.toString() },
        )
        assertNull(UiState.Loading.contentOrNull())
        assertEquals(3, UiState.Content(3).contentOrNull())
    }
}
