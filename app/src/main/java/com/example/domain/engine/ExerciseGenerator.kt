package com.example.domain.engine

import com.example.data.local.SeedData
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.StudentAnswerEntity
import com.example.domain.model.ExerciseQuestion
import com.example.domain.model.ExerciseType
import com.example.domain.model.TopicCode
import kotlin.random.Random

object ExerciseGenerator {

    fun validateAnswer(question: ExerciseQuestion, userInput: String): Boolean {
        val expected = normalizeAnswer(question.correctAnswer)
        val given = normalizeAnswer(userInput)
        if (expected.isEmpty() || given.isEmpty()) return false
        if (expected == given) return true

        // Allow matching numeric value even if user omitted "C$" or unit suffix when expected has number
        val expectedDigits = expected.replace("c$", "").trim()
        val givenDigits = given.replace("c$", "").trim()
        return expectedDigits == givenDigits
    }

    private fun normalizeAnswer(raw: String): String {
        return raw.trim()
            .lowercase()
            .replace(",", "")
            .replace(" ", "")
    }

    /**
     * Genera el diagnóstico inicial completo de 40 preguntas:
     * 10 Tablas, 10 Multiplicaciones, 10 Divisiones, 5 Dinero (C$), 5 Medidas.
     */
    fun generateDiagnostic40Questions(seed: Int = (System.currentTimeMillis() % 100_000).toInt()): List<ExerciseQuestion> {
        val rng = Random(seed)
        val questions = mutableListOf<ExerciseQuestion>()
        val usedPrompts = mutableSetOf<String>()

        fun addUnique(gen: () -> ExerciseQuestion, count: Int) {
            var attempts = 0
            var added = 0
            while (added < count && attempts < count * 12) {
                attempts++
                val q = gen()
                if (usedPrompts.add(q.question)) {
                    questions += q
                    added++
                }
            }
        }

        // 10 Tablas de multiplicar (nivel 1 y 2)
        addUnique({
            val diff = if (questions.size % 2 == 0) 1 else 2
            generateTableQuestion(difficulty = diff, rng = rng, forceMultipleChoice = true)
        }, 10)

        // 10 Multiplicaciones (niveles 1, 2, 3)
        addUnique({
            val diff = when (questions.count { it.topicCode == TopicCode.MULTIPLICATION }) {
                in 0..3 -> 1
                in 4..7 -> 2
                else -> 3
            }
            generateMultiplicationQuestion(difficulty = diff, rng = rng, forceMultipleChoice = true)
        }, 10)

        // 10 Divisiones (niveles 1, 2, 3)
        addUnique({
            val diff = when (questions.count { it.topicCode == TopicCode.DIVISION }) {
                in 0..3 -> 1
                in 4..7 -> 2
                else -> 3
            }
            generateDivisionQuestion(difficulty = diff, rng = rng, forceMultipleChoice = true)
        }, 10)

        // 5 Dinero en córdobas
        addUnique({
            val diff = if (questions.count { it.topicCode == TopicCode.MONEY } < 2) 1 else 2
            generateMoneyQuestion(difficulty = diff, rng = rng, forceMultipleChoice = true)
        }, 5)

        // 5 Medidas
        addUnique({
            val diff = if (questions.count { it.topicCode == TopicCode.MEASURES } < 2) 1 else 2
            generateMeasuresQuestion(difficulty = diff, rng = rng, forceMultipleChoice = true)
        }, 5)

        return questions
    }

