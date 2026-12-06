package com.example.bookshelf

import com.example.bookshelf.ui.BookShelfViewModel
import com.example.bookshelf.ui.SearchUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class BookShelfViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeRepository: BookRepositoryFake
    private lateinit var viewModel: BookShelfViewModel

    @Before
    fun setup() {
        fakeRepository = BookRepositoryFake()
        viewModel = BookShelfViewModel(fakeRepository)
    }

    @Test
    fun searchBooks_success_updatesUiStateToSuccess() = runTest {
        assertEquals(SearchUiState.Idle, viewModel.searchUiState.value)

        viewModel.onQueryChange("Clean Architecture")
        viewModel.searchBooks()
        advanceUntilIdle()

        val currentState = viewModel.searchUiState.value
        assertTrue(currentState is SearchUiState.Success)
        assertEquals(1, (currentState as SearchUiState.Success).books.size)
        assertEquals("Clean Architecture", currentState.books[0].title)
    }

    @Test
    fun searchBooks_failure_updatesUiStateToError() = runTest {
        fakeRepository.shouldThrowError = true

        viewModel.onQueryChange("Kotlin")
        viewModel.searchBooks()
        advanceUntilIdle()

        val currentState = viewModel.searchUiState.value
        assertTrue(currentState is SearchUiState.Error)
    }
}