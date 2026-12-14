
package com.apresentaai.app

import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.RectF
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import com.apresentaai.app.ui.theme.ApresentaAiTheme
import java.io.OutputStream
import kotlinx.coroutines.delay

data class Slide(
    val title: String,
    val body: String
)

enum class AppScreen {
    HOME, CONFIG, CONTENT, STYLE, ORGANIZE, EDIT, EXPORT
}


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ApresentaAiTheme {
                var showSplash by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    delay(2000)
                    showSplash = false
                }

                if (showSplash) {
                    SplashScreen()
                } else {
                    ApresentaAiApp()
                }
            }
        }
    }
}

@Composable
fun ApresentaAiApp() {
    var screen by remember { mutableStateOf(AppScreen.HOME) }
    var purpose by remember { mutableStateOf("Informar") }
    var audience by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("10 minutos") }
    var content by remember { mutableStateOf("") }
    var style by remember { mutableStateOf("Moderno") }
    var density by remember { mutableStateOf("Equilibrado") }
    var composition by remember { mutableStateOf("Minimalista e elegante") }
    var colorPalette by remember {
        mutableStateOf("Roxo elegante")
    }
    var slides by remember { mutableStateOf(listOf<Slide>()) }
    var message by remember { mutableStateOf("") }

    val context = LocalContext.current

    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()

            if (!spoken.isNullOrBlank()) {
                content = (content + " " + spoken).trim()
            }
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            try {
                exportPresentationPdf(
                    context.contentResolver.openOutputStream(uri),
                    slides,
                    composition,
                    colorPalette
                )
                message = "PDF exportado com sucesso!"
            } catch (e: Exception) {
                message = "Não foi possível gerar o PDF: ${e.message}"
            }
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF7045B5),
            secondary = Color(0xFF9B7BD0),
            background = Color(0xFFFAF9FC),
            surface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Color(0xFFFAF9FC)
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 22.dp, vertical = 18.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (screen != AppScreen.HOME) {
                    TextButton(onClick = {
                        screen = when (screen) {
                            AppScreen.CONFIG -> AppScreen.HOME
                            AppScreen.CONTENT -> AppScreen.CONFIG
                            AppScreen.STYLE -> AppScreen.CONTENT
                            AppScreen.ORGANIZE -> AppScreen.STYLE
                            AppScreen.EDIT -> AppScreen.ORGANIZE
                            AppScreen.EXPORT -> AppScreen.EDIT
                            else -> AppScreen.HOME
                        }
                    }) {
                        Text("← Voltar")
                    }
                }

                Text(
                    "Apresenta Aí",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF7045B5)
                )

                Spacer(Modifier.height(18.dp))

                when (screen) {
                    AppScreen.HOME -> {
                        Spacer(Modifier.height(65.dp))
                        Text(
                            "Suas ideias merecem uma boa apresentação.",
                            fontSize = 29.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            "Crie apresentações de forma simples, organizada e sem complicação.",
                            fontSize = 17.sp,
                            color = Color.DarkGray
                        )
                        Spacer(Modifier.height(35.dp))
                        Button(
                            onClick = { screen = AppScreen.CONFIG },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Criar apresentação")
                        }
                    }

                    AppScreen.CONFIG -> {
                        Text(
                            "1. Vamos planejar sua apresentação",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(16.dp))

                        Text("Qual é o objetivo?")
                        ChoiceButtons(
                            listOf("Informar", "Ensinar", "Convencer", "Apresentar um projeto"),
                            purpose
                        ) { purpose = it }

                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = topic,
                            onValueChange = { topic = it },
                            label = { Text("Qual é o tema?") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = audience,
                            onValueChange = { audience = it },
                            label = { Text("Quem será o público?") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("Quanto tempo você terá para apresentar?")
                        ChoiceButtons(
                            listOf("5 minutos", "10 minutos", "15 minutos", "20 minutos", "30 minutos"),
                            duration
                        ) { duration = it }

                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = { screen = AppScreen.CONTENT },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Continuar")
                        }
                    }

                    AppScreen.CONTENT -> {
                        Text(
                            "2. Conte suas ideias",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Você pode digitar, colar um texto ou falar.")
                        Spacer(Modifier.height(14.dp))

                        OutlinedTextField(
                            value = content,
                            onValueChange = { content = it },
                            label = { Text("Digite ou cole seu conteúdo") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            minLines = 8
                        )

                        Button(
                            onClick = {
                                try {
                                    val intent = Intent(
                                        RecognizerIntent.ACTION_RECOGNIZE_SPEECH
                                    ).apply {
                                        putExtra(
                                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                        )
                                        putExtra(
                                            RecognizerIntent.EXTRA_LANGUAGE,
                                            "pt-BR"
                                        )
                                        putExtra(
                                            RecognizerIntent.EXTRA_PROMPT,
                                            "Fale suas ideias"
                                        )
                                    }
                                    voiceLauncher.launch(intent)
                                } catch (e: Exception) {
                                    message = "Reconhecimento de voz indisponível neste aparelho."
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("🎤 Falar minhas ideias")
                        }

                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { screen = AppScreen.STYLE },
                            enabled = content.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Continuar")
                        }
                    }

                    AppScreen.STYLE -> {
                        Text(
                            "3. Escolha o estilo",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Qual identidade combina com sua apresentação?")
                        Spacer(Modifier.height(18.dp))

                        ChoiceButtons(
                            listOf(
                                "Acadêmico",
                                "Empresarial",
                                "Moderno",
                                "Minimalista",
                                "Criativo"
                            ),
                            style
                        ) { style = it }

                        Spacer(Modifier.height(22.dp))
                        Text("Qual densidade de conteúdo prefere?")
                        ChoiceButtons(
                            listOf(
                                "Visual e conciso",
                                "Equilibrado",
                                "Explicativo"
                            ),
                            density
                        ) { density = it }

                        Spacer(Modifier.height(22.dp))
                        Text(
                            "Como você quer a composição dos slides?",
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))

                        ChoiceButtons(
                            listOf(
                                "Minimalista e elegante",
                                "Visual e colorida"
                            ),
                            composition
                        ) { composition = it }
                        Text(
                            "Escolha a paleta de cores",
                            fontWeight = FontWeight.SemiBold
                        )

                        ColorChoiceButtons(
                            options = listOf(
                                "Roxo elegante",
                                "Azul profissional",
                                "Verde natural",
                                "Rosa sofisticado",
                                "Terracota",
                                "Neutro moderno"
                            ),
                            selected = colorPalette,
                            swatchColors = listOf(
                                Color(0xFF7045B5),
                                Color(0xFF245A91),
                                Color(0xFF347653),
                                Color(0xFFB95770),
                                Color(0xFFA65E3F),
                                Color(0xFF414141)
                            )
                        ) { colorPalette = it }
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = { screen = AppScreen.ORGANIZE },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Organizar apresentação")
                        }
                    }

                    AppScreen.ORGANIZE -> {
                        Text(
                            "4. Estrutura sugerida",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(10.dp))

                        Text("Tema: $topic")
                        Text("Objetivo: $purpose")
                        Text("Público: $audience")
                        Text("Duração: $duration")
                        Text("Estilo: $style")
                        Text("Conteúdo: $density")
                        Text("Composição: $composition")

                        Spacer(Modifier.height(15.dp))
                        Text(
                            "Vamos dividir seu conteúdo em slides para facilitar a apresentação.",
                            color = Color.DarkGray
                        )
                        Spacer(Modifier.weight(1f))

                        Button(
                            onClick = {
                                val parts = content
                                    .split(Regex("(?<=[.!?])\\s+|\\n+"))
                                    .map { it.trim() }
                                    .filter { it.isNotBlank() }

                                val chunks = if (parts.isEmpty()) {
                                    listOf(content.trim())
                                } else {
                                    parts.chunked(
                                        when (density) {
                                            "Visual e conciso" -> 4
                                            "Explicativo" -> 2
                                            else -> 3
                                        }
                                    ).map { it.joinToString(" ") }
                                }

                                slides = chunks.mapIndexed { index, text ->
                                    Slide(
                                        title = if (index == 0 && topic.isNotBlank()) {
                                            topic
                                        } else {
                                            "Parte ${index + 1}"
                                        },
                                        body = text
                                    )
                                }

                                if (slides.isEmpty()) {
                                    message = "Não foi possível criar os slides."
                                } else {
                                    screen = AppScreen.EDIT
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Gerar slides")
                        }
                    }

                    AppScreen.EDIT -> {
                        Text(
                            "5. Revise e edite seus slides",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("${slides.size} slides criados")
                        Spacer(Modifier.height(10.dp))

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            itemsIndexed(slides) { index, slide ->
                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.padding(14.dp)) {
                                        Text(
                                            "Slide ${index + 1}",
                                            color = Color(0xFF7045B5),
                                            fontWeight = FontWeight.Bold
                                        )
                                        OutlinedTextField(
                                            value = slide.title,
                                            onValueChange = { newValue ->
                                                slides = slides.toMutableList().also {
                                                    it[index] = slide.copy(title = newValue)
                                                }
                                            },
                                            label = { Text("Título") },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        OutlinedTextField(
                                            value = slide.body,
                                            onValueChange = { newValue ->
                                                slides = slides.toMutableList().also {
                                                    it[index] = slide.copy(body = newValue)
                                                }
                                            },
                                            label = { Text("Conteúdo") },
                                            modifier = Modifier.fillMaxWidth(),
                                            minLines = 3
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { screen = AppScreen.EXPORT },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Continuar para exportação")
                        }
                    }

                    AppScreen.EXPORT -> {
                        Text(
                            "6. Sua apresentação está pronta!",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("Tema: $topic")
                        Text("Estilo: $style")
                        Text("Composição: $composition")
                        Text("Quantidade de slides: ${slides.size}")
                        Spacer(Modifier.height(20.dp))
                        Text("Seu PDF será gerado em formato horizontal 16:9.")
                        Spacer(Modifier.height(20.dp))

                        Button(
                            onClick = {
                                pdfLauncher.launch("ApresentaAi.pdf")
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Exportar apresentação em PDF")
                        }

                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                screen = AppScreen.HOME
                                message = ""
                                content = ""
                                slides = emptyList()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Criar outra apresentação")
                        }

                        Spacer(Modifier.height(12.dp))
                        Text(
                            "A apresentação contém ${slides.size} slides.",
                            color = Color.Gray
                        )
                    }
                }

                if (message.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(message, color = Color(0xFF7045B5))
                }
            }
        }
    }
}

@Composable
fun ChoiceButtons(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEach { option ->
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selected == option,
                    onClick = { onSelect(option) }
                )
                TextButton(onClick = { onSelect(option) }) {
                    Text(option)
                }
            }
        }
    }
}
@Composable
fun ColorChoiceButtons(
    options: List<String>,
    selected: String,
    swatchColors: List<Color>,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEachIndexed { index, option ->
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selected == option,
                    onClick = { onSelect(option) }
                )

                Text(
                    "●",
                    color = swatchColors[index],
                    fontSize = 23.sp
                )

                TextButton(onClick = { onSelect(option) }) {
                    Text(
                        option,
                        fontWeight = if (selected == option) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        }
                    )
                }
            }
        }
    }
}
fun exportPresentationPdf(
    output: OutputStream?,
    slides: List<Slide>,
    composition: String,
    colorPalette: String
) {


    if (output == null) {
        throw IllegalStateException("Arquivo não disponível")
    }

    val document = PdfDocument()

    try {
        slides.forEachIndexed { index, slide ->
            // Formato horizontal 16:9
            val pageInfo = PdfDocument.PageInfo.Builder(
                960,
                540,
                index + 1
            ).create()

            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val minimalist = composition == "Minimalista e elegante"

            val palette = when (colorPalette) {
                "Azul profissional" -> Triple(
                    android.graphics.Color.rgb(248, 251, 255),
                    android.graphics.Color.rgb(36, 90, 145),
                    android.graphics.Color.rgb(141, 184, 221)
                )

                "Verde natural" -> Triple(
                    android.graphics.Color.rgb(248, 252, 248),
                    android.graphics.Color.rgb(52, 118, 83),
                    android.graphics.Color.rgb(167, 205, 177)
                )

                "Rosa sofisticado" -> Triple(
                    android.graphics.Color.rgb(255, 249, 250),
                    android.graphics.Color.rgb(185, 87, 112),
                    android.graphics.Color.rgb(231, 170, 184)
                )

                "Terracota" -> Triple(
                    android.graphics.Color.rgb(255, 250, 245),
                    android.graphics.Color.rgb(166, 94, 63),
                    android.graphics.Color.rgb(217, 168, 137)
                )

                "Neutro moderno" -> Triple(
                    android.graphics.Color.rgb(250, 250, 248),
                    android.graphics.Color.rgb(65, 65, 65),
                    android.graphics.Color.rgb(167, 167, 162)
                )

                else -> Triple(
                    android.graphics.Color.rgb(250, 249, 252),
                    android.graphics.Color.rgb(112, 69, 181),
                    android.graphics.Color.rgb(199, 178, 232)
                )
            }

            val backgroundColor = palette.first
            val accentColor = palette.second
            val secondaryColor = palette.third

            val textColor = android.graphics.Color.rgb(42, 38, 52)

            canvas.drawColor(backgroundColor)

            val shapePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColor
                style = Paint.Style.FILL
            }

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 43f
                typeface = Typeface.create(
                    "sans-serif",
                    Typeface.BOLD
                )
                color = textColor
            }

            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 25f
                typeface = Typeface.create(
                    "sans-serif",
                    Typeface.NORMAL
                )
                color = textColor
            }

            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 16f
                color = android.graphics.Color.DKGRAY
            }

            if (minimalist) {
                // Faixa lateral discreta
                canvas.drawRect(
                    0f, 0f, 18f, 540f,
                    shapePaint
                )

                canvas.drawRect(
                    70f, 75f, 145f, 82f,
                    shapePaint
                )
            } else {
                // Composição colorida com blocos decorativos
                canvas.drawRoundRect(
                    RectF(730f, -100f, 1050f, 210f),
                    80f, 80f, shapePaint
                )

                val secondShape = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = secondaryColor
                    style = Paint.Style.FILL
                }

                canvas.drawRoundRect(
                    RectF(-100f, 400f, 280f, 610f),
                    75f, 75f, secondShape
                )

                val panelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.WHITE
                    alpha = 235
                    style = Paint.Style.FILL
                }

                canvas.drawRoundRect(
                    RectF(65f, 55f, 895f, 465f),
                    30f, 30f, panelPaint
                )

                val accentBar = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColor
                    style = Paint.Style.FILL
                }

                canvas.drawRoundRect(
                    RectF(95f, 95f, 108f, 410f),
                    8f, 8f, accentBar
                )
            }

            val titleX = if (minimalist) 75f else 135f
            val titleY = 165f

            drawWrappedText(
                canvas = canvas,
                text = slide.title,
                paint = titlePaint,
                x = titleX,
                startY = titleY,
                maxWidth = 750f,
                lineHeight = 54f,
                maxLines = 2
            )

            val bulletPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColor
                style = Paint.Style.FILL
            }

            val bulletItems = slide.body
                .split(Regex("(?<=[.!?])\\s+|\\n+"))
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .take(5)

            var currentY = 245f

            bulletItems.forEach { item ->
                canvas.drawCircle(
                    titleX + 7f,
                    currentY - 8f,
                    6f,
                    bulletPaint
                )

                val nextY = drawWrappedText(
                    canvas = canvas,
                    text = item,
                    paint = bodyPaint,
                    x = titleX + 25f,
                    startY = currentY,
                    maxWidth = 690f,
                    lineHeight = 32f,
                    maxLines = 2
                )

                currentY = nextY + 22f
            }

            // Rodapé e numeração


            val pageNumber = "${index + 1} / ${slides.size}"
            val numberWidth = footerPaint.measureText(pageNumber)

            canvas.drawText(
                pageNumber,
                885f - numberWidth,
                505f,
                footerPaint
            )

            document.finishPage(page)
        }

        document.writeTo(output)
    } finally {
        document.close()
        output.close()
    }
}

fun drawWrappedText(
    canvas: android.graphics.Canvas,
    text: String,
    paint: Paint,
    x: Float,
    startY: Float,
    maxWidth: Float,
    lineHeight: Float,
    maxLines: Int
): Float {
    val words = text.split(Regex("\\s+"))
        .filter { it.isNotBlank() }

    var line = ""
    var y = startY

    for (word in words) {
        val test = if (line.isEmpty()) {
            word
        } else {
            "$line $word"
        }

        if (paint.measureText(test) > maxWidth && line.isNotEmpty()) {
            canvas.drawText(line, x, y, paint)
            y += lineHeight
            line = word
        } else {
            line = test
        }
    }

    if (line.isNotEmpty()) {
        canvas.drawText(line, x, y, paint)
        y += lineHeight
    }

    return y
}


@Composable
fun SplashScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFFAF9FC)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Apresenta Aí",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF7045B5)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Suas ideias, apresentações incríveis.",
                fontSize = 16.sp,
                color = Color(0xFF7045B5)
            )
        }
    }
}