# MateKids 4° --- Plan integral del proyecto

**Versión del documento:** 1.0\
**Plataforma:** Android nativo\
**Lenguaje:** Kotlin\
**Interfaz:** Jetpack Compose + Material 3\
**Persistencia:** Room sobre SQLite\
**Enfoque pedagógico:** aprendizaje adaptativo\
**Público objetivo:** estudiantes de 9 a 10 años, cuarto grado de
primaria\
**Nombre provisional:** MateKids 4°\
**Personaje:** robot educativo

------------------------------------------------------------------------

## 1. Resumen del proyecto

MateKids 4° será una aplicación educativa Android para reforzar los
conocimientos matemáticos de un estudiante de cuarto grado. Funcionará
sin conexión a Internet y almacenará localmente el perfil, las
lecciones, los ejercicios, las respuestas y el progreso.

La aplicación no será solamente una calculadora ni un banco de
operaciones. Su propósito es enseñar, practicar, evaluar, detectar
dificultades y recomendar actividades de refuerzo.

El personaje robot acompañará al estudiante durante las lecciones, dará
instrucciones sencillas, ofrecerá pistas y celebrará el esfuerzo y los
avances.

### 1.1 Objetivos generales

1.  Reforzar las tablas de multiplicar.
2.  Mejorar la resolución de multiplicaciones.
3.  Mejorar la resolución de divisiones.
4.  Aplicar operaciones matemáticas en problemas de dinero.
5.  Aplicar operaciones matemáticas en problemas de medidas.
6.  Medir el progreso y adaptar la práctica según el desempeño.
7.  Promover sesiones de estudio breves, constantes y motivadoras.

### 1.2 Base de la recomendación escolar

La evaluación escolar compartida indica:

> Buen desempeño general, con base sólida para seguir avanzando.
> Practicar a diario tablas, multiplicaciones y divisiones con problemas
> de dinero y medidas. Mantener la lectura diaria (15 minutos) y
> comentar lo leído en familia. Conversar sobre el cuidado del cuerpo y
> la alimentación saludable.

Por tanto, los contenidos matemáticos prioritarios de la aplicación son:

-   Tablas de multiplicar.
-   Multiplicaciones.
-   Divisiones.
-   Problemas de dinero.
-   Problemas de medidas.

La lectura diaria y la conversación sobre cuidado del cuerpo y
alimentación saludable son recomendaciones complementarias de la
evaluación. No forman parte del núcleo matemático de la primera versión,
aunque se puede incluir un recordatorio opcional de lectura.

------------------------------------------------------------------------

## 2. Alcance funcional

### 2.1 Incluido en la primera versión

-   Bienvenida y creación de perfil local.
-   Panel principal del estudiante.
-   Diagnóstico matemático inicial.
-   Módulos de tablas, multiplicaciones, divisiones, dinero y medidas.
-   Lecciones con explicación y ejemplo resuelto.
-   Ejercicios interactivos.
-   Corrección inmediata y explicación.
-   Registro local de respuestas.
-   Seguimiento por tema.
-   Recomendación básica de ejercicios de refuerzo.
-   Progreso semanal.
-   Funcionamiento sin conexión.

### 2.2 Fuera del alcance inicial

-   Registro con correo electrónico.
-   Inicio de sesión remoto.
-   Servidor o API.
-   Sincronización entre dispositivos.
-   Publicidad.
-   Compras dentro de la aplicación.
-   Inteligencia artificial en la nube.
-   Panel web para docentes.
-   Competencias en línea.

Estas funciones podrán evaluarse en futuras versiones, pero no son
necesarias para cumplir el objetivo inicial.

------------------------------------------------------------------------

## 3. Identidad visual y experiencia de usuario

### 3.1 Dirección visual

Estilo seleccionado: **infantil y divertido (playful)**.

Personaje seleccionado: **robot educativo**.

Nombre: **MateKids 4°**.

Frase sugerida: **¡Aprender es divertido!**

### 3.2 Paleta de colores

  Color          Código      Uso
  -------------- ----------- ------------------------------------------------
  Azul           `#3478D4`   Navegación, encabezados y acciones principales
  Turquesa       `#20B9A7`   Aprendizaje, aciertos y progreso
  Amarillo       `#FFB84D`   Estrellas, recompensas y destacados
  Coral          `#F47770`   Avisos y desafíos
  Violeta        `#8C73D8`   Logros y niveles
  Fondo cálido   `#FFFBF4`   Fondo general
  Azul claro     `#EAF5FF`   Tarjetas del robot y ayudas

### 3.3 Reglas de diseño

