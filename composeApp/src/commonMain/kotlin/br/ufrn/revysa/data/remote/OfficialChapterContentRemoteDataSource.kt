package br.ufrn.revysa.data.remote

import br.ufrn.revysa.domain.model.Chapter
import br.ufrn.revysa.domain.model.ChapterSourceFormat
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

internal fun interface ChapterContentRemoteDataSource {
    suspend fun fetch(chapter: Chapter): String
}

internal class OfficialChapterContentRemoteDataSource(
    private val client: HttpClient,
) : ChapterContentRemoteDataSource {
    override suspend fun fetch(chapter: Chapter): String {
        require(chapter.sourceUrls.isNotEmpty()) { "O capítulo não tem uma fonte configurada." }
        val sourceText =
            when (chapter.sourceFormat) {
                ChapterSourceFormat.MARKDOWN ->
                    coroutineScope {
                        chapter.sourceUrls
                            .map { url -> async { client.get(url).bodyAsText() } }
                            .awaitAll()
                            .joinToString("\n\n")
                    }
                ChapterSourceFormat.HTML -> client.get(chapter.sourceUrls.single()).bodyAsText()
                ChapterSourceFormat.NONE -> error("Formato de fonte não configurado.")
            }
        return when (chapter.sourceFormat) {
            ChapterSourceFormat.MARKDOWN -> markdownToReadableText(sourceText)
            ChapterSourceFormat.HTML -> htmlToReadableText(sourceText)
            ChapterSourceFormat.NONE -> sourceText
        }.trim()
    }
}

private fun markdownToReadableText(markdown: String): String =
    markdown
        .replace(Regex("(?s)^---\\s*\\n.*?\\n---\\s*\\n"), "")
        .replace(Regex("(?m)^\\s*\\([^\\n]+\\)=\\s*$"), "")
        .replace(Regex("(?m)^\\s*\\[[^]]+]:\\s+\\S+.*$"), "")
        .replace(Regex("!\\[([^]]*)](?:\\([^)]*\\)|\\[[^]]*])"), "[Imagem: $1]")
        .replace(Regex("\\[([^]]+)]\\((?:[^()]|\\([^()]*\\))*\\)"), "$1")
        .replace(Regex("(?m)^#{1,6}\\s*"), "")
        .replace(Regex("(?m)^\\s*```[^\\n]*$"), "")
        .replace(Regex("(?m)^\\s*\\{:[^}]+}\\s*$"), "")
        .replace(Regex("(?m)^\\s*:{3,}[^\\n]*$"), "")
        .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
        .replace(Regex("__([^_]+)__"), "$1")
        .replace(Regex("\\*([^*]+)\\*"), "$1")
        .replace(Regex("_([^_]+)_"), "$1")
        .replace(Regex("`([^`]+)`"), "$1")
        .replace(Regex("(?m)^\\s*>\\s?"), "")
        .replace(Regex("(?m)^\\s*[-+*]\\s+"), "• ")
        .replace(Regex("(?m)^\\s*(\\d+)\\.\\s+"), "$1. ")
        .replace(Regex("\\n{3,}"), "\n\n")

private fun htmlToReadableText(html: String): String {
    val mainContent =
        Regex("<main\\b[^>]*>(.*?)</main>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(html)
            ?.groupValues
            ?.get(1)
            ?: Regex(
                "<div\\b[^>]*id=[\"']quarto-document-content[\"'][^>]*>(.*?)</div>",
                setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
            )
                .find(html)
                ?.groupValues
                ?.get(1)
            ?: html

    return mainContent
        .replace(
            Regex("<(script|style|svg|nav|button|noscript)\\b[^>]*>.*?</\\1>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)),
            " ",
        )
        .replace(Regex("<img\\b[^>]*alt=[\"']([^\"']*)[\"'][^>]*>", RegexOption.IGNORE_CASE), " [Imagem: $1] ")
        .replace(Regex("<img\\b[^>]*>", RegexOption.IGNORE_CASE), " ")
        .replace(Regex("<(td|th)\\b[^>]*>", RegexOption.IGNORE_CASE), " ")
        .replace(Regex("</(td|th)>", RegexOption.IGNORE_CASE), " | ")
        .replace(
            Regex(
                "<br\\s*/?>|</(p|div|section|article|h[1-6]|li|ul|ol|blockquote|pre|tr|table|figure|figcaption)>",
                RegexOption.IGNORE_CASE,
            ),
            "\n\n",
        )
        .replace(Regex("<(p|div|section|article|h[1-6]|li|blockquote|pre|tr|figure|figcaption)\\b[^>]*>", RegexOption.IGNORE_CASE), "\n")
        .replace(Regex("<[^>]+>"), "")
        .decodeHtmlEntities()
        .replace(Regex("[\\t ]+"), " ")
        .replace(Regex(" *\\n *"), "\n")
        .replace(Regex("\\n{3,}"), "\n\n")
}

private fun String.decodeHtmlEntities(): String {
    var decoded = this
    val namedEntities =
        mapOf(
            "&nbsp;" to " ", "&amp;" to "&", "&lt;" to "<", "&gt;" to ">", "&quot;" to "\"",
            "&#39;" to "'", "&apos;" to "'", "&ndash;" to "–", "&mdash;" to "—", "&ldquo;" to "“",
            "&rdquo;" to "”", "&lsquo;" to "‘", "&rsquo;" to "’", "&hellip;" to "…", "&times;" to "×",
            "&alpha;" to "α", "&beta;" to "β", "&gamma;" to "γ", "&pi;" to "π", "&ge;" to "≥",
            "&le;" to "≤", "&ne;" to "≠", "&infin;" to "∞", "&plusmn;" to "±",
        )
    namedEntities.forEach { (entity, value) -> decoded = decoded.replace(entity, value, ignoreCase = true) }
    return Regex("&#(x[0-9a-fA-F]+|[0-9]+);").replace(decoded) { match ->
        val digits = match.groupValues[1]
        val codePoint = digits.removePrefix("x").toIntOrNull(if (digits.startsWith("x")) 16 else 10)
        codePoint?.takeIf { it in 0..0xFFFF }?.toChar()?.toString() ?: match.value
    }
}
