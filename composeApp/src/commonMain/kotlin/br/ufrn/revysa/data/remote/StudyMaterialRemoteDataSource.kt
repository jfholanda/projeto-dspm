package br.ufrn.revysa.data.remote

import br.ufrn.revysa.domain.model.Chapter
import br.ufrn.revysa.domain.model.ChapterSourceFormat
import br.ufrn.revysa.domain.model.StudyMaterial
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.expectSuccess
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.HttpHeaders
import io.ktor.serialization.JsonConvertException
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

internal fun interface StudyMaterialRemoteDataSource {
    suspend fun fetchPublishedMaterials(): List<StudyMaterial>
}

internal class SupabaseStudyMaterialRemoteDataSource(
    private val client: HttpClient,
    private val projectUrl: String,
    private val publicKey: String,
) : StudyMaterialRemoteDataSource {
    override suspend fun fetchPublishedMaterials(): List<StudyMaterial> {
        if (projectUrl.isBlank() || publicKey.isBlank()) throw InvalidCatalogResponseException()
        return try {
            client.get("${projectUrl.trimEnd('/')}/rest/v1/study_materials") {
                header("apikey", publicKey)
                header(HttpHeaders.Authorization, "Bearer $publicKey")
                parameter("select", "id,title,subject,description,chapters,question,answers,correct_answer_index")
                parameter("is_published", "eq.true")
                parameter("order", "id.asc")
            }.body<List<StudyMaterialDto>>().map(StudyMaterialDto::toDomain)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (offline: IOException) {
            throw NoConnectionException(offline)
        } catch (invalid: JsonConvertException) {
            throw InvalidCatalogResponseException(invalid)
        } catch (invalid: SerializationException) {
            throw InvalidCatalogResponseException(invalid)
        } catch (invalid: ResponseException) {
            throw InvalidCatalogResponseException(invalid)
        } catch (invalid: IllegalArgumentException) {
            throw InvalidCatalogResponseException(invalid)
        }
    }
}

@Serializable
internal data class StudyMaterialDto(
    val id: String,
    val title: String,
    val subject: String,
    val description: String,
    val chapters: List<ChapterDto>,
    val question: String,
    val answers: List<String>,
    @SerialName("correct_answer_index") val correctAnswerIndex: Int,
) {
    fun toDomain(): StudyMaterial {
        require(correctAnswerIndex in answers.indices) { "Índice de resposta correta fora do catálogo." }
        return StudyMaterial(
            id = id,
            title = title,
            subject = subject,
            description = description,
            chapters = chapters.map { it.toDomain() },
            question = question,
            answers = answers,
            correctAnswerIndex = correctAnswerIndex,
        )
    }

    companion object {
        fun fromDomain(material: StudyMaterial) =
            StudyMaterialDto(
                id = material.id,
                title = material.title,
                subject = material.subject,
                description = material.description,
                chapters = material.chapters.map { ChapterDto.fromDomain(it) },
                question = material.question,
                answers = material.answers,
                correctAnswerIndex = material.correctAnswerIndex,
            )
    }
}

@Serializable
internal data class ChapterDto(
    val title: String,
    val text: String,
    val keyIdea: String,
    val sourceUrls: List<String> = emptyList(),
    val sourceFormat: String = "NONE",
) {
    fun toDomain() =
        Chapter(
            title = title,
            text = text,
            keyIdea = keyIdea,
            sourceUrls = sourceUrls,
            sourceFormat =
                runCatching { ChapterSourceFormat.valueOf(sourceFormat.uppercase()) }
                    .getOrDefault(ChapterSourceFormat.NONE),
        )

    companion object {
        fun fromDomain(chapter: Chapter) =
            ChapterDto(
                chapter.title,
                chapter.text,
                chapter.keyIdea,
                chapter.sourceUrls,
                chapter.sourceFormat.name,
            )
    }
}

internal class NoConnectionException(cause: Throwable? = null) : Exception("Sem conexão com a internet.", cause)

internal class InvalidCatalogResponseException(cause: Throwable? = null) : Exception("Resposta inválida do catálogo.", cause)

internal fun createRevysaHttpClientConfig(): io.ktor.client.HttpClientConfig<*>.() -> Unit =
    {
        expectSuccess = true
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

internal expect fun createPlatformHttpClient(): HttpClient