    /**
     * Genera una sesión adaptativa de práctica para un tema específico.
     */
    fun generatePracticeSession(
        topicCode: TopicCode,
        difficulty: Int,
        count: Int = 8,
        weakFactors: List<Int> = emptyList(),
        recentMistakes: List<StudentAnswerEntity> = emptyList(),
        preloadedPool: List<ExerciseEntity> = emptyList(),
        rng: Random = Random(System.currentTimeMillis())
    ): List<ExerciseQuestion> {
        val result = mutableListOf<ExerciseQuestion>()
        val usedPrompts = mutableSetOf<String>()

        // 1. Reproducir hasta 2 preguntas falladas recientemente si aplica (regla 10.1)
        val matchingPoolByText = preloadedPool.associateBy { it.question }
        recentMistakes
            .filter { it.topicCode == topicCode.code }
            .distinctBy { it.questionText }
            .take(2)
            .forEach { mistake ->
                val matched = matchingPoolByText[mistake.questionText]
                if (matched != null && usedPrompts.add(matched.question)) {
                    result += matched.toDomain()
                }
            }

        // 2. Combinar con ejercicios precargados del nivel adecuado
        preloadedPool
            .filter { it.difficulty <= difficulty.coerceAtLeast(1) + 1 }
            .shuffled(rng)
            .take(2)
            .forEach { entity ->
                if (result.size < count && usedPrompts.add(entity.question)) {
                    result += entity.toDomain()
                }
            }

        // 3. Completar con ejercicios generados por reglas adaptativas
        var guard = 0
        while (result.size < count && guard < count * 12) {
            guard++
            val generated = when (topicCode) {
                TopicCode.TABLES -> generateTableQuestion(
                    difficulty = difficulty,
                    weakFactors = weakFactors,
                    rng = rng
                )
                TopicCode.MULTIPLICATION -> generateMultiplicationQuestion(
                    difficulty = difficulty,
                    rng = rng
                )
                TopicCode.DIVISION -> generateDivisionQuestion(
                    difficulty = difficulty,
                    rng = rng
                )
                TopicCode.MONEY -> generateMoneyQuestion(
                    difficulty = difficulty,
                    rng = rng
                )
                TopicCode.MEASURES -> generateMeasuresQuestion(
                    difficulty = difficulty,
                    rng = rng
                )
            }
            if (usedPrompts.add(generated.question)) {
                result += generated
            }
        }

        return result
    }

    /**
     * Genera una sesión mixta adaptativa combinando todos los temas (ideal para repaso diario).
     */
    fun generateMixedDailySession(
        difficultiesByTopic: Map<TopicCode, Int>,
        weakFactors: List<Int>,
        count: Int = 10,
        rng: Random = Random(System.currentTimeMillis())
    ): List<ExerciseQuestion> {
        val topics = TopicCode.entries
        val questions = mutableListOf<ExerciseQuestion>()
        val used = mutableSetOf<String>()
        var idx = 0
        var guard = 0
        while (questions.size < count && guard < 100) {
            guard++
            val topic = topics[idx % topics.size]
            val diff = difficultiesByTopic[topic] ?: 1
            val q = generateSingleQuestion(topic, diff, weakFactors, rng)
            if (used.add(q.question)) {
                questions += q
                idx++
            }
        }
        return questions
    }

    fun generateSingleQuestion(
        topicCode: TopicCode,
        difficulty: Int,
        weakFactors: List<Int> = emptyList(),
        rng: Random = Random(System.currentTimeMillis())
    ): ExerciseQuestion {
        return when (topicCode) {
            TopicCode.TABLES -> generateTableQuestion(difficulty, weakFactors, rng)
            TopicCode.MULTIPLICATION -> generateMultiplicationQuestion(difficulty, rng)
            TopicCode.DIVISION -> generateDivisionQuestion(difficulty, rng)
            TopicCode.MONEY -> generateMoneyQuestion(difficulty, rng)
            TopicCode.MEASURES -> generateMeasuresQuestion(difficulty, rng)
        }
    }

