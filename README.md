# Explorador de naturaleza y clima — Grupo 2

Proyecto independiente en Kotlin + Jetpack Compose. Abrir esta carpeta en Android Studio con **File > Open**. Sin claves de API ni contenido simulado. Requiere SDK 35 y JDK 17 o 21 para Gradle.

La solicitud inicial real usada con IA se encuentra en `EVIDENCIA_PROMPT.md`.

## Checkpoint 1: diseño

```mermaid
classDiagram
    NatureScreen --> NatureViewModel
    NatureViewModel --> WeatherRepository
    NatureViewModel --> AnimalRepository
    NatureViewModel --> WeatherInfo
    NatureViewModel --> BreedInfo
    NatureViewModel --> CatFactInfo
    WeatherRepository --> WeatherApi
    AnimalRepository --> DogApi
    AnimalRepository --> CatApi
    WeatherRepository --> NatureDatabase
    AnimalRepository --> NatureDatabase
    NatureDatabase --> WeatherDao
    NatureDatabase --> BreedDao
    NatureDatabase --> CatFactDao
    WeatherDao --> WeatherEntity
    BreedDao --> BreedEntity
    BreedDao --> SubBreedEntity
    CatFactDao --> CatFactEntity
    BreedEntity "1" --> "0..*" SubBreedEntity : tiene
```

`weather` guarda una fila (id=1) con temperatura, humedad, viento, unidades y fecha. `breeds` guarda una fila por raza. `sub_breeds` guarda cada subraza y tiene una clave foránea hacia `breeds` (relación uno a muchos). `cat_facts` guarda diez filas numeradas. Los modelos JSON están en `Remote.kt`, las entidades y DAO en `Local.kt`, y los modelos que recibe la interfaz en `model/NatureModels.kt`. Los repositorios convierten y guardan los datos. Una actualización de listas usa una transacción para no dejar datos parciales.

La estructura pedida consta de **3 fuentes remotas** (`WeatherApi`, `DogApi`, `CatApi`), **2 repositorios** (`WeatherRepository` para clima y `AnimalRepository` para perros y gatos) y **1 base de datos** (`NatureDatabase`).

## Checkpoints 2 y 3: demostración

1. Sincronizar Gradle con **Sync Project with Gradle Files** y ejecutar en emulador API 26+ con Internet. Abrir Clima, Perros y Gatos; cada pestaña consulta su API al primer ingreso. Revisar temperatura/humedad/viento con unidades, razas y subrazas, y diez datos de gatos. **Actualizar** vuelve a consultar.
2. En Android Studio abrir **View > Tool Windows > App Inspection > Database Inspector**, seleccionar proceso `com.israel.naturalezaclima.grupo2` y `nature.db`. Examinar `weather`, `breeds`, `sub_breeds` y `cat_facts`; las filas de `sub_breeds.breedName` deben corresponder a `breeds.name`.
3. Con las tres pestañas cargadas, cerrar completamente la app, desactivar Internet en el emulador y reabrir. Entrar en cada pestaña: aparecen los datos guardados con el aviso **Datos locales guardados** y el mensaje de que no se pudo actualizar. Repetir con Internet para verificar actualización. Cada sección muestra la fecha de guardado para comprobar la persistencia.

Archivos del proyecto: `app/build.gradle.kts` configura Compose, Retrofit y Room; `AndroidManifest.xml` declara Internet y la actividad; `Remote.kt` contiene modelos JSON y servicios Retrofit; `Local.kt` define entidades, DAO y base Room; `Repositories.kt` transforma y guarda respuestas; `model/NatureModels.kt` define los datos de la interfaz; `NatureViewModel.kt` maneja caché, carga y errores; `MainActivity.kt` presenta las tres pestañas. `EVIDENCIA_PROMPT.md` contiene solo el primer prompt real. `app-debug.apk` es una compilación de depuración incluida para facilitar la demostración.

Explicación para el docente: “Retrofit pide los JSON a cada API con corrutinas. El repositorio transforma las respuestas en entidades y Room las guarda. El ViewModel primero lee lo guardado y después intenta actualizar por Internet. Compose dibuja los estados; si la red falla, se siguen viendo los últimos datos de Room”.

## Verificación realizada

El 3 de diciembre de 2026 se ejecutó `:app:assembleDebug` con resultado `BUILD SUCCESSFUL`. El APK de esta entrega se instaló en un emulador Android y se observaron las tres secciones con respuestas reales: clima con unidades, 111 razas y 10 datos de gatos. La base `nature.db` contenía 1 fila en `weather`, 111 en `breeds`, 100 en `sub_breeds` y 10 en `cat_facts`; `PRAGMA foreign_key_check` no devolvió errores. Tras cerrar la app y desactivar Wi-Fi y datos móviles, las tres secciones mostraron **Datos locales guardados** y el aviso de que no se pudo actualizar. Se restauró la conectividad al terminar. La comprobación se hizo mediante ADB y SQLite; el recorrido visual por **App Inspection** queda indicado arriba para repetirlo en Android Studio.
