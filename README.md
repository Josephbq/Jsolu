<p align="center">
  <h1 align="center">💰 Jsolutions — Gestión Financiera Móvil</h1>
  <p align="center">
    Aplicación Android nativa para la gestión integral de finanzas, inventario y reportes de negocios multi-sucursal.
  </p>
  <p align="center">
    <img src="https://img.shields.io/badge/Kotlin-2.0-purple?logo=kotlin" alt="Kotlin">
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material3-blue?logo=jetpackcompose" alt="Compose">
    <img src="https://img.shields.io/badge/Room-Database-green" alt="Room">
    <img src="https://img.shields.io/badge/API-26%2B-brightgreen" alt="API 26+">
    <img src="https://img.shields.io/badge/License-MIT-yellow" alt="License">
  </p>
</p>

---

## 📋 Tabla de Contenidos

- [Descripción](#-descripción)
- [Características](#-características)
- [Arquitectura](#-arquitectura)
- [Tecnologías](#-tecnologías)
- [Requisitos Previos](#-requisitos-previos)
- [Instalación y Configuración](#-instalación-y-configuración)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Guía de Personalización](#-guía-de-personalización-para-otro-emprendimiento)
- [Exportación de Reportes](#-exportación-de-reportes)
- [Contribuir](#-contribuir)
- [Licencia](#-licencia)

---

## 📖 Descripción

**Jsolutions** es una aplicación móvil Android diseñada para emprendedores y pequeños negocios que necesitan llevar un control financiero detallado de múltiples sucursales. La app permite registrar ingresos, gastos, gestionar inventario y generar reportes en Excel — todo desde el celular, sin necesidad de internet.

### ¿Qué problema resuelve?

- **Control financiero descentralizado**: Gestiona múltiples locales/sucursales desde un solo lugar.
- **Reportes instantáneos**: Genera reportes en Excel con un solo toque, listos para compartir.
- **Inventario inteligente**: Alertas automáticas de stock bajo.
- **Cero dependencia de internet**: Funciona 100% offline con base de datos local.

---

## ✨ Características

| Módulo | Funcionalidad |
|--------|---------------|
| 📊 **Dashboard** | Vista general con ingreso bruto, gastos, ingreso neto y desglose por sucursal |
| 💰 **Ingresos** | Registro, filtrado por sucursal, categorización y eliminación de ingresos |
| 💸 **Gastos** | Registro, filtrado por sucursal, categorización y eliminación de gastos |
| 📦 **Inventario** | CRUD completo de productos con alertas de stock bajo (≤5 unidades) |
| 📄 **Reportes** | Exportación a Excel (.xlsx) de resumen, ingresos, gastos e inventario |
| 💾 **Base de Datos** | Funcionalidad de exportar (backup) e importar datos con validación de esquema |
| 🌗 **Tema UI** | Soporte completo y toggle manual para Modo Claro y Modo Oscuro |
| ✅ **Splash de Éxito** | Animación moderna con checkmark verde al completar cualquier operación |

### Detalles Técnicos

- **Base de datos local** con Room (SQLite)
- **Navegación** con Jetpack Navigation Compose
- **Arquitectura MVVM** con AndroidViewModel + StateFlow
- **Exportación Excel** con Apache POI
- **Animaciones modernas** con Compose Animation API
- **Soporte multi-sucursal** configurable

---

## 🏗 Arquitectura

```
┌─────────────────────────────────────────────┐
│                    UI Layer                  │
│  ┌──────────┐  ┌──────────┐  ┌───────────┐  │
│  │Dashboard │  │Ingresos/ │  │Inventario/│  │
│  │ Screen   │  │ Gastos   │  │ Reportes  │  │
│  └────┬─────┘  └────┬─────┘  └─────┬─────┘  │
│       └──────────────┼──────────────┘        │
│                      ▼                       │
│            ┌─────────────────┐               │
│            │ JsolutionsVM    │               │
│            │ (AndroidViewModel)│             │
│            └────────┬────────┘               │
├─────────────────────┼───────────────────────┤
│                Data Layer                    │
│  ┌──────┐  ┌──────┐  ┌────────┐  ┌───────┐  │
│  │Sucur.│  │Ingre.│  │Gasto   │  │Produc.│  │
│  │ DAO  │  │ DAO  │  │  DAO   │  │  DAO  │  │
│  └──┬───┘  └──┬───┘  └───┬────┘  └──┬────┘  │
│     └─────────┼──────────┼──────────┘        │
│               ▼          ▼                   │
│         ┌─────────────────────┐              │
│         │   Room Database     │              │
│         │  (jsolutions_db)    │              │
│         └─────────────────────┘              │
└─────────────────────────────────────────────┘
```

---

## 🛠 Tecnologías

| Tecnología | Versión | Uso |
|------------|---------|-----|
| **Kotlin** | 2.0+ | Lenguaje principal |
| **Jetpack Compose** | BOM latest | UI declarativa |
| **Material 3** | Latest | Componentes y diseño |
| **Room** | Latest | Base de datos local |
| **Navigation Compose** | Latest | Navegación entre pantallas |
| **Apache POI** | 5.2.3 | Generación de archivos Excel |
| **KSP** | Latest | Procesamiento de anotaciones (Room) |

---

## 📋 Requisitos Previos

Antes de comenzar, asegúrate de tener instalado:

- **Android Studio** Hedgehog (2023.1) o superior
- **JDK 11** o superior
- **Android SDK** con API 26+ (Android 8.0 Oreo)
- **Git** para clonar el repositorio
- Un dispositivo físico o emulador con **Android 8.0+**

---

## 🚀 Instalación y Configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/tu-usuario/jsolutions-finanzas.git
cd jsolutions-finanzas
```

### 2. Abrir en Android Studio

1. Abre **Android Studio**
2. Selecciona **File → Open**
3. Navega hasta la carpeta del proyecto clonado
4. Espera a que Gradle sincronice las dependencias

### 3. Configurar un dispositivo

**Opción A — Emulador:**
1. Ve a **Tools → Device Manager**
2. Crea un nuevo dispositivo virtual (API 26+)
3. Descarga la imagen del sistema si es necesario

**Opción B — Dispositivo físico:**
1. Habilita **Opciones de Desarrollador** en tu teléfono
2. Activa **Depuración USB**
3. Conecta el dispositivo por USB

### 4. Compilar y ejecutar

```bash
# Desde terminal (opcional)
./gradlew assembleDebug

# O simplemente presiona el botón ▶ Run en Android Studio
```

### 5. Verificar la instalación

Al ejecutar la app deberías ver:
- ✅ Dashboard con las 3 sucursales (Centro 1, Centro 2, Sopocachi)
- ✅ Base de datos vacía, lista para registrar datos
- ✅ Navegación funcional entre las 5 secciones
- ✅ Splash animado de éxito al registrar un ingreso/gasto

---

## 📁 Estructura del Proyecto

```
app/src/main/java/com/example/ft/
├── JsolutionsApp.kt              # Application class
├── MainActivity.kt               # Activity principal + navegación
├── data/
│   ├── AppDatabase.kt            # Configuración Room + seed data
│   ├── dao/
│   │   ├── SucursalDao.kt        # Queries de sucursales
│   │   ├── IngresoDao.kt         # Queries de ingresos
│   │   ├── GastoDao.kt           # Queries de gastos
│   │   └── ProductoDao.kt        # Queries de productos
│   └── entity/
│       ├── Sucursal.kt           # Modelo de sucursal
│       ├── Ingreso.kt            # Modelo de ingreso
│       ├── Gasto.kt              # Modelo de gasto
│       └── Producto.kt           # Modelo de producto
├── ui/
│   ├── components/
│   │   ├── SharedComponents.kt   # Componentes reutilizables
│   │   └── SuccessSplash.kt      # Animación de operación exitosa
│   ├── navigation/
│   │   └── Screen.kt             # Definición de rutas
│   ├── screens/
│   │   ├── DashboardScreen.kt    # Panel de control
│   │   ├── IngresosScreen.kt     # Gestión de ingresos
│   │   ├── GastosScreen.kt       # Gestión de gastos
│   │   ├── InventarioScreen.kt   # Gestión de inventario
│   │   └── ReportesScreen.kt     # Generación de reportes
│   └── theme/
│       ├── Color.kt              # Paleta de colores
│       ├── Theme.kt              # Tema Material 3
│       └── Type.kt               # Tipografía
├── viewmodel/
│   └── JsolutionsViewModel.kt    # ViewModel principal (MVVM)
└── util/
    └── ExcelExporter.kt          # Utilidad de exportación Excel
```

---

## 🎨 Guía de Personalización para Otro Emprendimiento

Esta guía detalla paso a paso cómo adaptar **Jsolutions** para cualquier tipo de negocio.

### Paso 1: Cambiar el nombre de la aplicación

1. **`app/src/main/res/values/strings.xml`**
   ```xml
   <string name="app_name">MiNegocio</string>
   ```

2. **`app/src/main/AndroidManifest.xml`** — Cambiar los `android:label`:
   ```xml
   android:label="MiNegocio"
   ```

3. **`settings.gradle.kts`**:
   ```kotlin
   rootProject.name = "MiNegocio"
   ```

4. **`DashboardScreen.kt`** — Línea del header:
   ```kotlin
   text = "MiNegocio",
   ```

5. **`ExcelExporter.kt`** — Título del reporte y nombre del archivo:
   ```kotlin
   setCellValue("MINEGOCIO - Reporte Financiero")
   val fileName = "MiNegocio_Reporte_$timestamp.xlsx"
   ```

### Paso 2: Cambiar las sucursales/locales

Editar **`AppDatabase.kt`** en la función `seedDatabase()`:

```kotlin
private suspend fun seedDatabase(database: AppDatabase) {
    val sucursalDao = database.sucursalDao()
    if (sucursalDao.count() == 0) {
        sucursalDao.insert(Sucursal(nombre = "Local Principal", direccion = "Dirección 1"))
        sucursalDao.insert(Sucursal(nombre = "Sucursal Mall", direccion = "Dirección 2"))
        // Agregar más sucursales según necesites
    }
}
```

> **⚠️ Importante:** Si ya tienes datos en la app, incrementa la `version` del `@Database` y agrega `.fallbackToDestructiveMigration()` para resetear la base de datos, o crea una migración manual.

### Paso 3: Personalizar categorías de ingresos

Editar **`IngresosScreen.kt`** en `AddIngresoDialog`:

```kotlin
val categorias = listOf(
    "Venta de producto",
    "Servicio",
    "Consultoría",
    "Suscripción",
    "Otro"
)
```

### Paso 4: Personalizar categorías de gastos

Editar **`GastosScreen.kt`** en `AddGastoDialog`:

```kotlin
val categorias = listOf(
    "Material",
    "Servicios básicos",
    "Sueldos",
    "Marketing",
    "Mantenimiento",
    "Renta",
    "Otro"
)
```

### Paso 5: Personalizar categorías de inventario

Editar **`InventarioScreen.kt`** en `ProductoFormDialog`:

```kotlin
val categorias = listOf(
    "Electrónica",
    "Ropa",
    "Accesorios",
    "Alimentos",
    "Servicios",
    "Otros"
)
```

### Paso 6: Cambiar la paleta de colores

Editar **`ui/theme/Color.kt`**:

```kotlin
// Acentos principales - personalizar según tu marca
val AccentRed = Color(0xFF1976D2)       // Cambiar al color principal de tu marca
val AccentRedLight = Color(0xFFBBDEFB)  // Versión clara del color principal
val AccentOrange = Color(0xFF388E3C)    // Color secundario
val AccentOrangeLight = Color(0xFFC8E6C9)
```

### Paso 7: Cambiar el formato de moneda

Editar **`SharedComponents.kt`**:

```kotlin
// Para Bolivia (Bs)
val currencyFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale("es", "BO"))

// Para Colombia (COP)
val currencyFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale("es", "CO"))

// Para USD
val currencyFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale.US)
```

### Paso 8: Cambiar el Application ID (para publicar)

Editar **`app/build.gradle.kts`**:

```kotlin
defaultConfig {
    applicationId = "com.tunegocio.finanzas"
    // ...
}
```

Y cambiar el namespace:
```kotlin
android {
    namespace = "com.tunegocio.finanzas"
}
```

> **Nota:** Si cambias el namespace, deberás actualizar todos los `import` y mover las carpetas del paquete.

### Paso 9: Cambiar el ícono de la app

1. En Android Studio: **File → New → Image Asset**
2. Selecciona tu logo o ícono personalizado
3. Genera los íconos para todas las densidades

### Resumen de archivos a modificar

| Archivo | Qué cambiar |
|---------|-------------|
| `strings.xml` | Nombre de la app |
| `AndroidManifest.xml` | Labels de la app |
| `settings.gradle.kts` | Nombre del proyecto |
| `AppDatabase.kt` | Nombres de sucursales |
| `DashboardScreen.kt` | Header del dashboard |
| `ExcelExporter.kt` | Título y nombre del reporte |
| `IngresosScreen.kt` | Categorías de ingresos |
| `GastosScreen.kt` | Categorías de gastos |
| `InventarioScreen.kt` | Categorías de inventario |
| `Color.kt` | Paleta de colores |
| `SharedComponents.kt` | Formato de moneda |
| `build.gradle.kts` | Application ID |

---

## 📊 Exportación de Reportes

La app genera reportes en **formato Excel (.xlsx)** con cuatro hojas:

1. **Resumen** — Tabla comparativa por sucursal (ingresos, gastos, neto, margen %)
2. **Ingresos** — Detalle de todos los ingresos del período seleccionado
3. **Gastos** — Detalle de todos los gastos del período seleccionado
4. **Inventario** — Estado actual del inventario, valor total y productos resaltados en rojo si tienen stock bajo

Los reportes se guardan automáticamente en la carpeta **Descargas** del dispositivo y se abre el diálogo de compartir para enviarlos por WhatsApp, email, etc.

---

## 💾 Respaldo y Restauración de Datos

La aplicación incluye un sistema robusto para manejar tu información de manera segura desde la pestaña **Reportes**:
- **Descargar Backup:** Genera un archivo `.db` en tus Descargas con toda tu información (sucursales, ingresos, gastos, productos).
- **Cargar Base de Datos:** Permite restaurar un backup previo. Antes de importar, el sistema **valida estructuralmente** el archivo seleccionado (verificando que existan las 4 tablas principales y sus columnas correspondientes) para garantizar la compatibilidad y evitar fallos.

---

## 🤝 Contribuir

1. Fork el repositorio
2. Crea una rama feature (`git checkout -b feature/nueva-funcionalidad`)
3. Commit tus cambios (`git commit -m 'Agregar nueva funcionalidad'`)
4. Push a la rama (`git push origin feature/nueva-funcionalidad`)
5. Abre un Pull Request

---

## 📄 Licencia

Este proyecto está bajo la Licencia MIT. Consulta el archivo [LICENSE](LICENSE) para más detalles.

---

<p align="center">
  Desarrollado con ❤️ por <strong>Jsolutions</strong>
</p>