    fun generateTableQuestion(
        difficulty: Int,
        weakFactors: List<Int> = emptyList(),
        rng: Random = Random(System.currentTimeMillis()),
        forceMultipleChoice: Boolean = false
    ): ExerciseQuestion {
        val factorRange = when (difficulty) {
            1 -> listOf(2, 3, 4, 5, 10)
            2 -> listOf(3, 4, 5, 6, 7, 8, 9)
            else -> listOf(6, 7, 8, 9, 10)
        }
        val a = if (weakFactors.isNotEmpty() && rng.nextInt(10) < 6) {
            weakFactors.random(rng)
        } else {
            factorRange.random(rng)
        }
        val b = (2..10).random(rng)
        val product = a * b

        val roll = if (forceMultipleChoice) 0 else rng.nextInt(4)
        return when (roll) {
            1 -> {
                // Factor faltante
                ExerciseQuestion(
                    topicCode = TopicCode.TABLES,
                    exerciseType = ExerciseType.MISSING_FACTOR,
                    question = "Completa el factor que falta: $a × __ = $product",
                    correctAnswer = b.toString(),
                    options = buildUniqueIntOptions(b, rng, min = 2, max = 12),
                    explanation = "$a × $b = $product. Puedes contar de $a en $a exactamente $b veces.",
                    hint = "Piensa: ¿qué número multiplicado por $a da $product?",
                    difficulty = difficulty
                )
            }
            2 -> {
                // Respuesta numérica directa
                ExerciseQuestion(
                    topicCode = TopicCode.TABLES,
                    exerciseType = ExerciseType.NUMERIC_INPUT,
                    question = "Escribe el resultado de $a × $b:",
                    correctAnswer = product.toString(),
                    options = emptyList(),
                    explanation = "$a × $b = $product. Por ejemplo, si sumas $b veces el $a obtienes $product.",
                    hint = if (a == 9) "Truco del 9: calcula 10 × $b = ${10 * b} y réstale $b." else "Intenta separar: (5 × $b) o el doble si es par.",
                    difficulty = difficulty
                )
            }
            3 -> {
                // Problema escrito sencillo con tablas
                val items = listOf("cajas", "bolsas", "paquetes", "bandejas").random(rng)
                val objects = listOf("lápices", "galletas", "calcomanías", "naranjas").random(rng)
                ExerciseQuestion(
                    topicCode = TopicCode.TABLES,
                    exerciseType = ExerciseType.WORD_PROBLEM,
                    question = "Hay $a $items con $b $objects en cada una. ¿Cuántos $objects hay en total?",
                    correctAnswer = product.toString(),
                    options = buildUniqueIntOptions(product, rng, min = 4, max = 120),
                    explanation = "Multiplicamos los grupos por la cantidad en cada grupo: $a × $b = $product.",
                    hint = "Son $a grupos iguales de $b $objects.",
                    difficulty = difficulty
                )
            }
            else -> {
                ExerciseQuestion(
                    topicCode = TopicCode.TABLES,
                    exerciseType = ExerciseType.MULTIPLE_CHOICE,
                    question = "¿Cuánto es $a × $b?",
                    correctAnswer = product.toString(),
                    options = buildUniqueIntOptions(product, rng, min = 4, max = 120),
                    explanation = "$a × $b = $product.",
                    hint = "Suma $a veces el número $b (o $b veces el $a).",
                    difficulty = difficulty
                )
            }
        }
    }

