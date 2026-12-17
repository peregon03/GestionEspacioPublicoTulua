# CommunifyService — App Android

> Aplicacion movil Android para la gestion del espacio publico del Municipio de Tulua, Valle del Cauca.
> Proyecto academico — Universidad del Valle.

---

## Descripcion

CommunifyService es una aplicacion movil desarrollada en **Kotlin** con **Jetpack Compose** y **Material 3**, orientada a la Secretaria de Gobierno del Municipio de Tulua. Permite a los funcionarios y administradores digitalizar la gestion del espacio publico: censar vendedores ambulantes y modulos de comercio formal e informal, administrar ferias y eventos, gestionar solicitudes administrativas, y visualizar la informacion en un mapa interactivo.

---

## Funcionalidades

| Modulo | Descripcion |
|--------|-------------|
| **Autenticacion** | Login con email/cedula y contrasena, seleccion de rol, recuperacion de contrasena, splash screen con escudo de Tulua |
| **Dashboard** | Resumen de estadisticas: total censados, formales vs informales, ocupacion, solicitudes pendientes, grafico de sectores, proximos eventos |
| **Mapa** | Mapa interactivo (OpenStreetMap) del centro de Tulua con pines por tipo de modulo, filtros por tipo/estado/sector, bottom sheet de detalle al tocar un pin |
| **Censo** | Listado con busqueda y filtros, detalle de modulo/comerciante con secciones colapsables, wizard de nuevo censo en 5 pasos con captura de foto (CameraX) y coordenadas GPS, exportacion CSV |
| **Eventos** | Calendario mensual interactivo con eventos dentro de las celdas, lista filtrable, creacion de eventos, asignacion de puestos a comerciantes por zona y fechas |
| **Solicitudes** | Bandeja con tabs Pendientes/Aprobadas/Rechazadas, detalle de solicitud, aprobacion y rechazo con motivo obligatorio |

---

## Arquitectura

El proyecto sigue **Clean Architecture con MVVM** y flujo unidireccional de datos:

```
app/
├── core/
│   ├── designsystem/      → Colores, tipografia, formas y componentes reutilizables
│   │   └── components/    → Botones, tarjetas, badges, barras de busqueda, etc.
│   ├── di/                → Configuracion de inyeccion de dependencias (Hilt)
├── data/
│   ├── local/             → Base de datos local (Room)
│   ├── remote/            → Llamadas a la API (Retrofit)
│   ├── firebase/          → Integracion con Firebase Auth y Firestore
│   ├── mock/              → Datos simulados para desarrollo sin backend
│   └── repository/        → Implementaciones concretas de repositorios
├── domain/
│   ├── model/             → Modelos de datos del negocio
│   ├── repository/        → Interfaces (contratos) de repositorios
│   └── usecase/           → Casos de uso
└── ui/
    ├── navigation/        → Rutas y navegacion entre pantallas
    ├── auth/              → Login, recuperacion de contrasena, splash
    ├── dashboard/         → Pantalla de inicio con indicadores y graficos
    ├── map/               → Mapa interactivo con filtros
    ├── census/            → Listado, detalle y wizard de nuevo censo
    ├── events/            → Calendario, lista de eventos, creacion y asignacion
    ├── requests/          → Bandeja de solicitudes y detalle
    └── reports/           → Reportes con graficos
```

### Flujo de datos

```
Pantalla (Composable)
    ↕  observa StateFlow
ViewModel  ←  unico punto de contacto con la logica
    ↕  llama casos de uso
Use Case  ←  logica de negocio pura
    ↕  usa interfaces
Repository  ←  decide si usa datos locales, remotos o mock
    ↕
Room / Retrofit / Firebase / MockData
```

---

## Stack tecnologico

| Categoria | Tecnologia |
|-----------|------------|
| Lenguaje | Kotlin 2.0.21 |
| UI | Jetpack Compose + Material 3 |
| Inyeccion de dependencias | Hilt 2.51.1 |
| Navegacion | Navigation Compose 2.8.3 (rutas type-safe) |
| Base de datos local | Room 2.6.1 |
| Red | Retrofit 2.11.0 + OkHttp 4.12.0 |
| Serializacion | kotlinx.serialization 1.7.3 |
| Almacenamiento local | DataStore Preferences 1.1.1 |
| Imagenes | Coil 2.7.0 |
| Camara | CameraX 1.3.4 |
| Mapas | osmdroid 6.1.18 (OpenStreetMap) |
| Ubicacion | Google Play Services Location 21.3.0 |
| Graficos | Vico 2.0.0 |
| Backend | Firebase Auth + Firestore |
| Coroutines | kotlinx.coroutines 1.9.0 |

---

## Requisitos

- Android Studio Ladybug (2024.2.1) o superior
- JDK 17
- Android SDK 35
- Dispositivo o emulador con Android 8.0 (API 26) o superior

---

## Configuracion e instalacion

1. **Clonar el repositorio**
   ```bash
   git clone https://github.com/peregon03/communify-movil.git
   cd communify-movil
   ```

2. **Crear el archivo de propiedades locales**

   Copiar el template y configurar las variables:
   ```bash
   cp local.properties.template local.properties
   ```
   Editar `local.properties`:
   ```properties
   MAPS_API_KEY=<clave de Google Maps si aplica>
   BASE_URL=<URL del backend>
   ```
   > `local.properties` esta en `.gitignore` y no debe subirse al repositorio.

3. **Abrir en Android Studio**

   `File > Open` → seleccionar la carpeta raiz del proyecto. Gradle descargara las dependencias automaticamente.

4. **Seleccionar el Build Variant**

   En `View > Tool Windows > Build Variants` seleccionar **`mockDebug`** para ejecutar con datos simulados, o **`prodDebug`** para conectar con el backend.

5. **Ejecutar la app** con Run

---

## Flavors

| Flavor | Uso | Descripcion |
|--------|-----|-------------|
| `mock` | Desarrollo y demostracion | Datos simulados locales, sin dependencia de backend |
| `prod` | Produccion | Conexion con Firebase Auth y Firestore |

```bash
# Compilar en modo mock
./gradlew assembleMockDebug

# Compilar en modo prod
./gradlew assembleProdDebug
```

---

## Integrantes del equipo

| Nombre                | Codigo   |
|-----------------------|----------|
| Michael Perez         | 2266121  |
| Santiago Sanchez      | 2359606  |
| Juan Manuel Perez     | 2266033  |
| Julian Cortes Navarro | 2159816  |
| Juan Vargas           | 2380678  |
| Nicolas Restrepo      | 2380471  |
| Daniel Felipe Rojas   | 2569189  |

---

## Licencia

Proyecto academico — Universidad del Valle, 2025.
