package com.example.bookshelf

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.bookshelf.ui.BookShelfViewModel
import com.example.bookshelf.ui.SearchUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookShelfApp(
    viewModel: BookShelfViewModel = viewModel(factory = BookShelfViewModel.Factory)
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchUiState by viewModel.searchUiState.collectAsState()
    val savedBooks by viewModel.savedBooks.collectAsState()

    val savedBookIds = remember(savedBooks) { savedBooks.map { it.id }.toSet() }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("BookShelf") })
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    label = { Text("Search") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Book, contentDescription = "My Library") },
                    label = { Text("My Library (${savedBooks.size})") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (selectedTab == 0) {
                BookSearchScreen(
                    query = searchQuery,
                    onQueryChange = viewModel::onQueryChange,
                    onSearch = viewModel::searchBooks,
                    uiState = searchUiState,
                    savedBookIds = savedBookIds,
                    onAddToLibrary = viewModel::addBookToLibrary
                )
            } else {
                MyLibraryScreen(
                    savedBooks = savedBooks,
                    onToggleReadStatus = viewModel::toggleReadStatus,
                    onDeleteBook = viewModel::removeBookFromLibrary
                )
            }
        }
    }
}

@Composable
fun BookSearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    uiState: SearchUiState,
    savedBookIds: Set<String>,
    onAddToLibrary: (Book) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text("Search books/authors") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            FilledIconButton(
                onClick = onSearch,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = "Perform Search")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (uiState) {
            is SearchUiState.Idle -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("List Of Books")
                }
            }
            is SearchUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is SearchUiState.Error -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onSearch) {
                            Text("Retry")
                        }
                    }
                }
            }
            is SearchUiState.Success -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = uiState.books,
                        key = { it.id }
                    ) { book ->
                        val isSaved = savedBookIds.contains(book.id)
                        SearchBookCard(
                            book = book,
                            isSaved = isSaved,
                            onAddClick = { onAddToLibrary(book) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBookCard(
    book: Book,
    isSaved: Boolean,
    onAddClick: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCoverImage(url = book.thumbnailUrl)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (isSaved) {
                    OutlinedButton(onClick = {}, enabled = false) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("")
                    }
                } else {
                    Button(onClick = onAddClick) {
                        Text("")
                    }
                }
            }
        }
    }
}

@Composable
fun MyLibraryScreen(
    savedBooks: List<Book>,
    onToggleReadStatus: (Book) -> Unit,
    onDeleteBook: (Book) -> Unit
) {
    if (savedBooks.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Library")
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                items = savedBooks,
                key = { it.id }
            ) { book ->
                LibraryBookCard(
                    book = book,
                    onToggleRead = { onToggleReadStatus(book) },
                    onDelete = { onDeleteBook(book) }
                )
            }
        }
    }
}

@Composable
fun LibraryBookCard(
    book: Book,
    onToggleRead: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCoverImage(url = book.thumbnailUrl)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = book.isCompleted,
                        onCheckedChange = { onToggleRead() }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (book.isCompleted) "Completed" else "Reading",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Book",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun BookCoverImage(url: String) {
    AsyncImage(
        model = url,
        contentDescription = "Book Cover",
        placeholder = rememberVectorPainter(Icons.Default.Book),
        error = rememberVectorPainter(Icons.Default.BrokenImage),
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(width = 65.dp, height = 95.dp)
    )
}