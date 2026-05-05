package com.example.quiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class Question(
    val text: String,
    val options: List<String>,
    val correctAnswer: String
)

data class QuizUiState(
    val questions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val selectedOption: String = "",
    val hasAnswered: Boolean = false,
    val isAnswerCorrect: Boolean = false,
    val isGameOver: Boolean = false
) {
    val currentQuestion: Question?
        get() = questions.getOrNull(currentQuestionIndex)

    val totalQuestions: Int
        get() = questions.size

    val progress: Float
        get() = if (questions.isEmpty()) 0f else (currentQuestionIndex + 1).toFloat() / questions.size
}

class QuizViewModel : ViewModel() {

    private val questionBank = listOf(
        Question("¿Lenguaje oficial de Android?", listOf("Java", "Kotlin", "Swift", "Dart"), "Kotlin"),
        Question("¿Qué conserva estado?", listOf("Activity", "Fragment", "ViewModel", "Intent"), "ViewModel"),
        Question("¿Paradigma de Compose?", listOf("Imperativo", "Declarativo", "Procedural", "Estructurado"), "Declarativo"),
        Question("¿Arquitectura recomendada?", listOf("MVC", "Singleton", "MVVM", "Adapter"), "MVVM"),
        Question("¿Función para StateFlow?", listOf("remember", "collectAsState()", "launch", "mutableStateOf"), "collectAsState()")
    )

    private val _uiState = MutableStateFlow(QuizUiState(questions = questionBank))
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    fun selectOption(option: String) {
        if (!_uiState.value.hasAnswered) {
            _uiState.update { it.copy(selectedOption = option) }
        }
    }

    fun checkAnswer() {
        val state = _uiState.value
        val correct = state.currentQuestion?.correctAnswer == state.selectedOption

        _uiState.update {
            it.copy(
                hasAnswered = true,
                isAnswerCorrect = correct,
                score = if (correct) it.score + 1 else it.score
            )
        }
    }

    fun goToNextQuestion() {
        val state = _uiState.value
        val next = state.currentQuestionIndex + 1

        if (next >= state.totalQuestions) {
            _uiState.update { it.copy(isGameOver = true) }
        } else {
            _uiState.update {
                it.copy(
                    currentQuestionIndex = next,
                    selectedOption = "",
                    hasAnswered = false,
                    isAnswerCorrect = false
                )
            }
        }
    }

    fun restartGame() {
        _uiState.value = QuizUiState(questions = questionBank)
    }
}

@Composable
fun QuizScreen(viewModel: QuizViewModel = viewModel()) {

    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Text("📱 Quiz Android", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(progress = { uiState.progress })

        Text("Pregunta ${uiState.currentQuestionIndex + 1} de ${uiState.totalQuestions}")

        Spacer(modifier = Modifier.height(16.dp))

        uiState.currentQuestion?.let { question ->

            Text(question.text)

            Spacer(modifier = Modifier.height(16.dp))

            question.options.forEach { option ->

                val isSelected = uiState.selectedOption == option
                val isCorrect = option == question.correctAnswer

                val color = when {
                    uiState.hasAnswered && isCorrect -> Color(0xFF4CAF50)
                    uiState.hasAnswered && isSelected && !isCorrect -> Color(0xFFF44336)
                    isSelected -> Color(0xFFBBDEFB)
                    else -> Color.LightGray.copy(alpha = 0.3f)
                }

                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                        .background(color, RoundedCornerShape(8.dp))
                ) {
                    TextButton(
                        onClick = { viewModel.selectOption(option) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(option)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.checkAnswer() },
            enabled = uiState.selectedOption.isNotEmpty() && !uiState.hasAnswered
        ) {
            Text("Validar respuesta")
        }

        if (uiState.hasAnswered) {
            Text(if (uiState.isAnswerCorrect) "✅ Correcto" else "❌ Incorrecto")

            Button(onClick = { viewModel.goToNextQuestion() }) {
                Text("Siguiente")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Puntaje: ${uiState.score}")
    }

    if (uiState.isGameOver) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {
                Button(onClick = { viewModel.restartGame() }) {
                    Text("Reiniciar")
                }
            },
            title = { Text("Resultado final") },
            text = { Text("Puntaje: ${uiState.score}") }
        )
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                QuizScreen()
            }
        }
    }
}