@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.intercommerce.app.feature.product.presentation.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.intercommerce.app.core.ui.components.CartIconButton
import com.intercommerce.app.core.ui.components.EmptyState
import com.intercommerce.app.core.ui.components.FullScreenError
import com.intercommerce.app.core.ui.components.OfflineBanner
import com.intercommerce.app.feature.product.domain.model.Product
import org.koin.androidx.compose.koinViewModel

@Composable
fun CatalogRoute(
    onProductClick: (Int) -> Unit,
    onCartClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CatalogViewModel = koinViewModel(),
) {
    val query by viewModel.query.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val cartItemCount by viewModel.cartItemCount.collectAsState()
    val lazyPagingItems = viewModel.products.collectAsLazyPagingItems()

    CatalogScreen(
        query = query,
        onQueryChange = viewModel::onSearchQueryChange,
        isOnline = isOnline,
        cartItemCount = cartItemCount,
        lazyPagingItems = lazyPagingItems,
        onProductClick = onProductClick,
        onCartClick = onCartClick,
        modifier = modifier,
    )
}

@Composable
private fun CatalogScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    isOnline: Boolean,
    cartItemCount: Int,
    lazyPagingItems: LazyPagingItems<Product>,
    onProductClick: (Int) -> Unit,
    onCartClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("InterCommerce") },
                actions = { CartIconButton(itemCount = cartItemCount, onClick = onCartClick) },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OfflineBanner(visible = !isOnline)

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text("Buscar productos...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
            )

            val refreshState = lazyPagingItems.loadState.refresh

            when {
                refreshState is LoadState.Loading && lazyPagingItems.itemCount == 0 -> {
                    ShimmerGrid()
                }
                refreshState is LoadState.Error && lazyPagingItems.itemCount == 0 -> {
                    FullScreenError(
                        message = "No se pudieron cargar los productos.",
                        onRetry = { lazyPagingItems.retry() },
                    )
                }
                lazyPagingItems.itemCount == 0 -> {
                    EmptyState(message = "No se encontraron productos.")
                }
                else -> {
                    ProductGrid(lazyPagingItems = lazyPagingItems, onProductClick = onProductClick)
                }
            }
        }
    }
}

@Composable
private fun ProductGrid(
    lazyPagingItems: LazyPagingItems<Product>,
    onProductClick: (Int) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            count = lazyPagingItems.itemCount,
            key = lazyPagingItems.itemKey { it.id },
            contentType = lazyPagingItems.itemContentType { "product" },
        ) { index ->
            val product = lazyPagingItems[index]
            if (product != null) {
                ProductGridItem(product = product, onClick = { onProductClick(product.id) })
            } else {
                ShimmerProductCard()
            }
        }

        when (lazyPagingItems.loadState.append) {
            is LoadState.Loading -> item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) { CircularProgressIndicator() }
            }
            is LoadState.Error -> item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "No se pudieron cargar más productos. Desliza para reintentar.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                )
            }
            else -> Unit
        }
    }
}

@Composable
private fun ShimmerGrid() {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(count = 6) { ShimmerProductCard() }
    }
}
