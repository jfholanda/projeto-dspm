package br.ufrn.revysa

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.NavUri
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.navOptions
import androidx.navigation.toRoute
import androidx.window.core.layout.WindowSizeClass
import br.ufrn.revysa.data.demo.InMemoryStudyRepository
import br.ufrn.revysa.domain.repository.StudyRepository
import br.ufrn.revysa.presentation.PlatformLifecycleProvider
import br.ufrn.revysa.presentation.StudyViewModel
import br.ufrn.revysa.presentation.collectAsPlatformState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.compose.KoinApplication

@Composable
internal fun App(
    deepLink: String? = null,
    deepLinkRequestId: Int = 0,
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo().windowSizeClass,
    studyRepository: StudyRepository? = null,
) {
    val savedSnapshot = rememberSaveable(stateSaver = studySnapshotSaver) { mutableStateOf(StudySnapshot.initial()) }
    val repository =
        remember(studyRepository) {
            studyRepository ?: InMemoryStudyRepository(
                savedSnapshot.value,
                onSnapshotChanged = { snapshot -> savedSnapshot.value = snapshot },
            )
        }
    val dependencyModule = remember(repository) { appModule(repository) }
    KoinApplication(application = { modules(dependencyModule) }) {
        PlatformLifecycleProvider {
            AppContent(deepLink, deepLinkRequestId, windowSizeClass)
        }
    }
}