    fun generateMultiplicationQuestion(
        difficulty: Int,
        rng: Random = Random(System.currentTimeMillis()),
        forceMultipleChoice: Boolean = false
    ): ExerciseQuestion {
        return when (difficulty) {
            1 -> {
                val a = (12..49).random(rng)
                val b = (2..5).random(rng)
                val ans = a * b
                val units = a % 10
                val tens = a / 10
                val uProd = units * b
                val carry = uProd / 10
                val type = if (!forceMultipleChoice && rng.nextBoolean()) ExerciseType.NUMERIC_INPUT else ExerciseType.MULTIPLE_CHOICE
                ExerciseQuestion(
                    topicCode = TopicCode.MULTIPLICATION,
                    exerciseType = type,
                    question = if (type == ExerciseType.NUMERIC_INPUT) "Escribe el resultado de $a × $b:" else "¿Cuánto es $a × $b?",
                    correctAnswer = ans.toString(),
                    options = if (type == ExerciseType.MULTIPLE_CHOICE) buildUniqueIntOptions(ans, rng, min = 20, max = 300) else emptyList(),
                    explanation = "Unidades: $units × $b = $uProd (escribo ${uProd % 10} y llevo $carry). Decenas: $tens × $b + $carry = ${tens * b + carry}. Total: $ans.",
                    hint = "Recuerda multiplicar primero las unidades ($units × $b) y sumar lo que llevas a las decenas.",
                    difficulty = 1
                )
            }
            2 -> {
                if (!forceMultipleChoice && rng.nextInt(4) == 0) {
                    // Ordenar pasos de multiplicación
                    val a = 34
                    val b = 6
                    val steps = listOf(
                        "1) Multiplicar las unidades: 4 × 6 = 24 (escribo 4, llevo 2)",
                        "2) Multiplicar las decenas: 3 × 6 = 18",
                        "3) Sumar lo que llevaba: 18 + 2 = 20",
                        "4) Resultado final: 204"
                    )
                    return ExerciseQuestion(
                        topicCode = TopicCode.MULTIPLICATION,
                        exerciseType = ExerciseType.ORDER_STEPS,
                        question = "Ordena los pasos para resolver $a × $b:",
                        correctAnswer = steps.joinToString("|"),
                        options = steps.shuffled(rng),
                        explanation = "Siempre empezamos por las unidades, anotamos la llevada, multiplicamos decenas y sumamos la llevada. 34 × 6 = 204.",
                        hint = "El primer paso siempre comienza por las unidades (el 4).",
                        difficulty = 2,
                        orderedSteps = steps
                    )
                }
                val a = (112..295).random(rng)
                val b = (3..6).random(rng)
                val ans = a * b
                val type = if (!forceMultipleChoice && rng.nextInt(3) == 0) ExerciseType.NUMERIC_INPUT else ExerciseType.MULTIPLE_CHOICE
                ExerciseQuestion(
                    topicCode = TopicCode.MULTIPLICATION,
                    exerciseType = type,
                    question = "¿Cuánto es $a × $b?",
                    correctAnswer = ans.toString(),
                    options = if (type == ExerciseType.MULTIPLE_CHOICE) buildUniqueIntOptions(ans, rng, min = 200, max = 2000) else emptyList(),
                    explanation = "Multiplicamos de derecha a izquierda: unidades, decenas y centenas sumando las llevadas. $a × $b = $ans.",
                    hint = "Comienza por la última cifra de $a multiplicada por $b.",
                    difficulty = 2
                )
            }
            else -> {
                val a = (14..38).random(rng)
                val b = (11..19).random(rng)
                val ans = a * b
                val partUnits = a * (b % 10)
                val partTens = a * (b / 10) * 10
                val type = if (!forceMultipleChoice && rng.nextBoolean()) ExerciseType.NUMERIC_INPUT else ExerciseType.MULTIPLE_CHOICE
                ExerciseQuestion(
                    topicCode = TopicCode.MULTIPLICATION,
                    exerciseType = type,
                    question = "Resuelve $a × $b:",
                    correctAnswer = ans.toString(),
                    options = if (type == ExerciseType.MULTIPLE_CHOICE) buildUniqueIntOptions(ans, rng, min = 120, max = 900) else emptyList(),
                    explanation = "Primero $a × ${b % 10} = $partUnits. Luego $a × ${(b / 10) * 10} = $partTens. Sumamos $partUnits + $partTens = $ans.",
                    hint = "Separa el $b en ${b / 10 * 10} + ${b % 10} y suma ambos productos.",
                    difficulty = 3
                )
            }
        }
    }