-   Botones grandes y fáciles de tocar.
-   Esquinas redondeadas.
-   Tipografía clara y de buen tamaño.
-   Instrucciones cortas y en español.
-   Una tarea principal por pantalla.
-   Ilustraciones adecuadas para edades de 9 a 10 años.
-   Animaciones breves, sin distraer del ejercicio.
-   Contraste suficiente entre texto y fondo.
-   No depender exclusivamente del color para indicar aciertos o
    errores.
-   Mensajes positivos incluso cuando la respuesta sea incorrecta.

### 3.4 Personaje robot

El robot tendrá cuatro funciones:

1.  Dar la bienvenida.
2.  Explicar qué debe hacer el estudiante.
3.  Dar pistas cuando exista un error.
4.  Felicitar el esfuerzo y la constancia.

Los mensajes deben ser alentadores y específicos. Ejemplo: "¡Buen
intento! Recuerda multiplicar primero las unidades".

------------------------------------------------------------------------

## 4. Arquitectura técnica

### 4.1 Stack tecnológico

  Tecnología              Responsabilidad
  ----------------------- ------------------------------
  Kotlin                  Lenguaje principal
  Android SDK             Plataforma
  Jetpack Compose         Interfaz declarativa
  Material 3              Componentes visuales
  MVVM                    Organización de presentación
  Navigation Compose      Navegación
  Room                    Persistencia local SQLite
  KSP                     Generación de código de Room
  DataStore Preferences   Preferencias locales
  Kotlin Coroutines       Operaciones asíncronas
  Kotlin Flow             Observación de datos
  JDK 17                  Entorno de compilación

### 4.2 Arquitectura lógica

La aplicación utilizará una arquitectura por capas:

#### Presentation

Responsable de la interfaz:

-   Screens.
-   Componentes Compose.
-   ViewModels.
-   Estados de pantalla.
-   Navegación.

#### Domain

Responsable de las reglas del negocio educativo:

-   Modelos de dominio.
-   Casos de uso.
-   Cálculo de dominio por tema.
-   Selección de ejercicios.
-   Reglas de avance.
-   Reglas de reforzamiento.

#### Data

Responsable del acceso a datos:

-   Entidades Room.
-   DAO.
-   Repositorios.
-   Base de datos.
-   Carga inicial de contenido.
-   Persistencia de respuestas y progreso.

### 4.3 Flujo de datos

1.  El estudiante interactúa con una pantalla Compose.
2.  La pantalla envía la acción al ViewModel.
3.  El ViewModel ejecuta un caso de uso.
4.  El caso de uso utiliza un repositorio.
5.  El repositorio consulta o modifica Room.
6.  El resultado vuelve mediante Flow o estado observable.
7.  Compose actualiza la interfaz.

### 4.4 Estructura de carpetas propuesta

``` text
MateKids4/
├── app/
│   ├── MainActivity.kt
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/example/matekids4/
│           ├── core/
│           │   ├── common/
│           │   ├── designsystem/
│           │   └── navigation/
│           ├── data/
│           │   ├── local/
│           │   │   ├── dao/
│           │   │   ├── entity/
│           │   │   ├── MateKidsDatabase.kt
│           │   │   └── SeedData.kt
│           │   └── repository/
│           ├── domain/
│           │   ├── model/
│           │   ├── repository/
│           │   └── usecase/
│           └── feature/
│               ├── welcome/
│               ├── dashboard/
│               ├── diagnostic/
│               ├── tables/
│               ├── multiplication/
│               ├── division/
│               ├── money/
│               ├── measures/
│               ├── exercises/
│               ├── progress/
│               └── parent/
├── gradle/
│   └── libs.versions.toml
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

La estructura es una guía de organización. El proyecto inicial generado
puede tener una distribución más sencilla y evolucionar hacia esta
estructura conforme se implementen ViewModels, casos de uso y
repositorios.

------------------------------------------------------------------------

## 5. Dependencias Gradle

Las versiones iniciales propuestas para el proyecto son:

  Componente              Versión de referencia
  ----------------------- -----------------------
  Android Gradle Plugin   8.13.2
  Kotlin                  2.2.10
  KSP                     2.2.10-2.0.2
  Compose BOM             2026.11.01
  Activity Compose        1.12.2
  Navigation Compose      2.9.6
  Lifecycle               2.10.0
  Room                    2.8.5
  DataStore               1.2.0
  Android SDK             36
  JDK                     17

Estas versiones son la configuración de referencia de esta propuesta;
antes de una compilación de producción deben comprobarse su
disponibilidad y compatibilidad en el entorno de Android Studio.

### 5.1 Catálogo de versiones

Archivo `gradle/libs.versions.toml`:

``` toml
[versions]
agp = "8.13.2"
kotlin = "2.2.10"
ksp = "2.2.10-2.0.2"
composeBom = "2026.11.01"
activityCompose = "1.12.2"
navigationCompose = "2.9.6"
lifecycle = "2.10.0"
room = "2.8.5"
datastore = "1.2.0"
coreKtx = "1.17.0"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-compose-material-icons = { group = "androidx.compose.material", name = "material-icons-extended" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycle" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycle" }
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

