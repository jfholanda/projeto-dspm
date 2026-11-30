package br.ufrn.revysa

import br.ufrn.revysa.data.remote.InvalidCatalogResponseException
import br.ufrn.revysa.data.remote.NoConnectionException
import br.ufrn.revysa.data.remote.SupabaseStudyMaterialRemoteDataSource
import br.ufrn.revysa.data.remote.createRevysaHttpClientConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class SupabaseStudyMaterialRemoteDataSourceTest {
    @Test
    fun mapsPublishedRowsIntoDomainModels() =
        runTest {
            val client =
                HttpClient(
                    MockEngine {
                        respond(
                            content = VALID_ROW,
                            headers = headersOf(HttpHeaders.ContentType, "application/json"),
                        )
                    },
                    createRevysaHttpClientConfig(),
                )
            val dataSource = SupabaseStudyMaterialRemoteDataSource(client, "https://sample.supabase.co", "public-key")

            val result = dataSource.fetchPublishedMaterials().single()

            assertEquals("machine-learning", result.id)
            assertEquals("Gradiente descendente", result.chapters.single().title)
            assertEquals("Tamanho do passo", result.chapters.single().keyIdea)
            assertEquals(1, result.correctAnswerIndex)
            client.close()
        }

    @Test
    fun mapsHttpFailureToInvalidResponse() =
        runTest {
            val client =
                HttpClient(
                    MockEngine { respond("erro", HttpStatusCode.InternalServerError) },
                    createRevysaHttpClientConfig(),
                )
            val dataSource = SupabaseStudyMaterialRemoteDataSource(client, "https://sample.supabase.co", "public-key")

            assertFailsWith<InvalidCatalogResponseException> { dataSource.fetchPublishedMaterials() }
            client.close()
        }

    @Test
    fun mapsMalformedJsonToInvalidResponse() =
        runTest {
            val client =
                HttpClient(
                    MockEngine {
                        respond("{", headers = headersOf(HttpHeaders.ContentType, "application/json"))
                    },
                    createRevysaHttpClientConfig(),
                )
            val dataSource = SupabaseStudyMaterialRemoteDataSource(client, "https://sample.supabase.co", "public-key")

            assertFailsWith<InvalidCatalogResponseException> { dataSource.fetchPublishedMaterials() }
            client.close()
        }

    @Test
    fun mapsConnectionFailureSeparately() =
        runTest {
            val client = HttpClient(MockEngine { throw IOException("offline") }, createRevysaHttpClientConfig())
            val dataSource = SupabaseStudyMaterialRemoteDataSource(client, "https://sample.supabase.co", "public-key")

            assertFailsWith<NoConnectionException> { dataSource.fetchPublishedMaterials() }
            client.close()
        }

    private companion object {
        const val VALID_ROW =
            """[
                {
                    "id":"machine-learning",
                    "title":"Aprendizado de Máquina",
                    "subject":"IA",
                    "description":"Conteúdo próprio",
                    "chapters":[{"title":"Gradiente descendente","text":"O gradiente orienta o ajuste.","keyIdea":"Tamanho do passo","extra":"ignorado"}],
                    "question":"O que controla a taxa?",
                    "answers":["Dados","Tamanho"],
                    "correct_answer_index":1,
                    "ignored_field":"aceito"
                }
            ]"""
    }
}