    fun generateDivisionQuestion(
        difficulty: Int,
        rng: Random = Random(System.currentTimeMillis()),
        forceMultipleChoice: Boolean = false
    ): ExerciseQuestion {
        return when (difficulty) {
            1 -> {
                val divisor = (2..6).random(rng)
                val quotient = (3..9).random(rng)
                val dividend = divisor * quotient
                val useVisual = !forceMultipleChoice && rng.nextBoolean()
                ExerciseQuestion(
                    topicCode = TopicCode.DIVISION,
                    exerciseType = if (useVisual) ExerciseType.VISUAL_SHARING else ExerciseType.MULTIPLE_CHOICE,
                    question = if (useVisual) {
                        "Reparte $dividend estrellitas en $divisor grupos iguales. ¿Cuántas hay en cada grupo?"
                    } else {
                        "¿Cuánto es $dividend ÷ $divisor?"
                    },
                    correctAnswer = quotient.toString(),
                    options = buildUniqueIntOptions(quotient, rng, min = 2, max = 15),
                    explanation = "$dividend ÷ $divisor = $quotient. Comprobamos multiplicando: $quotient × $divisor = $dividend.",
                    hint = "Busca en la tabla del $divisor qué número da $dividend.",
                    difficulty = 1,
                    visualGroups = if (useVisual) divisor else null,
                    visualTotalItems = if (useVisual) dividend else null
                )
            }
            2 -> {
                val divisor = (3..8).random(rng)
                val quotient = (12..34).random(rng)
                val dividend = divisor * quotient
                val type = if (!forceMultipleChoice && rng.nextBoolean()) ExerciseType.NUMERIC_INPUT else ExerciseType.MULTIPLE_CHOICE
                ExerciseQuestion(
                    topicCode = TopicCode.DIVISION,
                    exerciseType = type,
                    question = "Calcula la división exacta: $dividend ÷ $divisor",
                    correctAnswer = quotient.toString(),
                    options = if (type == ExerciseType.MULTIPLE_CHOICE) buildUniqueIntOptions(quotient, rng, min = 8, max = 60) else emptyList(),
                    explanation = "$dividend ÷ $divisor = $quotient porque $quotient × $divisor = $dividend.",
                    hint = "Divide de izquierda a derecha o busca un múltiplo cercano de $divisor.",
                    difficulty = 2
                )
            }
            else -> {
                val divisor = (4..9).random(rng)
                val quotient = (4..12).random(rng)
                val remainder = (1 until divisor).random(rng)
                val dividend = divisor * quotient + remainder
                val correctLabel = "$quotient, residuo $remainder"
                val distractors = listOf(
                    "${quotient - 1}, residuo ${remainder + divisor}",
                    "$quotient, residuo ${(remainder % (divisor - 1)) + if (remainder == 1) 1 else 0}".let {
                        if (it == correctLabel) "${quotient + 1}, residuo 0" else it
                    },
                    "${quotient + 1}, residuo $remainder",
                    "${(quotient - 1).coerceAtLeast(1)}, residuo $remainder"
                ).distinct().filter { it != correctLabel }.take(3)
                val options = (distractors + correctLabel).shuffled(rng)

                ExerciseQuestion(
                    topicCode = TopicCode.DIVISION,
                    exerciseType = ExerciseType.MULTIPLE_CHOICE,
                    question = "Al dividir $dividend ÷ $divisor, ¿cuál es el cociente y el residuo?",
                    correctAnswer = correctLabel,
                    options = options,
                    explanation = "$divisor × $quotient = ${divisor * quotient}. Como teníamos $dividend, sobra $remainder. Comprobación: ($divisor × $quotient) + $remainder = $dividend.",
                    hint = "Busca el múltiplo de $divisor más cercano a $dividend sin pasarte.",
                    difficulty = 3
                )
            }
        }
    }

