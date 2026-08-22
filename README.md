# InterCommerce — MVP de comercio electrónico para Android

MVP nativo para Android desarrollado en Kotlin: Clean Architecture, Jetpack Compose, catálogo
offline-first con Paging 3 + Room, carrito persistente, e inyección de dependencias con Koin.
Consume la API pública de [DummyJSON](https://dummyjson.com/).

## Arquitectura

Clean Architecture por feature, todo bajo `com.intercommerce.app`:

**`core/`** — infraestructura compartida entre features.
`network/` tiene `DummyJsonApi` (Retrofit), los DTOs y `NetworkErrors.kt` (`AppError` +
`safeApiCall`). `database/` tiene `AppDatabase` (Room). `di/` tiene los módulos de Koin
(`NetworkModule`, `DatabaseModule`, `DispatcherModule`). `common/` tiene `Resource<T>` y
`NetworkMonitor`. `ui/` tiene el theme, el shimmer hecho a mano y los componentes de estado
(`OfflineBanner`, `EmptyState`, etc.) compartidos entre pantallas.

**`feature/product/`** y **`feature/cart/`**, cada una dividida en:
- `domain/` — Kotlin puro, sin Android ni Room ni Retrofit. `model/` tiene las entidades
  inmutables (`Product`, `CartItem`, `CartTotals`). `usecase/` tiene una clase por operación;
  `CalculateCartTotalsUseCase` en particular no depende de nada de Android, tal como pide la
  especificación para la lógica de precios. `repository/` tiene las interfaces
  (`ProductRepository`, `CartRepository`) que implementa la capa de datos.
- `data/` — `local/` (DAOs y entidades de Room), `paging/` (`ProductRemoteMediator`, que
  sincroniza páginas de la API con Room, y `SearchProductsPagingSource`), `mapper/`
  (conversiones Dto ↔ Entity ↔ Domain), `repository/` (`ProductRepositoryImpl` /
  `CartRepositoryImpl`, las implementaciones offline-first).
- `presentation/` — un `ViewModel` (`StateFlow`) por pantalla (`CatalogViewModel`,
  `ProductDetailViewModel`, `CartViewModel`) más su Composable.
- `di/` — módulo de Koin de la feature (`ProductFeatureModule`, `CartFeatureModule`).

**`navigation/`** — `Routes.kt` (rutas `@Serializable`, type-safe) y `AppNavHost.kt`.

## Persistencia

Room, aislado detrás de `ProductRepository`/`CartRepository`. Cambiar a otro motor (ej.
ObjectBox) implica reescribir solo `ProductRepositoryImpl`/`CartRepositoryImpl` y sus DAOs —
nada en `domain` ni en `presentation` cambia.

## Catálogo offline-first

`ProductRemoteMediator` es el único componente que llama a la red para el catálogo; escribe los
resultados en Room. La UI (`Pager` de Paging 3) siempre lee de Room. Si la red falla,
`RemoteMediator` devuelve `MediatorResult.Error` (banner de retry en la UI) pero la lectura
Room→UI no se corta. El detalle de producto sigue el mismo principio a mano:
`ProductRepositoryImpl.getProductDetail` intenta red, cachea en éxito, y sirve la última versión
cacheada si la red falla.

## Inyección de dependencias

Koin. `NetworkModule`/`DatabaseModule`/`DispatcherModule` (en `core/di/`) proveen lo compartido;
`ProductFeatureModule`/`CartFeatureModule` registran repositorios, casos de uso y ViewModels de
cada feature. Se registran todos en `IntercommerceApplication.onCreate()`.

## Red y manejo de errores

`NetworkModule` arma Retrofit + `converter-kotlinx-serialization` + OkHttp con
`HttpLoggingInterceptor`. `NetworkErrors.kt` centraliza la traducción de `SocketTimeoutException`,
`UnknownHostException`, `HttpException` y errores de deserialización a un tipo único (`AppError`)
vía `safeApiCall` — los repositorios nunca atrapan excepciones de red por su cuenta, y son los
únicos que deciden si servir la caché local en su lugar.

## Pruebas

`app/src/test`, JUnit 4 + MockK + Turbine + `kotlinx-coroutines-test` + `paging-testing`:

- `CalculateCartTotalsUseCaseTest` — lógica pura (subtotal, descuento, impuesto, total).
- `CartUseCasesTest` — regla de `AddToCartUseCase` (cantidad > 0) y de
  `UpdateCartItemQuantityUseCase` (elimina el ítem si la cantidad llega a 0).
- `ProductRepositoryImplTest` — las tres ramas del fallback offline del detalle.
- `CatalogViewModelTest` / `ProductDetailViewModelTest` / `CartViewModelTest` — estado expuesto y
  delegación a casos de uso.
- Resto: mappers (`ProductMappersTest`, `CartMappersTest`), `ProductTest`, `NetworkErrorsTest`.

```bash
./gradlew testDebugUnitTest
```

## Cómo correrlo

```bash
./gradlew assembleDebug   # APK en app/build/outputs/apk/debug/
./gradlew installDebug    # instala en un dispositivo/emulador conectado
```

O abrir el proyecto en Android Studio y correr `app` directo.

## Supuestos

- Impuesto fijo del 8% (`CalculateCartTotalsUseCase.TAX_RATE`) — DummyJSON no expone impuestos.
- Búsqueda sin caché local (`SearchProductsPagingSource` va directo a la red).
- Sin flujo de checkout — el MVP cubre carrito + totales.
- `minSdk 26` — los adaptive icons del template lo requieren.
- Sin cifrado local — no hay datos sensibles en este MVP.

## Preguntas de profundidad técnica

**1. Room → ObjectBox:** solo afecta a `ProductRepositoryImpl`/`CartRepositoryImpl` y sus DAOs.
El resto del proyecto conoce únicamente `ProductRepository`/`CartRepository` (interfaces) y los
modelos de `domain`.

**2. Sincronización offline:** DummyJSON no persiste carritos reales en su backend, así que Room
es la única fuente de verdad — no hay remoto con qué reconciliar. Con un backend real: marcar
cada cambio local como pendiente y sincronizarlo en background al recuperar conexión, resolviendo
conflictos por timestamp.

**3. Cifrado y profiling:** SQLCipher sobre Room, con la clave en Android Keystore. Database
Inspector (Android Studio) para inspeccionar tablas y correr queries en vivo; Profiler para
CPU/memoria.
