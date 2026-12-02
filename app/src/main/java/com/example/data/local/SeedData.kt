package com.example.data.local

import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.LessonEntity
import com.example.data.local.entity.StudyWeekEntity
import com.example.data.local.entity.TopicEntity
import org.json.JSONArray

object SeedData {

    fun optionsToJson(options: List<String>): String {
        val array = JSONArray()
        options.forEach { array.put(it) }
        return array.toString()
    }

    fun jsonToOptions(json: String): List<String> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            List(array.length()) { index -> array.getString(index) }
        }.getOrDefault(emptyList())
    }

    val initialTopics = listOf(
        TopicEntity(
            code = "TABLES",
            title = "Tablas de multiplicar",
            description = "Domina las tablas del 2 al 10 con trucos, patrones y retos divertidos.",
            icon = "grid",
            sortOrder = 1
        ),
        TopicEntity(
            code = "MULTIPLICATION",
            title = "Multiplicaciones",
            description = "Resuelve multiplicaciones de dos y tres cifras paso a paso y con llevadas.",
            icon = "multiply",
            sortOrder = 2
        ),
        TopicEntity(
            code = "DIVISION",
            title = "Divisiones",
            description = "Aprende a repartir en partes iguales, divisiones exactas y con residuo.",
            icon = "divide",
            sortOrder = 3
        ),
        TopicEntity(
            code = "MONEY",
            title = "Problemas de dinero",
            description = "Calcula precios, compras y vueltos usando córdobas (C$) de la vida diaria.",
            icon = "money",
            sortOrder = 4
        ),
        TopicEntity(
            code = "MEASURES",
            title = "Problemas de medidas",
            description = "Practica longitud, peso y capacidad con conversiones y situaciones reales.",
            icon = "measure",
            sortOrder = 5
        )
    )

    fun buildStudyWeeks(planId: Long): List<StudyWeekEntity> = listOf(
        StudyWeekEntity(
            planId = planId,
            weekNumber = 1,
            title = "Semana 1: Tablas de multiplicar",
            focusSummary = "Lunes (2, 3 y 4) • Martes (5 y 6) • Miércoles (7 y 8) • Jueves (9 y 10) • Viernes (Repaso)."
        ),
        StudyWeekEntity(
            planId = planId,
            weekNumber = 2,
            title = "Semana 2: Multiplicaciones",
            focusSummary = "Dos cifras por una cifra, llevadas de tres cifras, dos por dos cifras y problemas."
        ),
        StudyWeekEntity(
            planId = planId,
            weekNumber = 3,
            title = "Semana 3: Divisiones",
            focusSummary = "Reparto visual, divisiones exactas, divisiones con residuo y comprobación."
        ),
        StudyWeekEntity(
            planId = planId,
            weekNumber = 4,
            title = "Semana 4: Dinero y medidas",
            focusSummary = "Compras y vueltos en córdobas (C$), longitud, peso y capacidad."
        )
    )

    val initialAchievements = listOf(
        AchievementEntity(
            code = "FIRST_STEPS",
            name = "Primer despegue",
            description = "Creaste tu perfil y comenzaste tu aventura matemática con MateBot.",
            iconName = "rocket"
        ),
        AchievementEntity(
            code = "DIAGNOSTIC_HERO",
            name = "Explorador curioso",
            description = "Completaste el diagnóstico inicial de 40 preguntas.",
            iconName = "explore"
        ),
        AchievementEntity(
            code = "TABLES_SPARK",
            name = "Amigo de las tablas",
            description = "Alcanzaste al menos 80 % de dominio en las tablas de multiplicar.",
            iconName = "grid"
        ),
        AchievementEntity(
            code = "MULTIPLY_MASTER",
            name = "Constructor de productos",
            description = "Alcanzaste al menos 80 % de dominio en multiplicaciones.",
            iconName = "multiply"
        ),
        AchievementEntity(
            code = "DIVISION_SHERIFF",
            name = "Maestro del reparto",
            description = "Alcanzaste al menos 80 % de dominio en divisiones.",
            iconName = "divide"
        ),
        AchievementEntity(
            code = "CORDOBA_SAVER",
            name = "Comprador inteligente",
            description = "Alcanzaste al menos 80 % de dominio en problemas de dinero.",
            iconName = "money"
        ),
        AchievementEntity(
            code = "MEASURE_PRO",
            name = "Experto en medidas",
            description = "Alcanzaste al menos 80 % de dominio en problemas de medidas.",
            iconName = "measure"
        ),
        AchievementEntity(
            code = "CONSTANCY_50",
            name = "Estrella constante",
            description = "Respondiste 50 ejercicios con dedicación.",
            iconName = "star"
        )
    )

    fun buildLessons(topicMap: Map<String, Long>): List<LessonEntity> {
        val tTables = topicMap.getValue("TABLES")
        val tMult = topicMap.getValue("MULTIPLICATION")
        val tDiv = topicMap.getValue("DIVISION")
        val tMoney = topicMap.getValue("MONEY")
        val tMeasures = topicMap.getValue("MEASURES")

        return listOf(
            // TABLES (3 lessons)
            LessonEntity(
                topicId = tTables,
                topicCode = "TABLES",
                title = "Tablas del 2, 3, 4 y 5: grupos iguales",
                explanation = "Multiplicar es sumar grupos del mismo tamaño más rápido. Por ejemplo, 4 × 6 significa 4 grupos de 6.",
                workedExample = "Ejemplo resuelto:\n4 × 6 = 6 + 6 + 6 + 6 = 24.\n¡También puedes recordar que 2 × 6 = 12 y el doble de 12 es 24!",
                guidedQuestion = "Si tienes 4 cajas con 5 lápices cada una, ¿cuántos lápices tienes en total?",
                guidedOptionsJson = optionsToJson(listOf("18", "20", "24", "25")),
                guidedAnswer = "20",
                guidedHint = "Cuenta de 5 en 5 cuatro veces: 5, 10, 15...",
                summary = "Aprendiste que multiplicar suma grupos iguales rápidamente.",
                difficulty = 1,
                sortOrder = 1
            ),
            LessonEntity(
                topicId = tTables,
                topicCode = "TABLES",
                title = "Tablas del 6, 7 y 8: trucos para recordar",
                explanation = "Las tablas del 6, 7 y 8 son más fáciles si usas multiplicaciones que ya conoces. Por ejemplo, 7 × 8 es igual a (5 × 8) + (2 × 8).",
                workedExample = "Ejemplo resuelto:\n7 × 8:\n5 × 8 = 40\n2 × 8 = 16\n40 + 16 = 56.\nAsí que 7 × 8 = 56.",
                guidedQuestion = "Usa el truco de separar: ¿cuánto es 6 × 7?",
                guidedOptionsJson = optionsToJson(listOf("36", "42", "48", "49")),
                guidedAnswer = "42",
                guidedHint = "Piensa en 5 × 7 = 35 y súmale un 7 más.",
                summary = "Descomponer una multiplicación difícil en dos fáciles te da mucha seguridad.",
                difficulty = 2,
                sortOrder = 2
            ),
            LessonEntity(
                topicId = tTables,
                topicCode = "TABLES",
                title = "Tablas del 9 y 10: patrones mágicos",
                explanation = "En la tabla del 10 solo agregas un cero al final. En la tabla del 9, las cifras del resultado siempre suman 9 (por ejemplo, 9 × 4 = 36 y 3 + 6 = 9).",
                workedExample = "Ejemplo resuelto:\n9 × 5 = 45 (4 + 5 = 9).\nTambién puedes hacer (10 × 5) - 5 = 50 - 5 = 45.",
                guidedQuestion = "¿Qué número falta en 9 × __ = 63?",
                guidedOptionsJson = optionsToJson(listOf("6", "7", "8", "9")),
                guidedAnswer = "7",
                guidedHint = "Prueba con 10 × 7 = 70 y réstale 7.",
                summary = "El truco de multiplicar por 10 y restar una vez hace fácil la tabla del 9.",
                difficulty = 2,
                sortOrder = 3
            ),

            // MULTIPLICATION (3 lessons)
            LessonEntity(
                topicId = tMult,
                topicCode = "MULTIPLICATION",
                title = "Dos cifras por una cifra",
                explanation = "Para multiplicar un número de dos cifras por uno de una cifra, primero multiplica las unidades y luego las decenas.",
                workedExample = "Ejemplo resuelto: 24 × 3\n1) Unidades: 4 × 3 = 12 (escribo 2 y llevo 1).\n2) Decenas: 2 × 3 = 6, más 1 que llevaba = 7.\nResultado: 72.",
                guidedQuestion = "¿Cuánto es 23 × 4?",
                guidedOptionsJson = optionsToJson(listOf("82", "92", "84", "96")),
                guidedAnswer = "92",
                guidedHint = "Unidades: 3 × 4 = 12 (llevas 1). Decenas: 2 × 4 + 1 = 9.",
                summary = "Siempre comienza multiplicando las unidades y suma lo que llevas a las decenas.",
                difficulty = 1,
                sortOrder = 1
            ),
            LessonEntity(
                topicId = tMult,
                topicCode = "MULTIPLICATION",
                title = "Tres cifras por una cifra con llevadas",
                explanation = "Seguimos el mismo orden: unidades, decenas y centenas. Cada vez que pases de 9, anota la llevada en la columna siguiente.",
                workedExample = "Ejemplo resuelto: 125 × 4\n1) 5 × 4 = 20 (escribo 0, llevo 2).\n2) 2 × 4 = 8 + 2 = 10 (escribo 0, llevo 1).\n3) 1 × 4 = 4 + 1 = 5.\nResultado: 500.",
                guidedQuestion = "Calcula 134 × 3:",
                guidedOptionsJson = optionsToJson(listOf("392", "402", "412", "302")),
                guidedAnswer = "402",
                guidedHint = "4 × 3 = 12 (llevas 1); 3 × 3 + 1 = 10 (llevas 1); 1 × 3 + 1 = 4.",
                summary = "Ordenar unidades, decenas y centenas evita errores en multiplicaciones grandes.",
                difficulty = 2,
                sortOrder = 2
            ),
            LessonEntity(
                topicId = tMult,
                topicCode = "MULTIPLICATION",
                title = "Dos cifras por dos cifras y problemas",
                explanation = "Multiplica primero por las unidades del segundo número, luego por las decenas (dejando un espacio o cero a la derecha) y suma ambos resultados.",
                workedExample = "Ejemplo resuelto: 24 × 12\n1) 24 × 2 = 48\n2) 24 × 10 = 240\n3) 48 + 240 = 288.",
                guidedQuestion = "Una tienda vende 8 cuadernos a C$35 cada uno. ¿Cuánto cuestan en total?",
                guidedOptionsJson = optionsToJson(listOf("C$240", "C$270", "C$280", "C$320")),
                guidedAnswer = "C$280",
                guidedHint = "Multiplica 35 × 8: 5 × 8 = 40 (llevas 4), 3 × 8 + 4 = 28.",
                summary = "Separar en unidades y decenas hace sencillas las multiplicaciones de dos cifras.",
                difficulty = 3,
                sortOrder = 3
            ),

            // DIVISION (3 lessons)
            LessonEntity(
                topicId = tDiv,
                topicCode = "DIVISION",
                title = "La división como reparto justo",
                explanation = "Dividir es repartir una cantidad en grupos iguales. Puedes comprobar cualquier división multiplicando el resultado por el divisor.",
                workedExample = "Ejemplo resuelto:\nUna maestra tiene 36 lápices y desea repartirlos entre 4 estudiantes.\n36 ÷ 4 = 9 lápices por estudiante.\nComprobación: 9 × 4 = 36.",
                guidedQuestion = "Si repartes 48 calcomanías entre 6 amigos en partes iguales, ¿cuántas recibe cada uno?",
                guidedOptionsJson = optionsToJson(listOf("6", "7", "8", "9")),
                guidedAnswer = "8",
                guidedHint = "Busca qué número multiplicado por 6 da 48.",
                summary = "La multiplicación es la mejor amiga de la división para comprobar tu respuesta.",
                difficulty = 1,
                sortOrder = 1
            ),
            LessonEntity(
                topicId = tDiv,
                topicCode = "DIVISION",
                title = "Divisiones exactas de varias cifras",
                explanation = "Cuando el número es grande, dividimos cifra por cifra de izquierda a derecha.",
                workedExample = "Ejemplo resuelto: 125 ÷ 5\n1) Tomamos 12: ¿cuántas veces cabe 5 en 12? 2 veces (2 × 5 = 10), sobran 2.\n2) Bajamos el 5 y formamos 25.\n3) 25 ÷ 5 = 5.\nResultado: 25.",
                guidedQuestion = "¿Cuánto es 144 ÷ 4?",
                guidedOptionsJson = optionsToJson(listOf("32", "34", "36", "38")),
                guidedAnswer = "36",
                guidedHint = "14 ÷ 4 = 3 y sobran 2. Luego baja el 4 para formar 24 ÷ 4.",
                summary = "Dividir de izquierda a derecha te permite resolver números grandes con calma.",
                difficulty = 2,
                sortOrder = 2
            ),
            LessonEntity(
                topicId = tDiv,
                topicCode = "DIVISION",
                title = "Divisiones con residuo (lo que sobra)",
                explanation = "A veces al repartir en partes iguales sobra una pequeña cantidad que no alcanza para dar uno más a cada grupo. A eso lo llamamos residuo.",
                workedExample = "Ejemplo resuelto: 25 ÷ 4\n4 × 6 = 24.\nComo teníamos 25, sobra 1.\nResultado: 6, residuo 1.\nComprobación: (4 × 6) + 1 = 25.",
                guidedQuestion = "Si repartes 29 galletas en 4 platos por igual, ¿cuántas galletas sobran (residuo)?",
                guidedOptionsJson = optionsToJson(listOf("0", "1", "2", "3")),
                guidedAnswer = "1",
                guidedHint = "4 × 7 = 28. ¿Cuánto falta para llegar a 29?",
                summary = "El residuo siempre debe ser menor que el número de grupos entre los que repartes.",
                difficulty = 3,
                sortOrder = 3
            ),

            // MONEY (2 lessons)
            LessonEntity(
                topicId = tMoney,
                topicCode = "MONEY",
                title = "Sumar precios y calcular vueltos en C$",
                explanation = "En Nicaragua usamos córdobas (C$). Para calcular el vuelto, primero suma el total de tu compra y luego réstalo del billete con que pagas.",
                workedExample = "Ejemplo resuelto:\nTres productos cuestan C$45 cada uno.\nTotal: 3 × 45 = C$135.\nSi pagas con un billete de C$200:\nVuelto = 200 - 135 = C$65.",
                guidedQuestion = "Compras una fruta a C$28 y un jugo a C$32. Si pagas con C$100, ¿cuánto vuelto recibes?",
                guidedOptionsJson = optionsToJson(listOf("C$30", "C$40", "C$50", "C$60")),
                guidedAnswer = "C$40",
                guidedHint = "Primero suma 28 + 32 = 60. Luego resta 100 - 60.",
                summary = "Calcular bien el total y el vuelto te ayuda en cada compra cotidiana.",
                difficulty = 1,
                sortOrder = 1
            ),
            LessonEntity(
                topicId = tMoney,
                topicCode = "MONEY",
                title = "Multiplicar precios y repartir gastos",
                explanation = "Cuando compras varios artículos del mismo precio, multiplica. Cuando varias personas pagan un gasto igual, divide.",
                workedExample = "Ejemplo resuelto:\n5 cuadernos cuestan C$36 cada uno.\n5 × 36 = C$180.\nSi 4 hermanos comparten un regalo de C$240 por igual:\n240 ÷ 4 = C$60 cada uno.",
                guidedQuestion = "Cuatro amigos juntan dinero para comprar un balón de C$320 en partes iguales. ¿Cuánto aporta cada uno?",
                guidedOptionsJson = optionsToJson(listOf("C$60", "C$70", "C$80", "C$90")),
                guidedAnswer = "C$80",
                guidedHint = "Divide 320 ÷ 4. Piensa primero en 32 ÷ 4.",
                summary = "Identifica si debes multiplicar o dividir leyendo con atención la pregunta del problema.",
                difficulty = 2,
                sortOrder = 2
            ),

            // MEASURES (2 lessons)
            LessonEntity(
                topicId = tMeasures,
                topicCode = "MEASURES",
                title = "Longitud: milímetros, centímetros, metros y kilómetros",
                explanation = "Usamos el metro (m) y el centímetro (cm) para medir objetos y distancias. Recuerda: 1 metro = 100 centímetros y 1 kilómetro = 1,000 metros.",
                workedExample = "Ejemplo resuelto:\nUna cinta mide 240 centímetros y se divide en 4 partes iguales.\n240 ÷ 4 = 60 centímetros por parte.",
                guidedQuestion = "¿Cuántos centímetros hay en 3 metros?",
                guidedOptionsJson = optionsToJson(listOf("30 cm", "100 cm", "300 cm", "3,000 cm")),
                guidedAnswer = "300 cm",
                guidedHint = "Si 1 metro tiene 100 cm, multiplica 3 × 100.",
                summary = "Multiplicar o dividir por 10, 100 o 1,000 convierte rápidamente entre medidas.",
                difficulty = 1,
                sortOrder = 1
            ),
            LessonEntity(
                topicId = tMeasures,
                topicCode = "MEASURES",
                title = "Peso y capacidad: gramos, kilogramos, mililitros y litros",
                explanation = "El peso se mide en gramos (g) y kilogramos (kg): 1 kg = 1,000 g. Los líquidos se miden en mililitros (mL) y litros (L): 1 L = 1,000 mL.",
                workedExample = "Ejemplo resuelto:\nUna jarra tiene 2 litros de agua fresca (2,000 mL). Si llenamos vasos de 250 mL, alcanzará para:\n2,000 ÷ 250 = 8 vasos.",
                guidedQuestion = "Una bolsa de arroz pesa 2 kilogramos. ¿Cuántos gramos pesa en total?",
                guidedOptionsJson = optionsToJson(listOf("200 g", "1,000 g", "2,000 g", "20 g")),
                guidedAnswer = "2,000 g",
                guidedHint = "Recuerda que 1 kilogramo equivale a 1,000 gramos.",
                summary = "Tanto 1 kilogramo como 1 litro equivalen a 1,000 unidades pequeñas (g o mL).",
                difficulty = 2,
                sortOrder = 2
            )
        )
    }

    fun buildSeedExercises(lessons: List<LessonEntity>): List<ExerciseEntity> {
        val byTopic = lessons.groupBy { it.topicCode }
        val list = mutableListOf<ExerciseEntity>()

        fun firstLesson(topic: String, diff: Int): Long {
            val candidates = byTopic[topic].orEmpty()
            return (candidates.firstOrNull { it.difficulty == diff } ?: candidates.first()).id
        }

        // Curated word problems & step-order exercises to enrich adaptive generator
        list += ExerciseEntity(
            lessonId = firstLesson("TABLES", 1),
            topicCode = "TABLES",
            exerciseType = "MULTIPLE_CHOICE",
            question = "¿Cuánto es 4 × 6?",
            correctAnswer = "24",
            optionsJson = optionsToJson(listOf("20", "24", "26", "28")),
            explanation = "4 grupos de 6 suman 24 (6 + 6 + 6 + 6 = 24).",
            hint = "Suma 6 cuatro veces o calcula el doble de 12.",
            difficulty = 1
        )
        list += ExerciseEntity(
            lessonId = firstLesson("TABLES", 2),
            topicCode = "TABLES",
            exerciseType = "MISSING_FACTOR",
            question = "Completa el número que falta: 7 × __ = 56",
            correctAnswer = "8",
            optionsJson = optionsToJson(listOf("6", "7", "8", "9")),
            explanation = "7 × 8 = 56. Puedes comprobarlo con (5 × 8) + (2 × 8) = 40 + 16 = 56.",
            hint = "7 × 7 = 49, ¿cuánto falta para 56?",
            difficulty = 2
        )
        list += ExerciseEntity(
            lessonId = firstLesson("TABLES", 2),
            topicCode = "TABLES",
            exerciseType = "NUMERIC_INPUT",
            question = "Escribe el resultado de 9 × 5:",
            correctAnswer = "45",
            optionsJson = "[]",
            explanation = "9 × 5 = 45. Truco: 10 × 5 = 50 y 50 - 5 = 45.",
            hint = "Multiplica 5 × 10 y réstale 5.",
            difficulty = 2
        )
        list += ExerciseEntity(
            lessonId = firstLesson("MULTIPLICATION", 1),
            topicCode = "MULTIPLICATION",
            exerciseType = "NUMERIC_INPUT",
            question = "Resuelve 24 × 3:",
            correctAnswer = "72",
            optionsJson = "[]",
            explanation = "Unidades: 4 × 3 = 12 (llevas 1). Decenas: 2 × 3 + 1 = 7. Resultado: 72.",
            hint = "Multiplica primero 4 × 3 y recuerda llevar 1.",
            difficulty = 1
        )
        list += ExerciseEntity(
            lessonId = firstLesson("MULTIPLICATION", 2),
            topicCode = "MULTIPLICATION",
            exerciseType = "WORD_PROBLEM",
            question = "Una librería vende 8 cuadernos a C$35 cada uno. ¿Cuánto cuestan en total?",
            correctAnswer = "280",
            optionsJson = optionsToJson(listOf("240", "260", "280", "315")),
            explanation = "8 × 35 = 280. Primero 8 × 5 = 40 (llevo 4), luego 8 × 3 = 24 + 4 = 28.",
            hint = "Multiplica 35 × 8 empezando por las unidades.",
            difficulty = 2
        )
        list += ExerciseEntity(
            lessonId = firstLesson("MULTIPLICATION", 3),
            topicCode = "MULTIPLICATION",
            exerciseType = "NUMERIC_INPUT",
            question = "Calcula 24 × 12:",
            correctAnswer = "288",
            optionsJson = "[]",
            explanation = "24 × 2 = 48 y 24 × 10 = 240. Al sumar 48 + 240 obtenemos 288.",
            hint = "Calcula 24 × 2 y súmale 24 × 10.",
            difficulty = 3
        )
        list += ExerciseEntity(
            lessonId = firstLesson("DIVISION", 1),
            topicCode = "DIVISION",
            exerciseType = "VISUAL_SHARING",
            question = "Una maestra tiene 36 lápices y desea repartirlos entre 4 estudiantes. ¿Cuántos lápices recibe cada uno?",
            correctAnswer = "9",
            optionsJson = optionsToJson(listOf("7", "8", "9", "10")),
            explanation = "36 ÷ 4 = 9 lápices por estudiante, porque 9 × 4 = 36.",
            hint = "Busca qué número multiplicado por 4 da 36.",
            difficulty = 1
        )
        list += ExerciseEntity(
            lessonId = firstLesson("DIVISION", 2),
            topicCode = "DIVISION",
            exerciseType = "NUMERIC_INPUT",
            question = "Resuelve 125 ÷ 5:",
            correctAnswer = "25",
            optionsJson = "[]",
            explanation = "12 ÷ 5 = 2 y sobran 2; bajamos el 5 para formar 25; 25 ÷ 5 = 5. Total: 25.",
            hint = "Piensa en 100 ÷ 5 = 20 más 25 ÷ 5 = 5.",
            difficulty = 2
        )
        list += ExerciseEntity(
            lessonId = firstLesson("DIVISION", 3),
            topicCode = "DIVISION",
            exerciseType = "MULTIPLE_CHOICE",
            question = "Al dividir 25 ÷ 4, ¿cuál es el cociente y el residuo?",
            correctAnswer = "6, residuo 1",
            optionsJson = optionsToJson(listOf("5, residuo 5", "6, residuo 1", "6, residuo 2", "7, residuo 0")),
            explanation = "4 × 6 = 24 y sobra 1 para llegar a 25. Por eso es 6, residuo 1.",
            hint = "Busca el número de la tabla del 4 más cercano a 25 sin pasarte.",
            difficulty = 3
        )
        list += ExerciseEntity(
            lessonId = firstLesson("MONEY", 2),
            topicCode = "MONEY",
            exerciseType = "WORD_PROBLEM",
            question = "Tres productos cuestan C$45 cada uno. Si pagas con C$200, ¿cuánto vuelto recibes en córdobas?",
            correctAnswer = "65",
            optionsJson = optionsToJson(listOf("55", "65", "75", "135")),
            explanation = "3 × 45 = C$135 en total. Luego 200 - 135 = C$65 de vuelto.",
            hint = "Primero multiplica 3 × 45 y luego réstalo de 200.",
            difficulty = 2
        )
        list += ExerciseEntity(
            lessonId = firstLesson("MEASURES", 2),
            topicCode = "MEASURES",
            exerciseType = "WORD_PROBLEM",
            question = "Una cinta mide 240 centímetros y se divide en 4 partes iguales. ¿Cuántos centímetros mide cada parte?",
            correctAnswer = "60",
            optionsJson = optionsToJson(listOf("40", "50", "60", "80")),
            explanation = "240 ÷ 4 = 60 centímetros por parte.",
            hint = "Divide 24 ÷ 4 y agrega el cero al final.",
            difficulty = 2
        )
        return list
    }
}
