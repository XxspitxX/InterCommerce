package com.intercommerce.app.feature.product.data.repository

import app.cash.turbine.test
import com.intercommerce.app.core.common.Resource
import com.intercommerce.app.core.database.AppDatabase
import com.intercommerce.app.core.network.AppError
import com.intercommerce.app.core.network.DummyJsonApi
import com.intercommerce.app.core.network.dto.ProductDto
import com.intercommerce.app.feature.product.data.local.ProductDao
import com.intercommerce.app.feature.product.data.local.ProductEntity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.UnknownHostException

@OptIn(ExperimentalCoroutinesApi::class)
class ProductRepositoryImplTest {

    private val api = mockk<DummyJsonApi>()
    private val productDao = mockk<ProductDao>(relaxed = true)
    private val database = mockk<AppDatabase>()
    private val dispatcher = UnconfinedTestDispatcher()

    private fun repository() = ProductRepositoryImpl(api, productDao, database, dispatcher)

    private val dto = ProductDto(
        id = 1,
        title = "Mascara",
        description = "description",
        category = "beauty",
        price = 9.99,
        discountPercentage = 10.0,
        rating = 4.5,
        stock = 10,
        brand = "Essence",
        thumbnail = "thumb.jpg",
        images = listOf("a.jpg"),
    )

    @Test
    fun `emits loading then a fresh success and caches the result when the network succeeds`() = runTest {
        coEvery { api.getProductById(1) } returns dto
        coEvery { productDao.getById(1) } returns null

        repository().getProductDetail(1).test {
            assertEquals(Resource.Loading, awaitItem())
            val success = awaitItem() as Resource.Success
            assertEquals(1, success.data.id)
            assertTrue(!success.fromCache)
            awaitComplete()
        }

        coVerify { productDao.upsert(match { it.id == 1 }) }
    }

    @Test
    fun `falls back to the cached product when the network fails`() = runTest {
        coEvery { api.getProductById(1) } throws UnknownHostException()
        val cached = ProductEntity(
            id = 1,
            title = "Mascara (cached)",
            description = "description",
            category = "beauty",
            price = 9.99,
            discountPercentage = 10.0,
            rating = 4.5,
            stock = 10,
            brand = "Essence",
            thumbnail = "thumb.jpg",
            images = listOf("a.jpg"),
            sortOrder = 0,
        )
        coEvery { productDao.getById(1) } returns cached

        repository().getProductDetail(1).test {
            assertEquals(Resource.Loading, awaitItem())
            val success = awaitItem() as Resource.Success
            assertEquals("Mascara (cached)", success.data.title)
            assertTrue(success.fromCache)
            awaitComplete()
        }
    }

    @Test
    fun `emits an error when the network fails and nothing is cached`() = runTest {
        coEvery { api.getProductById(1) } throws UnknownHostException()
        coEvery { productDao.getById(1) } returns null

        repository().getProductDetail(1).test {
            assertEquals(Resource.Loading, awaitItem())
            val error = awaitItem() as Resource.Error
            assertEquals(AppError.NoConnectivity.message, error.message)
            awaitComplete()
        }
    }
}