### 5.2 Configuración de aplicación

Archivo `app/build.gradle.kts`:

``` kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.matekids4"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.matekids4"
        minSdk = 23
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)
}
```

------------------------------------------------------------------------

## 6. Pantallas y navegación

### 6.1 Mapa de navegación

``` text
WELCOME
  |
  v
HOME
  |
  +---- DIAGNOSTIC
  |
  +---- TABLES
  |
  +---- MULTIPLICATION
  |
  +---- DIVISION
  |
  +---- MONEY
  |
  +---- MEASURES
  |
  +---- PROGRESS
  |
  +---- PARENT
```

### 6.2 Pantalla de bienvenida

Objetivo: identificar al estudiante y permitir comenzar.

Elementos:

-   Ilustración del robot.
-   Logo MateKids 4°.
-   Mensaje "¡Aprender es divertido!".
-   Campo para el nombre.
-   Botón "Comenzar aventura".

El nombre debe persistirse en Room. No se requiere cuenta ni correo
electrónico.

### 6.3 Panel principal

Elementos:

-   Saludo con el nombre.
-   Robot con mensaje motivador.
-   Indicador de estrellas.
-   Acceso al diagnóstico.
-   Tarjetas de los cinco módulos.
-   Acceso al progreso.

### 6.4 Diagnóstico inicial

La propuesta inicial contempla 40 preguntas:

  Área                      Preguntas
  ----------------------- -----------
  Tablas de multiplicar            10
  Multiplicaciones                 10
  Divisiones                       10
  Dinero                            5
  Medidas                           5
  **Total**                    **40**

El diagnóstico debe:

-   Guardar cada respuesta.
-   Registrar el tema.
-   Registrar si fue correcta.
-   Registrar el tiempo de respuesta.
-   Calcular resultados por tema.
-   Establecer una dificultad inicial.

No debe tratarse como una calificación escolar definitiva.

### 6.5 Pantalla de lección

Cada lección tendrá:

1.  Explicación breve.
2.  Ejemplo resuelto.
3.  Ejercicio guiado.
4.  Práctica independiente.
5.  Retroalimentación.
6.  Resumen de lo aprendido.

### 6.6 Pantalla de ejercicio

Debe mostrar:

-   Pregunta.
-   Opciones o área de respuesta.
-   Progreso de la actividad.
-   Botón para comprobar.
-   Explicación después de responder.
-   Siguiente ejercicio.

### 6.7 Pantalla de progreso

Debe mostrar:

-   Avance por tema.
-   Ejercicios realizados.
-   Respuestas correctas.
-   Porcentaje de aciertos.
-   Tiempo de práctica.
-   Temas que requieren refuerzo.
-   Temas con dominio demostrado.

### 6.8 Sección para padres

Debe permitir consultar:

-   Tiempo de estudio.
-   Evolución semanal.
-   Dificultades detectadas.
-   Temas dominados.
-   Recomendaciones de práctica.

La sección debe estar separada de la experiencia infantil y contar con
una barrera sencilla de acceso adulto.

------------------------------------------------------------------------

## 7. Modelo de base de datos Room

La base de datos será local y estará basada en SQLite mediante Room.

### 7.1 Entidades

#### students

  Campo    Tipo     Descripción
  -------- -------- ---------------------
  id       Long     Identificador
  name     String   Nombre
  grade    Int      Grado
  avatar   String   Avatar seleccionado

#### study_plans

  Campo       Tipo     Descripción
  ----------- -------- -----------------
  id          Long     Identificador
  name        String   Nombre del plan
  startDate   Long     Inicio
  status      String   Estado

#### study_weeks

  Campo        Tipo   Descripción
  ------------ ------ ------------------
  id           Long   Identificador
  planId       Long   Plan asociado
  weekNumber   Int    Número de semana

#### topics

  Campo         Tipo     Descripción
  ------------- -------- ---------------
  id            Long     Identificador
  code          String   Código único
  title         String   Nombre
  description   String   Descripción
  icon          String   Icono
  sortOrder     Int      Orden