@Composable
private fun AppContent(
    deepLink: String?,
    deepLinkRequestId: Int,
    windowSizeClass: WindowSizeClass,
) {
    val controller = rememberNavController()
    val navigationScope = rememberCoroutineScope()
    val navigate: (Any) -> Unit = { route ->
        navigationScope.launch(Dispatchers.Main.immediate) { controller.navigate(route) }
    }
    val navigateTab: (Any) -> Unit = { route ->
        navigationScope.launch(Dispatchers.Main.immediate) {
            controller.navigate(route) {
                popUpTo<Home> { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }
    val navigateDeepLink: (String) -> Unit = { uri ->
        navigationScope.launch(Dispatchers.Main.immediate) {
            controller.navigate(NavUri(uri), navOptions { launchSingleTop = true })
        }
    }
    val popBackStack: () -> Unit = {
        navigationScope.launch(Dispatchers.Main.immediate) { controller.popBackStack() }
    }
    val onBack: () -> Unit = {
        navigationScope.launch(Dispatchers.Main.immediate) {
            if (!controller.popBackStack()) controller.navigate(Home)
        }
    }
    var themeName by rememberSaveable { mutableStateOf(ThemeMode.System.name) }
    RevysaTheme(ThemeMode.valueOf(themeName)) {
        AppLayout(controller, windowSizeClass, navigate, navigateTab, onBack) {
            AppGraph(
                controller,
                ThemeMode.valueOf(themeName),
                deepLink,
                deepLinkRequestId,
                navigate,
                navigateDeepLink,
                popBackStack,
            ) { themeName = it.name }
        }
    }
}

@Composable
private fun AppLayout(
    controller: NavHostController,
    windowSizeClass: WindowSizeClass,
    navigate: (Any) -> Unit,
    navigateTab: (Any) -> Unit,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    val entry by controller.currentBackStackEntryAsState()
    val wide = useNavigationRail(windowSizeClass)
    androidx.compose.material3.Surface {
        Scaffold(
            topBar = {
                Row(Modifier.statusBarsPadding()) {
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("back"),
                    ) { Text("Voltar") }
                    TextButton(onClick = { navigate(Home) }) {
                        Text("Revysa", style = MaterialTheme.typography.titleLarge)
                    }
                }
            },
            bottomBar = { if (!wide) AppNavigation(entry?.destination, false, navigateTab) },
        ) { padding ->
            Row(Modifier.padding(padding).imePadding().fillMaxSize()) {
                if (wide) AppNavigation(entry?.destination, true, navigateTab)
                Column(Modifier.weight(1f)) { content() }
            }
        }
    }
}

@Composable
private fun AppNavigation(
    destination: NavDestination?,
    wide: Boolean,
    navigateRoute: (Any) -> Unit,
) {
    val items = listOf(Home, LibraryGraph, Review, Progress, Profile)
    val labels = listOf("Início", "Biblioteca", "Estudar", "Progresso", "Perfil")
    val symbols = listOf("⌂", "▤", "◇", "◷", "○")
    val selected =
        listOf(
            destination?.hasRoute<Home>() == true,
            destination?.hierarchy?.any { it.hasRoute<LibraryGraph>() } == true,
            destination?.hasRoute<Review>() == true,
            destination?.hasRoute<Progress>() == true,
            destination?.hasRoute<Profile>() == true,
        )
    if (wide) {
        NavigationRail(
            Modifier.verticalScroll(rememberScrollState()).testTag("navigation-rail"),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ) {
            items.indices.forEach { index ->
                NavigationRailItem(
                    selected = selected[index],
                    onClick = { navigateRoute(items[index]) },
                    icon = { Text(symbols[index], modifier = Modifier.clearAndSetSemantics { }) },
                    label = { Text(labels[index]) },
                    modifier = Modifier.testTag("nav-$index"),
                )
            }
        }
    } else {
        NavigationBar(Modifier.testTag("navigation-bar"), containerColor = MaterialTheme.colorScheme.surfaceVariant) {
            items.indices.forEach { index ->
                NavigationBarItem(
                    selected = selected[index],
                    onClick = { navigateRoute(items[index]) },
                    icon = { Text(symbols[index], modifier = Modifier.clearAndSetSemantics { }) },
                    label = { Text(labels[index]) },
                    modifier = Modifier.testTag("nav-$index"),
                )
            }
        }
    }
}

@Composable
private fun AppGraph(
    controller: NavHostController,
    theme: ThemeMode,
    deepLink: String?,
    deepLinkRequestId: Int,
    navigate: (Any) -> Unit,
    navigateDeepLink: (String) -> Unit,
    popBackStack: () -> Unit,
    onTheme: (ThemeMode) -> Unit,
) {
    var handledUri by rememberSaveable { mutableStateOf<String?>(null) }
    var handledRequest by rememberSaveable { mutableStateOf(-1) }
    NavHost(controller, startDestination = Home) {
        composable<Home> { HomeRoute(navigate) }
        navigation<LibraryGraph>(startDestination = Library) {
            composable<Library> { LibraryRoute(navigate) }
            composable<Subjects> {
                val viewModel = org.koin.compose.viewmodel.koinViewModel<StudyViewModel>()
                val state by viewModel.state.collectAsPlatformState()
                StudyStateContent(state, viewModel::retry) {
                    SubjectsScreen(viewModel.materials()) { navigate(Material(it)) }
                }
            }
            composable<Material>(deepLinks = listOf(navDeepLink<Material>(basePath = "revysa://material"))) { entry ->
                MaterialRoute(entry.toRoute<Material>().id, navigate)
            }
            composable<Reader> { entry ->
                ReaderRoute(entry.toRoute(), navigate)
            }
            composable<Notes> { entry -> NotesRoute(entry.toRoute()) }
            composable<CreateCard> { entry ->
                CreateCardRoute(entry.toRoute(), popBackStack)
            }
            composable<Quiz> { entry -> QuizRoute(entry.toRoute<Quiz>().id) }
        }
        composable<Review> { ReviewRoute() }
        composable<Progress> { ProgressRoute(navigate) }
        composable<Profile> {
            ProfileScreen(theme, onTheme, onLogin = { navigate(Login) }, onRegister = { navigate(Register) })
        }
        composable<Login> { AuthRoute(false, navigate) }
        composable<Register> { AuthRoute(true, navigate) }
    }
    LaunchedEffect(deepLink, deepLinkRequestId) {
        val alreadyHandled = handledUri == deepLink && handledRequest == deepLinkRequestId
        if (deepLink != null && !alreadyHandled &&
            controller.graph.hasDeepLink(NavUri(deepLink))
        ) {
            handledUri = deepLink
            handledRequest = deepLinkRequestId
            navigateDeepLink(deepLink)
        }
    }
}
