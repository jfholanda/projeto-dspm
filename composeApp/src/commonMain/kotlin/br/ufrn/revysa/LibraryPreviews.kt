package br.ufrn.revysa

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import br.ufrn.revysa.domain.model.HomePrimaryAction
import br.ufrn.revysa.domain.model.StudyHomeSummary
import br.ufrn.revysa.presentation.LibraryMaterialItem
import br.ufrn.revysa.presentation.LibraryScreenState

@Preview(name = "HomePreview", widthDp = 390, heightDp = 740)
@Composable
internal fun HomePreview() {
    PreviewFrame { HomeScreen(HomeUiState(listOf(PreviewFixtures.item), 2, PreviewFixtures.homeSummary), {}, {}, {}, {}, {}, {}) }
}

@Preview(name = "HomeEmptyPreview", widthDp = 390, heightDp = 740)
@Composable
internal fun HomeEmptyPreview() {
    val state = HomeUiState(emptyList(), 0, StudyHomeSummary(0, null, HomePrimaryAction.EXPLORE_CATALOG))
    PreviewFrame { HomeScreen(state, {}, {}, {}, {}, {}, {}) }
}

@Preview(name = "LibraryPreview", widthDp = 390, heightDp = 740)
@Composable
internal fun LibraryPreview() {
    val item = PreviewFixtures.item
    PreviewFrame {
        LibraryScreen(
            LibraryScreenState("", false, listOf(LibraryMaterialItem(item.material, item.progress))),
            {},
            {},
            {},
            {},
        )
    }
}

@Preview(name = "LibraryEmptyPreview", widthDp = 390, heightDp = 740)
@Composable
internal fun LibraryEmptyPreview() {
    PreviewFrame { LibraryScreen(LibraryScreenState("inexistente", false, emptyList()), {}, {}, {}, {}) }
}

@Preview(name = "SubjectsPreview", widthDp = 390, heightDp = 740)
@Composable
internal fun SubjectsPreview() {
    PreviewFrame { SubjectsScreen(listOf(PreviewFixtures.material), {}) }
}

@Preview(name = "MaterialPreview", widthDp = 390, heightDp = 740)
@Composable
internal fun MaterialPreview() {
    PreviewFrame { MaterialScreen(MaterialUiState(PreviewFixtures.material, 0.5f, true), {}, {}, {}, {}, {}) }
}

@Preview(name = "Biblioteca larga escura", widthDp = 1000, heightDp = 740)
@Composable
internal fun LibraryWideDarkPreview() {
    val item = PreviewFixtures.item
    PreviewFrame(dark = true) {
        LibraryScreen(
            LibraryScreenState("", false, listOf(LibraryMaterialItem(item.material, item.progress))),
            {},
            {},
            {},
            {},
        )
    }
}