Códigos iniciales:

-   `TABLES`
-   `MULTIPLICATION`
-   `DIVISION`
-   `MONEY`
-   `MEASURES`

#### lessons

  Campo         Tipo     Descripción
  ------------- -------- ---------------
  id            Long     Identificador
  topicId       Long     Tema asociado
  title         String   Título
  explanation   String   Explicación
  difficulty    Int      Dificultad
  sortOrder     Int      Orden

#### exercises

  Campo           Tipo     Descripción
  --------------- -------- ---------------
  id              Long     Identificador
  lessonId        Long     Lección
  topicCode       String   Tema
  question        String   Enunciado
  correctAnswer   String   Respuesta
  optionsJson     String   Opciones
  explanation     String   Explicación
  difficulty      Int      Dificultad

#### study_sessions

  Campo         Tipo     Descripción
  ------------- -------- ------------------------
  id            Long     Identificador
  studentId     Long     Estudiante
  startedAt     Long     Inicio
  completedAt   Long?    Finalización
  sessionType   String   Diagnóstico o práctica

#### student_answers

  Campo         Tipo      Descripción
  ------------- --------- ----------------
  id            Long      Identificador
  exerciseId    Long      Ejercicio
  topicCode     String    Tema
  givenAnswer   String    Respuesta dada
  isCorrect     Boolean   Resultado
  timeSeconds   Int       Tiempo
  answeredAt    Long      Fecha

#### topic_progress

  Campo             Tipo     Descripción
  ----------------- -------- ----------------------
  studentId         Long     Estudiante
  topicCode         String   Tema
  masteryScore      Int      Dominio estimado
  totalAnswered     Int      Total respondido
  correctAnswered   Int      Total correcto
  updatedAt         Long     Última actualización

#### achievements

  Campo         Tipo     Descripción
  ------------- -------- ---------------
  id            Long     Identificador
  name          String   Nombre
  description   String   Descripción

#### student_achievements

  Campo           Tipo   Descripción
  --------------- ------ -------------
  studentId       Long   Estudiante
  achievementId   Long   Logro
  earnedAt        Long   Fecha

### 7.2 Relaciones principales

``` text
Student
  |
  +---- StudyPlan
  |
  +---- StudySession
  |
  +---- StudentAnswer
  |
  +---- TopicProgress
  |
  +---- StudentAchievement

StudyPlan
  |
  +---- StudyWeek

Topic
  |
  +---- Lesson
          |
          +---- Exercise
                  |
                  +---- StudentAnswer
```

### 7.3 Reglas de persistencia

-   Guardar respuestas correctas e incorrectas.
-   No eliminar el historial al cerrar la aplicación.
-   Utilizar transacciones al guardar una sesión completa.
-   Definir claves foráneas.
-   Crear índices en campos consultados frecuentemente.
-   Versionar la base de datos.
-   Implementar migraciones Room antes de modificar esquemas publicados.
-   No guardar contraseñas porque no existe autenticación en esta
    versión.

------------------------------------------------------------------------

## 8. Plan pedagógico de cuatro semanas

El programa propone sesiones de 35 minutos, de lunes a viernes.

La ruta es adaptativa: cuatro semanas representan una planificación
inicial, no una fecha límite obligatoria. Si el estudiante necesita más
práctica, la aplicación debe reforzar el tema antes de avanzar.

### 8.1 Distribución diaria

  Actividad                   Duración
  ------------------- ----------------
  Repaso                     5 minutos
  Explicación               10 minutos
  Ejercicios                15 minutos
  Evaluación rápida          5 minutos
  **Total**             **35 minutos**

La evaluación escolar también recomienda mantener 15 minutos diarios de
lectura y comentar lo leído en familia. Puede mostrarse como
recordatorio complementario.

### 8.2 Semana 1: tablas de multiplicar

Objetivo: mejorar la comprensión, memorización y fluidez de las tablas.

  Día         Contenido             Actividad
  ----------- --------------------- ----------------------------
  Lunes       Tablas del 2, 3 y 4   Tarjetas y ejercicios
  Martes      Tablas del 5 y 6      Preguntas aleatorias
  Miércoles   Tablas del 7 y 8      Retos y patrones
  Jueves      Tablas del 9 y 10     Completar resultados
  Viernes     Repaso general        Evaluación de 20 preguntas

Ejemplos:

-   4 × 6 = 24
-   7 × 8 = 56
-   9 × 5 = 45
-   6 × 6 = 36
-   8 × 3 = 24

Actividades:

-   Completar resultados.
-   Encontrar factores faltantes.
-   Relacionar operación y resultado.
-   Preguntas aleatorias.
-   Retos de velocidad opcionales.
-   Problemas escritos.

### 8.3 Semana 2: multiplicaciones

Objetivo: resolver multiplicaciones de varias cifras y aplicarlas a
situaciones cotidianas.

  Día         Contenido                   Actividad
  ----------- --------------------------- ----------------------
  Lunes       Dos cifras por una cifra    Operaciones guiadas
  Martes      Tres cifras por una cifra   Llevadas
  Miércoles   Dos cifras por dos cifras   Procedimiento
  Jueves      Problemas cotidianos        Situaciones escritas
  Viernes     Evaluación                  15 ejercicios

Ejemplos:

``` text
24 × 3 = 72
125 × 4 = 500
24 × 12 = 288
```

Problema:

Una tienda vende 8 cuadernos a C\$35 cada uno.

8 × 35 = C\$280.

La aplicación debe explicar el procedimiento y permitir resolverlo paso
a paso.

### 8.4 Semana 3: divisiones

Objetivo: comprender la división como reparto y resolver divisiones
exactas y con residuo.

  Día         Contenido                     Actividad
  ----------- ----------------------------- -----------------------
  Lunes       Concepto de división          Repartir objetos
  Martes      Divisiones exactas            Operaciones sencillas
  Miércoles   Divisiones con residuo        Identificar sobrantes
  Jueves      Divisiones de varias cifras   Procedimiento guiado
  Viernes     Evaluación                    15 ejercicios

Ejemplos:

``` text
48 ÷ 6 = 8
125 ÷ 5 = 25
25 ÷ 4 = 6, residuo 1
```

Problema:

Una maestra tiene 36 lápices y desea repartirlos entre 4 estudiantes.

36 ÷ 4 = 9 lápices por estudiante.

La aplicación debe enseñar la relación entre división y multiplicación
para comprobar resultados.

### 8.5 Semana 4: dinero y medidas

Objetivo: aplicar operaciones matemáticas en situaciones cotidianas.

  Día         Contenido                     Actividad
  ----------- ----------------------------- ----------------------------
  Lunes       Sumas y restas de dinero      Compras y vueltos
  Martes      Multiplicaciones con dinero   Calcular precios
  Miércoles   Divisiones con dinero         Repartir cantidades
  Jueves      Medidas                       Longitud, peso y capacidad
  Viernes     Evaluación final              Problemas combinados

Dinero:

-   Utilizar córdobas nicaragüenses.
-   Reconocer cantidades.
-   Sumar precios.
-   Multiplicar cantidades.
-   Calcular vueltos.
-   Resolver problemas de compra.

Ejemplo:

Tres productos cuestan C\$45 cada uno.

3 × 45 = C\$135.

Si paga con C\$200:

200 - 135 = C\$65 de vuelto.

Medidas:

-   Longitud: milímetros, centímetros, metros y kilómetros.
-   Peso: gramos y kilogramos.
-   Capacidad: mililitros y litros.
-   Equivalencias sencillas.
-   Problemas cotidianos.

Ejemplo:

Una cinta mide 240 centímetros y se divide en cuatro partes iguales.

240 ÷ 4 = 60 centímetros por parte.

Los contenidos de medidas deberán ajustarse al programa escolar que esté
siguiendo el estudiante.

------------------------------------------------------------------------

## 9. Motor de aprendizaje adaptativo

### 9.1 Objetivo

El motor adaptativo debe decidir qué ejercicio presentar a continuación,
utilizando el historial de respuestas y el nivel estimado de dominio de
cada tema.

No necesita inteligencia artificial externa. Se implementará con reglas
deterministas en Kotlin.

### 9.2 Niveles de dificultad

  Nivel   Descripción
  ------- -------------
  1       Básico
  2       Intermedio
  3       Avanzado

Cada ejercicio tendrá un tema y un nivel de dificultad.

### 9.3 Umbrales iniciales

  Rendimiento     Acción sugerida
  --------------- -----------------------------------------------
  Menos de 60 %   Explicar nuevamente y usar ejercicios básicos
  60--79 %        Mantener nivel y reforzar errores
  80--89 %        Introducir ejercicios más complejos
  90 % o más      Considerar avance de nivel

Estos porcentajes son parámetros iniciales que deberán validarse durante
las pruebas con estudiantes.

### 9.4 Reglas de adaptación

