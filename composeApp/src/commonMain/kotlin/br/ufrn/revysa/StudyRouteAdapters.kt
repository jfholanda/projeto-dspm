package br.ufrn.revysa

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import br.ufrn.revysa.presentation.AuthViewModel
import br.ufrn.revysa.presentation.StudyViewModel
import br.ufrn.revysa.presentation.collectAsPlatformState
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun ReviewRoute() {
    val viewModel = koinViewModel<StudyViewModel>()
    val state by viewModel.state.collectAsPlatformState()
    val review by viewModel.reviewSession.collectAsPlatformState()
    StudyStateContent(state, viewModel::retry) { _ ->
        val card = review.cards.getOrNull(review.index)
        val materialTitle = viewModel.material(card?.materialId.orEmpty())?.title.orEmpty()
        ReviewScreen(
            ReviewUiState(card, materialTitle, review.index, review.cards.size, review.revealed),
            onReveal = viewModel::revealReviewAnswer,
            onRate = viewModel::rateCurrentReview,
            onRestart = viewModel::restartReview,
        )
    }
}

@Composable
internal fun QuizRoute(id: String) {
    val viewModel = koinViewModel<StudyViewModel>()
    val state by viewModel.state.collectAsPlatformState()
    val quiz by viewModel.quizSession.collectAsPlatformState()
    StudyStateContent(state, viewModel::retry) {
        val material = viewModel.material(id)
        QuizScreen(
            QuizUiState(material, quiz.selectedAnswer, quiz.submitted, quiz.isCorrect),
            onSelect = viewModel::onQuizAnswerSelected,
            onSubmit = { viewModel.submitQuizSession(id) },
            onRetry = viewModel::resetQuizSession,
        )
    }
}

@Composable
internal fun ProgressRoute(navigate: (Any) -> Unit) {
    val viewModel = koinViewModel<StudyViewModel>()
    val state by viewModel.state.collectAsPlatformState()
    StudyStateContent(state, viewModel::retry) { snapshot ->
        val materials = viewModel.materials().filter { it.id in snapshot.savedMaterialIds }
        ProgressScreen(
            ProgressUiState(
                snapshot.readChapters.size,
                snapshot.reviewed,
                snapshot.cards.size,
                snapshot.quizResults.count { it.value },
                snapshot.quizResults.size,
                materialItems(snapshot, materials, viewModel),
            ),
            onMaterial = { navigate(Material(it)) },
        )
    }
}

@Composable
internal fun AuthRoute(
    register: Boolean,
    navigate: (Any) -> Unit,
) {
    val viewModel = koinViewModel<AuthViewModel>()
    val form by viewModel.state.collectAsPlatformState()
    LaunchedEffect(register) { viewModel.setMode(register) }
    AuthScreen(
        AuthUiState(form.register, form.name, form.email, form.password, if (form.attempted) form.errors else AuthErrors(null, null, null)),
        onName = viewModel::onNameChanged,
        onEmail = viewModel::onEmailChanged,
        onPassword = viewModel::onPasswordChanged,
        onSubmit = {
            if (viewModel.submitDemo()) navigate(Home)
        },
        onSwitch = {
            viewModel.setMode(!form.register)
            navigate(if (register) Login else Register)
        },
    )
}