    fun generateMoneyQuestion(
        difficulty: Int,
        rng: Random = Random(System.currentTimeMillis()),
        forceMultipleChoice: Boolean = false
    ): ExerciseQuestion {
        return when (difficulty) {
            1 -> {
                val p1 = listOf(15, 20, 25, 30, 35, 45).random(rng)
                val p2 = listOf(12, 18, 22, 25, 30, 40).random(rng)
                val total = p1 + p2
                val bill = if (total < 50) 50 else 100
                val change = bill - total
                val askChange = rng.nextBoolean()
                if (askChange) {
                    ExerciseQuestion(
                        topicCode = TopicCode.MONEY,
                        exerciseType = ExerciseType.WORD_PROBLEM,
                        question = "Compras un cuaderno de C$$p1 y un marcador de C$$p2. Si pagas con un billete de C$$bill, ¿cuánto vuelto recibes?",
                        correctAnswer = "C$$change",
                        options = buildUniqueCordobaOptions(change, rng),
                        explanation = "Primero sumamos la compra: $p1 + $p2 = C$$total. Luego restamos del billete: $bill - $total = C$$change.",
                        hint = "Suma los dos precios y luego réstalos de C$$bill.",
                        difficulty = 1
                    )
                } else {
                    ExerciseQuestion(
                        topicCode = TopicCode.MONEY,
                        exerciseType = ExerciseType.WORD_PROBLEM,
                        question = "En la pulpería compras una fruta de C$$p1 y un fresco de C$$p2. ¿Cuánto pagas en total?",
                        correctAnswer = "C$$total",
                        options = buildUniqueCordobaOptions(total, rng),
                        explanation = "Sumamos ambos precios: $p1 + $p2 = C$$total.",
                        hint = "Suma los córdobas de ambos productos.",
                        difficulty = 1
                    )
                }
            }
            2 -> {
                val qty = (3..7).random(rng)
                val price = listOf(15, 20, 25, 30, 35, 40, 45).random(rng)
                val total = qty * price
                val paid = ((total / 50) + 1) * 50
                val change = paid - total
                if (rng.nextBoolean()) {
                    ExerciseQuestion(
                        topicCode = TopicCode.MONEY,
                        exerciseType = ExerciseType.WORD_PROBLEM,
                        question = "Compras $qty libretas que cuestan C$$price cada una. Si pagas con C$$paid, ¿cuánto es tu vuelto?",
                        correctAnswer = "C$$change",
                        options = buildUniqueCordobaOptions(change, rng),
                        explanation = "Total: $qty × $price = C$$total. Vuelto: $paid - $total = C$$change.",
                        hint = "Primero multiplica $qty × $price, y luego resta ese total de C$$paid.",
                        difficulty = 2
                    )
                } else {
                    val friends = listOf(2, 3, 4, 5).random(rng)
                    val each = listOf(25, 30, 40, 45, 60, 75).random(rng)
                    val giftCost = friends * each
                    val type = if (!forceMultipleChoice && rng.nextInt(3) == 0) ExerciseType.NUMERIC_INPUT else ExerciseType.WORD_PROBLEM
                    ExerciseQuestion(
                        topicCode = TopicCode.MONEY,
                        exerciseType = type,
                        question = "$friends amigos juntan dinero en partes iguales para un regalo de C$$giftCost. ¿Cuántos córdobas aporta cada uno?",
                        correctAnswer = if (type == ExerciseType.NUMERIC_INPUT) each.toString() else "C$$each",
                        options = if (type == ExerciseType.NUMERIC_INPUT) emptyList() else buildUniqueCordobaOptions(each, rng),
                        explanation = "Repartimos el costo en partes iguales: $giftCost ÷ $friends = C$$each cada amigo.",
                        hint = "Divide C$$giftCost entre $friends.",
                        difficulty = 2
                    )
                }
            }
            else -> {
                val qtyA = (3..6).random(rng)
                val priceA = listOf(25, 30, 35, 40).random(rng)
                val extra = listOf(45, 60, 75, 80).random(rng)
                val total = qtyA * priceA + extra
                val paid = 500
                val change = paid - total
                ExerciseQuestion(
                    topicCode = TopicCode.MONEY,
                    exerciseType = ExerciseType.WORD_PROBLEM,
                    question = "Compras $qtyA jugos de C$$priceA cada uno y un almuerzo de C$$extra. Si pagas con un billete de C$$paid, ¿cuánto vuelto te dan?",
                    correctAnswer = "C$$change",
                    options = buildUniqueCordobaOptions(change, rng),
                    explanation = "Jugos: $qtyA × $priceA = C$${qtyA * priceA}. Total con almuerzo: ${qtyA * priceA} + $extra = C$$total. Vuelto: $paid - $total = C$$change.",
                    hint = "Multiplica $qtyA × $priceA, suma $extra y resta el resultado de 500.",
                    difficulty = 3
                )
            }
        }
    }