1.  No avanzar por haber completado una pantalla.
2.  Analizar varias respuestas, no una sola.
3.  Repetir contenidos que presenten errores frecuentes.
4.  Combinar ejercicios conocidos con ejercicios nuevos.
5.  Volver a presentar temas dominados para evitar el olvido.
6.  Evitar que el estudiante reciba siempre la misma pregunta.
7.  Dar una explicación después de una respuesta incorrecta.
8.  No penalizar excesivamente el tiempo de respuesta.

### 9.5 Ejemplo de funcionamiento

Si el estudiante domina las tablas del 2 al 5 y falla frecuentemente en
las tablas del 7 y del 8:

1.  El sistema identifica el bajo rendimiento en esas tablas.
2.  Recomienda ejercicios visuales.
3.  Presenta multiplicaciones sencillas con 7 y 8.
4.  Refuerza los errores.
5.  Vuelve a evaluar.
6.  Introduce problemas más complejos cuando exista evidencia de
    dominio.

### 9.6 Pseudocódigo inicial

``` kotlin
fun recommendDifficulty(
    accuracy: Int,
    currentDifficulty: Int
): Int {
    return when {
        accuracy < 60 -> 1
        accuracy < 80 -> currentDifficulty.coerceAtLeast(1)
        accuracy < 90 -> (currentDifficulty + 1).coerceAtMost(3)
        else -> (currentDifficulty + 1).coerceAtMost(3)
    }
}
```

Este ejemplo es una regla inicial, no el motor definitivo. La
implementación real deberá considerar cantidad de respuestas, resultados
recientes, consistencia y tiempo transcurrido desde la última práctica.

------------------------------------------------------------------------

## 10. Generador de ejercicios

El banco de ejercicios combinará:

-   Ejercicios precargados.
-   Operaciones generadas por reglas.
-   Problemas con datos variables.
-   Opciones de respuesta generadas.
-   Explicaciones asociadas al tipo de ejercicio.

### 10.1 Requisitos del generador

-   Evitar resultados fuera del rango pedagógico previsto.
-   Evitar opciones duplicadas.
-   Garantizar que exista una sola respuesta correcta.
-   Validar la respuesta antes de guardarla.
-   Mantener la explicación asociada.
-   Registrar el nivel y el tema.
-   Permitir reproducir un ejercicio incorrecto.

### 10.2 Tipos de ejercicios

  Tipo                 Ejemplo
  -------------------- ---------------------------
  Selección múltiple   ¿Cuánto es 7 × 8?
  Respuesta numérica   Escribe el resultado
  Completar            8 × \_\_ = 56
  Ordenar pasos        Resolver multiplicación
  Problema escrito     Calcular el precio total
  Reparto visual       Dividir objetos en grupos

### 10.3 Validación matemática

Las operaciones deberán verificarse con pruebas unitarias. Los problemas
de dinero deberán utilizar valores enteros en centavos o una
representación decimal exacta, evitando errores de precisión de `Float`
o `Double`.

------------------------------------------------------------------------

## 11. Sistema de evaluación

### 11.1 Evaluación inicial

40 preguntas distribuidas en cinco áreas.

Debe producir:

-   Resultado general.
-   Resultado por tema.
-   Dificultad inicial recomendada.
-   Lista de contenidos que necesitan refuerzo.

### 11.2 Evaluación semanal

La evaluación semanal medirá:

-   Precisión.
-   Consistencia.
-   Errores frecuentes.
-   Capacidad de resolver problemas.
-   Evolución frente a la semana anterior.

### 11.3 Evaluación final

Al terminar la ruta inicial, se realizará una evaluación equivalente al
diagnóstico inicial.

Se compararán:

-   Resultados por tema.
-   Porcentaje de aciertos.
-   Tipos de error.
-   Tiempo de resolución.
-   Nivel de dificultad alcanzado.

No se debe confundir velocidad con aprendizaje. La comprensión y la
exactitud tendrán prioridad.

### 11.4 Niveles de seguimiento

  Resultado   Estado                Acción
  ----------- --------------------- ------------------------
  0--59 %     Necesita reforzar     Volver a explicar
  60--79 %    En progreso           Más práctica
  80--89 %    Buen dominio          Aumentar dificultad
  90--100 %   Dominio provisional   Repasar periódicamente

Un porcentaje alto en una sola sesión no debe marcar automáticamente un
tema como dominado de forma permanente.

------------------------------------------------------------------------

## 12. Gamificación y recompensas

La aplicación tendrá recompensas moderadas para fomentar la constancia.

### 12.1 Elementos

