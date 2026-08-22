package com.intercommerce.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.intercommerce.app.feature.cart.presentation.CartRoute
import com.intercommerce.app.feature.product.presentation.catalog.CatalogRoute
import com.intercommerce.app.feature.product.presentation.detail.ProductDetailRoute

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Catalog,
        modifier = modifier,
    ) {
        composable<Catalog> {
            CatalogRoute(
                onProductClick = { productId ->
                    navController.navigate(ProductDetail(productId))
                },
                onCartClick = { navController.navigate(Cart) },
            )
        }

        composable<ProductDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<ProductDetail>()
            ProductDetailRoute(
                productId = route.productId,
                onBack = { navController.popBackStack() },
            )
        }

        composable<Cart> {
            CartRoute(onBack = { navController.popBackStack() })
        }
    }
}