    fun generateMeasuresQuestion(
        difficulty: Int,
        rng: Random = Random(System.currentTimeMillis()),
        forceMultipleChoice: Boolean = false
    ): ExerciseQuestion {
        return when (difficulty) {
            1 -> {
                when (rng.nextInt(3)) {
                    0 -> {
                        val meters = (2..9).random(rng)
                        val cm = meters * 100
                        ExerciseQuestion(
                            topicCode = TopicCode.MEASURES,
                            exerciseType = ExerciseType.MULTIPLE_CHOICE,
                            question = "¿Cuántos centímetros (cm) hay en $meters metros?",
                            correctAnswer = "$cm cm",
                            options = listOf("${meters * 10} cm", "$cm cm", "${meters * 1000} cm", "${meters + 100} cm").distinct().shuffled(rng),
                            explanation = "1 metro tiene 100 cm. Así que $meters × 100 = $cm cm.",
                            hint = "Recuerda: cada metro equivale a 100 centímetros.",
                            difficulty = 1
                        )
                    }
                    1 -> {
                        val kg = (2..7).random(rng)
                        val grams = kg * 1000
                        ExerciseQuestion(
                            topicCode = TopicCode.MEASURES,
                            exerciseType = ExerciseType.MULTIPLE_CHOICE,
                            question = "Una bolsa de frijoles pesa $kg kilogramos (kg). ¿Cuántos gramos (g) pesa?",
                            correctAnswer = "$grams g",
                            options = listOf("${kg * 100} g", "${kg * 10} g", "$grams g", "${kg + 1000} g").distinct().shuffled(rng),
                            explanation = "1 kilogramo equivale a 1000 gramos. $kg × 1000 = $grams g.",
                            hint = "Multiplica los kilogramos por 1000.",
                            difficulty = 1
                        )
                    }
                    else -> {
                        val liters = (2..6).random(rng)
                        val ml = liters * 1000
                        ExerciseQuestion(
                            topicCode = TopicCode.MEASURES,
                            exerciseType = ExerciseType.MULTIPLE_CHOICE,
                            question = "Un recipiente contiene $liters litros (L) de agua. ¿Cuántos mililitros (mL) son?",
                            correctAnswer = "$ml mL",
                            options = listOf("${liters * 100} mL", "$ml mL", "${liters * 10} mL", "${liters * 500} mL").distinct().shuffled(rng),
                            explanation = "1 litro equivale a 1000 mililitros. $liters × 1000 = $ml mL.",
                            hint = "Cada litro tiene 1000 mililitros.",
                            difficulty = 1
                        )
                    }
                }
            }
            2 -> {
                if (rng.nextBoolean()) {
                    val parts = listOf(3, 4, 5, 6).random(rng)
                    val eachCm = listOf(30, 40, 50, 60, 75).random(rng)
                    val totalCm = parts * eachCm
                    val type = if (!forceMultipleChoice && rng.nextInt(3) == 0) ExerciseType.NUMERIC_INPUT else ExerciseType.WORD_PROBLEM
                    ExerciseQuestion(
                        topicCode = TopicCode.MEASURES,
                        exerciseType = type,
                        question = "Una cinta mide $totalCm centímetros y se corta en $parts partes iguales. ¿Cuántos centímetros mide cada parte?",
                        correctAnswer = if (type == ExerciseType.NUMERIC_INPUT) eachCm.toString() else "$eachCm cm",
                        options = if (type == ExerciseType.NUMERIC_INPUT) emptyList() else buildUniqueIntOptions(eachCm, rng, min = 15, max = 120).map { "$it cm" },
                        explanation = "Dividimos el largo total entre las partes: $totalCm ÷ $parts = $eachCm cm.",
                        hint = "Divide $totalCm entre $parts.",
                        difficulty = 2
                    )
                } else {
                    val km = (2..8).random(rng)
                    val meters = km * 1000
                    ExerciseQuestion(
                        topicCode = TopicCode.MEASURES,
                        exerciseType = ExerciseType.WORD_PROBLEM,
                        question = "Daniela caminó $km kilómetros (km) hasta el parque. ¿Cuántos metros caminó en total?",
                        correctAnswer = "$meters m",
                        options = listOf("${km * 100} m", "$meters m", "${km * 10} m", "${km + 1000} m").distinct().shuffled(rng),
                        explanation = "1 kilómetro equivale a 1000 metros. $km × 1000 = $meters metros.",
                        hint = "Multiplica los kilómetros por 1000.",
                        difficulty = 2
                    )
                }
            }
            else -> {
                val totalMl = listOf(1000, 1500, 2000, 3000).random(rng)
                val cupMl = listOf(200, 250, 500).random(rng)
                val cups = totalMl / cupMl
                ExerciseQuestion(
                    topicCode = TopicCode.MEASURES,
                    exerciseType = ExerciseType.WORD_PROBLEM,
                    question = "Tenemos ${totalMl / 1000.0} litros ($totalMl mL) de limonada para servir en vasos de $cupMl mL. ¿Cuántos vasos completos llenamos?",
                    correctAnswer = cups.toString(),
                    options = buildUniqueIntOptions(cups, rng, min = 2, max = 20),
                    explanation = "Dividimos $totalMl mL ÷ $cupMl mL = $cups vasos completos.",
                    hint = "¿Cuántas veces cabe $cupMl en $totalMl?",
                    difficulty = 3
                )
            }
        }
    }