-   Estrellas por esfuerzo y actividades completadas.
-   Trofeos por dominar temas.
-   Medallas por completar semanas.
-   Robot que acompaña al estudiante.
-   Rachas de estudio.
-   Desafíos opcionales.

### 12.2 Reglas

-   Premiar el esfuerzo y la mejora.
-   No premiar únicamente la velocidad.
-   No castigar al estudiante por equivocarse.
-   No utilizar mensajes de presión.
-   Permitir descansos.
-   Evitar clasificaciones públicas o comparaciones entre niños.

------------------------------------------------------------------------

## 13. Seguridad, privacidad y funcionamiento offline

### 13.1 Datos locales

La primera versión almacenará los datos en el dispositivo:

-   Nombre del estudiante.
-   Perfil.
-   Respuestas.
-   Historial.
-   Progreso.
-   Logros.
-   Preferencias.

### 13.2 Privacidad

-   No solicitar datos innecesarios.
-   No solicitar ubicación.
-   No requerir correo ni teléfono.
-   No incluir publicidad en la primera versión.
-   No transmitir datos a terceros.
-   Permitir reiniciar el progreso desde una sección protegida para
    adultos.

### 13.3 Funcionamiento sin Internet

Todo el contenido necesario debe estar incluido en la instalación o en
la base local:

-   Lecciones.
-   Ejercicios.
-   Explicaciones.
-   Imágenes.
-   Reglas adaptativas.
-   Datos del estudiante.

La aplicación debe poder abrirse, enseñar, evaluar y guardar progreso
sin conexión.

------------------------------------------------------------------------

## 14. Plan de desarrollo técnico

### Fase 1. Fundamentos

-   Crear proyecto Android.
-   Configurar Kotlin.
-   Configurar Compose.
-   Configurar Material 3.
-   Configurar navegación.
-   Configurar Room.
-   Crear tema visual.
-   Crear pantalla de bienvenida.
-   Crear perfil local.

**Criterio de salida:** la aplicación abre y permite ingresar al panel
principal.

### Fase 2. Base educativa

-   Crear entidades.
-   Crear DAO.
-   Crear repositorios.
-   Crear temas.
-   Crear lecciones.
-   Crear banco inicial.
-   Cargar datos iniciales.

**Criterio de salida:** los cinco módulos se muestran desde la base de
datos local.

### Fase 3. Motor de ejercicios

-   Generador de operaciones.
-   Selección de respuestas.
-   Respuesta numérica.
-   Validación.
-   Explicaciones.
-   Registro de resultados.

**Criterio de salida:** el estudiante resuelve ejercicios y cada
respuesta queda guardada.

### Fase 4. Diagnóstico

-   Crear las 40 preguntas.
-   Registrar respuestas.
-   Calcular resultados por área.
-   Establecer nivel inicial.
-   Recomendar lecciones.

**Criterio de salida:** el diagnóstico determina un punto de partida por
tema.

### Fase 5. Aprendizaje adaptativo

-   Calcular dominio.
-   Detectar errores frecuentes.
-   Seleccionar dificultad.
-   Recomendar ejercicios.
-   Programar repasos.
-   Evitar repetición excesiva.

**Criterio de salida:** las actividades cambian según el rendimiento.

### Fase 6. Seguimiento

-   Dashboard de progreso.
-   Estadísticas.
-   Gráficos.
-   Logros.
-   Resumen semanal.
-   Sección para padres.

**Criterio de salida:** el adulto puede consultar el progreso y las
áreas de refuerzo.

### Fase 7. Pruebas y publicación

-   Pruebas unitarias.
-   Pruebas de base de datos.
-   Pruebas de navegación.
-   Pruebas sin Internet.
-   Pruebas en diferentes tamaños de pantalla.
-   Revisión de accesibilidad.
-   Generación de APK.
-   Prueba de instalación y actualización.

**Criterio de salida:** versión estable que conserva el progreso y
funciona sin conexión.

------------------------------------------------------------------------

## 15. Pruebas necesarias

### 15.1 Pruebas matemáticas

-   Tablas del 2 al 10.
-   Multiplicaciones con llevadas.
-   Multiplicaciones de varias cifras.
-   Divisiones exactas.
-   Divisiones con residuo.
-   Sumas y restas de dinero.
-   Multiplicaciones de precios.
-   Cálculo de vueltos.
-   Conversiones de medidas.

### 15.2 Pruebas de persistencia

-   Guardar el perfil.
-   Cerrar y abrir la aplicación.
-   Verificar que el perfil continúa.
-   Guardar respuestas.
-   Verificar historial.
-   Actualizar progreso.
-   Verificar integridad de relaciones.

