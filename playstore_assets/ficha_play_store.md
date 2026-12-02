# Ficha lista para Google Play Console — MateKids 4°

## 1. Datos principales de la ficha
- **Nombre de la app (11 caracteres / máx. 30):** `MateKids 4°`
- **Idioma predeterminado:** Español (Latinoamérica / es-419)
- **Categoría:** Educación
- **Descripción breve (76 caracteres / máx. 80):**
  `Matemáticas de 4° grado sin conexión: tablas, multiplicar, dividir y más.`

## 2. Descripción completa sugerida
MateKids 4° es un entrenador matemático diseñado para estudiantes de 9 a 10 años (cuarto grado de primaria) que desean reforzar sus habilidades paso a paso, sin prisas y sin necesidad de Internet.

Junto a MateBot, el estudiante avanza a su propio ritmo con colores cálidos y suaves que cuidan la vista:

• Acceso libre sin cuentas ni contraseñas: solo escribe tu nombre y comienza a aprender.
• Diagnóstico inicial de 40 preguntas para conocer fortalezas y temas por reforzar.
• Cinco módulos completos: Tablas de multiplicar, Multiplicaciones, Divisiones, Problemas de dinero en córdobas (C$) y Problemas de medidas (longitud, peso y capacidad).
• Lecciones paso a paso con explicación breve, ejemplo resuelto, ejercicio guiado y resumen.
• Aprendizaje adaptativo local: los ejercicios ajustan su dificultad según el desempeño real y dan pistas útiles ante cada error.
• Plan semanal de 4 semanas con sesiones breves de 35 minutos y recordatorio opcional de lectura diaria.
• Sección para padres protegida con filtro matemático para consultar progreso, tiempo de estudio, dificultades detectadas y reiniciar avances si se desea.

## 3. Recursos gráficos generados
- **Ícono de la aplicación (512 × 512 PNG):** `playstore_assets/matekids4_icon_512.png`
- **Gráfico de funciones (1024 × 500 PNG):** `playstore_assets/matekids4_feature_graphic_1024x500.png`
- **Íconos adaptativos y legacy:** incluidos en `app/src/main/res/mipmap-*/` y `app/src/main/res/drawable/`

## 4. Seguridad de datos y Política de Familias de Google Play
- **¿Recopila o comparte datos del usuario?** No. Toda la información (nombre local, respuestas, progreso y logros) se guarda únicamente en la base local del dispositivo (SQLite/Room).
- **Permisos solicitados:** Ninguno (0 permisos sensibles, ni siquiera acceso a Internet).
- **Anuncios y compras dentro de la app:** Ninguno.
- **Público objetivo:** Niños de 9 a 10 años (Política de Familias / Diseñado para Familias).

## 5. Generación del Android App Bundle (.aab) firmado
En AI Studio puedes exportar el **AAB** desde el menú de configuración, o compilarlo localmente configurando las variables `KEYSTORE_PATH`, `STORE_PASSWORD` y `KEY_PASSWORD` y ejecutando `gradle :app:bundleRelease`.
