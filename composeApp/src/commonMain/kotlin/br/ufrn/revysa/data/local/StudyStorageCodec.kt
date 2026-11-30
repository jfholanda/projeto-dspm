package br.ufrn.revysa.data.local

import br.ufrn.revysa.data.remote.StudyMaterialDto
import br.ufrn.revysa.domain.model.ChapterReference
import br.ufrn.revysa.domain.model.StudyCard
import br.ufrn.revysa.domain.model.StudyMaterial
import br.ufrn.revysa.domain.model.StudyNote
import br.ufrn.revysa.domain.model.StudySnapshot
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

internal class StudyStorageCodec(
    private val json: Json = Json { ignoreUnknownKeys = true },
) {
    fun encodeSnapshot(snapshot: StudySnapshot): String = json.encodeToString(SnapshotDto.from(snapshot))

    fun decodeSnapshot(encoded: String): StudySnapshot = json.decodeFromString<SnapshotDto>(encoded).toDomain()

    fun encodeCatalog(materials: List<StudyMaterial>): String = json.encodeToString(materials.map(StudyMaterialDto::fromDomain))

    fun decodeCatalog(encoded: String): List<StudyMaterial> =
        json.decodeFromString<List<StudyMaterialDto>>(encoded).map(StudyMaterialDto::toDomain)
}

@Serializable
private data class SnapshotDto(
    val savedMaterialIds: List<String>,
    val cards: List<CardDto>,
    val notes: List<NoteDto>,
    val highlights: List<ReferenceDto>,
    val readChapters: List<ReferenceDto>,
    val quizResults: Map<String, Boolean>,
    val reviewed: Int,
) {
    fun toDomain() =
        StudySnapshot(
            savedMaterialIds = savedMaterialIds,
            cards = cards.map { it.toDomain() },
            notes = notes.map { it.toDomain() },
            highlights = highlights.map { it.toDomain() },
            readChapters = readChapters.map { it.toDomain() },
            quizResults = quizResults,
            reviewed = reviewed,
        )

    companion object {
        fun from(snapshot: StudySnapshot) =
            SnapshotDto(
                savedMaterialIds = snapshot.savedMaterialIds,
                cards =
                    snapshot.cards.map {
                        CardDto(
                            it.materialId,
                            it.chapter,
                            it.question,
                            it.answer,
                            it.id,
                            it.intervalDays,
                            it.nextReviewAtEpochMillis,
                        )
                    },
                notes = snapshot.notes.map { NoteDto(it.materialId, it.chapter, it.text) },
                highlights = snapshot.highlights.map { ReferenceDto(it.materialId, it.chapter) },
                readChapters = snapshot.readChapters.map { ReferenceDto(it.materialId, it.chapter) },
                quizResults = snapshot.quizResults,
                reviewed = snapshot.reviewed,
            )
    }
}

@Serializable
private data class CardDto(
    val materialId: String,
    val chapter: Int,
    val question: String,
    val answer: String,
    val id: String,
    val intervalDays: Double,
    val nextReviewAtEpochMillis: Long,
) {
    fun toDomain() = StudyCard(materialId, chapter, question, answer, id, intervalDays, nextReviewAtEpochMillis)
}

@Serializable
private data class NoteDto(val materialId: String, val chapter: Int, val text: String) {
    fun toDomain() = StudyNote(materialId, chapter, text)
}

@Serializable
private data class ReferenceDto(val materialId: String, val chapter: Int) {
    fun toDomain() = ChapterReference(materialId, chapter)
}