### 15.3 Pruebas de aprendizaje adaptativo

-   Rendimiento bajo.
-   Rendimiento intermedio.
-   Rendimiento alto.
-   Errores repetidos.
-   Mejoría progresiva.
-   Repaso de contenidos dominados.

### 15.4 Pruebas de experiencia

-   Tamaño de botones.
-   Legibilidad.
-   Navegación sencilla.
-   Comprensión de instrucciones.
-   Mensajes de error.
-   Uso por niños de 9 a 10 años.

------------------------------------------------------------------------

## 16. Criterios de aceptación de la primera versión

-   [ ] La aplicación funciona sin Internet.
-   [ ] El estudiante puede crear un perfil local.
-   [ ] El nombre se conserva al cerrar y abrir la aplicación.
-   [ ] Se muestra el dashboard.
-   [ ] Se muestran los cinco módulos.
-   [ ] El diagnóstico contiene 40 preguntas.
-   [ ] Los ejercicios tienen respuestas verificables.
-   [ ] Se guardan respuestas correctas e incorrectas.
-   [ ] El progreso se conserva.
-   [ ] Se calcula el rendimiento por tema.
-   [ ] El motor recomienda ejercicios según resultados.
-   [ ] Se muestran explicaciones.
-   [ ] Se pueden consultar estadísticas.
-   [ ] El contenido está en español.
-   [ ] Los problemas de dinero utilizan córdobas.
-   [ ] El diseño es adecuado para la edad objetivo.

------------------------------------------------------------------------

## 17. Estado de la primera entrega generada

Se creó un proyecto inicial comprimido con nombre
`MateKids4_Android_Starter.zip`.

Incluye:

-   Configuración Gradle.
-   Catálogo de dependencias.
-   Manifest.
-   MainActivity.
-   Configuración inicial de Room.
-   Entidades y DAO.
-   Carga inicial de temas.
-   Navegación Compose.
-   Tema visual.
-   Componente robot de demostración.
-   Pantalla de bienvenida.
-   Dashboard.
-   Diagnóstico de demostración.
-   Pantallas de lecciones.
-   Pantalla de progreso.

### Limitaciones conocidas del starter

Esta entrega es un esqueleto inicial, no una versión final validada en
dispositivo.

-   El nombre ingresado en bienvenida todavía no se persiste.
-   El diagnóstico incluido contiene cinco preguntas de demostración, no
    las 40 previstas.
-   Las respuestas de práctica todavía no se guardan.
-   El motor adaptativo está diseñado conceptualmente, pero no
    implementado.
-   La pantalla de progreso muestra datos de demostración.
-   Falta completar las lecciones y el banco de ejercicios.
-   Deben añadirse pruebas automatizadas y migraciones.
-   Debe incorporarse la ilustración final del robot.
-   Debe generarse y comprobarse el Gradle Wrapper.

El starter debe abrirse y sincronizarse en Android Studio para comprobar
las versiones y corregir cualquier ajuste de entorno antes de continuar.

------------------------------------------------------------------------

## 18. Orden recomendado para continuar

El siguiente orden minimiza retrabajo:

1.  Corregir y validar la compilación del starter en Android Studio.
2.  Implementar persistencia real del perfil.
3.  Completar el modelo de lecciones y ejercicios.
4.  Crear el banco de ejercicios de tablas.
5.  Implementar el generador y validador matemático.
6.  Registrar todas las respuestas en Room.
7.  Construir el diagnóstico completo de 40 preguntas.
8.  Implementar el cálculo de dominio.
9.  Implementar la selección adaptativa.
10. Completar los módulos de multiplicaciones, divisiones, dinero y
    medidas.
11. Construir estadísticas y reportes.
12. Probar con ejercicios y sesiones reales.

------------------------------------------------------------------------

## 19. Visión final

MateKids 4° será un entrenador matemático local, diseñado para acompañar
a un estudiante de cuarto grado.

Su ciclo principal de aprendizaje será:

``` text
DIAGNOSTICAR
     |
     v
IDENTIFICAR DIFICULTADES
     |
     v
EXPLICAR EL CONTENIDO
     |
     v
PRACTICAR
     |
     v
EVALUAR RESPUESTAS
     |
     v
ACTUALIZAR PROGRESO
     |
     v
ADAPTAR LOS SIGUIENTES EJERCICIOS
     |
     +------> REPETIR EL CICLO
```

La prioridad del proyecto es que el estudiante comprenda las
operaciones, aprenda a resolver problemas y gane confianza matemática.
La tecnología, las recompensas y las animaciones deben estar al servicio
de ese objetivo.
