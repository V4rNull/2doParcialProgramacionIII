# Evidencia del uso de IA

Este archivo contiene únicamente la solicitud inicial real enviada a la IA para este trabajo. El documento adjunto fue `FO.ES.F.01_Segundo_Parcial.docx`.

## Primer prompt del estudiante

> Actúa como desarrollador Android senior y ayúdame a completar el segundo parcial de Programación III. Me corresponde el GRUPO 2: Explorador de naturaleza y clima. Trabaja sobre Android Studio creando una carpeta nueva para la misma. Antes de modificarlo, revisa su estructura y conserva el lenguaje, la interfaz y las convenciones que ya utiliza el proyecto.
>
> Debes resolver de forma completa y presentable estos tres checkpoints:
>
> 1. DISEÑO DE CLASES Y BASE DE DATOS (20 puntos)
> - Diseña una estructura clara para consumir las tres APIs y guardar sus resultados localmente.
> - Define los modelos de respuesta, las entidades de Room, los DAO, la clase de base de datos y los repositorios.
> - Entrégame también un diagrama de clases en Mermaid o PlantUML y una explicación breve de las relaciones y tablas.
>
> 2. IMPLEMENTACIÓN DE APIs (40 puntos)
> - Integra con Retrofit y corrutinas estas fuentes:
> - Open-Meteo: https://api.open-meteo.com/v1/forecast?latitude=-16.5&longitude=-68.15&current=temperature_2m,relative_humidity_2m,wind_speed_10m&timezone=America%2FLa_Paz
>   Muestra temperatura, humedad y velocidad del viento actuales en La Paz, con sus unidades.
> - Dog CEO: https://dog.ceo/api/breeds/list/all
>   Muestra las razas y sus subrazas de forma legible.
> - Cat Facts: https://catfact.ninja/facts?limit=10
>   Muestra diez datos curiosos sobre gatos.
>
> Crea una interfaz sencilla, cuidada y fácil de demostrar, con una sección para cada API. Incluye estados de carga, contenido y error. No bloquees el hilo principal. Organiza el código con una separación clara entre datos, repositorio, ViewModel e interfaz, sin añadir complejidad innecesaria.
>
> 3. IMPLEMENTACIÓN DE BASE DE DATOS (40 puntos)
> - Usa Room para guardar localmente el clima consultado, el listado de razas y los diez datos de gatos.
> - Al abrir cada sección, muestra los datos guardados si existen y actualízalos al obtener una respuesta nueva.
> - Si falla Internet, conserva y muestra los últimos datos guardados, indicando que son datos locales.
> - Permite comprobar fácilmente desde la aplicación que los datos persisten al cerrarla y volverla a abrir.
>
> Entrega el trabajo terminado dentro del proyecto: archivos Kotlin, configuración Gradle, permiso de Internet, navegación e interfaz. Evita claves de API y datos simulados. Respeta exactamente los campos y endpoints indicados.
>
> Al terminar:
> - Sincroniza y compila el proyecto; corrige los errores que aparezcan.
> - Indica qué archivos creaste o modificaste.
> - Explica cómo ejecutar y demostrar cada checkpoint en Android Studio, incluyendo cómo comprobar la base de datos con App Inspection.
> - Dame un resumen corto, con palabras de estudiante, para explicar al docente cómo viajan los datos desde cada API hasta la pantalla y Room.
> - Si alguna comprobación no se puede ejecutar en este entorno, dilo explícitamente; no afirmes que compiló sin haberlo verificado.
