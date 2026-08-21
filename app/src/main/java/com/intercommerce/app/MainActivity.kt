package com.intercommerce.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.intercommerce.app.core.ui.theme.InterCommerceTheme
import com.intercommerce.app.feature.product.presentation.catalog.CatalogRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InterCommerceTheme {
                CatalogRoute(onProductClick = {})
            }
        }
    }
}
