package com.example

import com.example.core.common.AppDispatchers
import com.example.core.common.DispatcherProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Unconfined
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class AppDispatchersTest {
    @After fun tearDown() = AppDispatchers.reset()

    @Test fun `defaults are the real dispatchers`() {
        assertSame(Dispatchers.IO, AppDispatchers.io)
        assertSame(Dispatchers.Main, AppDispatchers.main)
        assertSame(Dispatchers.Default, AppDispatchers.default)
    }

    @Test fun `provider can be swapped for tests and reset`() {
        AppDispatchers.current = object : DispatcherProvider {
            override val io: CoroutineDispatcher = Dispatchers.Unconfined
            override val main: CoroutineDispatcher = Dispatchers.Unconfined
            override val default: CoroutineDispatcher = Dispatchers.Unconfined
        }
        assertEquals(Dispatchers.Unconfined, AppDispatchers.io)
        AppDispatchers.reset()
        assertSame(Dispatchers.IO, AppDispatchers.io)
    }
}