    private fun buildUniqueIntOptions(
        correct: Int,
        rng: Random,
        min: Int,
        max: Int
    ): List<String> {
        val set = linkedSetOf(correct)
        val offsets = listOf(-10, -4, -3, -2, -1, 1, 2, 3, 4, 8, 10, 12)
        var guard = 0
        while (set.size < 4 && guard < 40) {
            guard++
            val candidate = (correct + offsets.random(rng)).coerceIn(min, max.coerceAtLeast(correct + 15))
            set.add(candidate)
        }
        var fallback = (correct + 1).coerceAtLeast(1)
        while (set.size < 4) {
            set.add(fallback++)
        }
        return set.map { it.toString() }.shuffled(rng)
    }

    private fun buildUniqueCordobaOptions(correct: Int, rng: Random): List<String> {
        return buildUniqueIntOptions(correct, rng, min = 5, max = correct + 120).map { "C$$it" }
    }

    fun ExerciseEntity.toDomain(): ExerciseQuestion {
        return ExerciseQuestion(
            id = id,
            lessonId = lessonId,
            topicCode = TopicCode.fromCode(topicCode),
            exerciseType = ExerciseType.fromName(exerciseType),
            question = question,
            correctAnswer = correctAnswer,
            options = SeedData.jsonToOptions(optionsJson),
            explanation = explanation,
            hint = hint,
            difficulty = difficulty
        )
    }
}
