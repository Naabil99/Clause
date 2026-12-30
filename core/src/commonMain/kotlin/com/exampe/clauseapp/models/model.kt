package com.exampe.clauseapp.models

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
enum class FileType { PLAIN_TEXT }

@Serializable
data class DocParagraph(val id: String, val text: String)

@Serializable
data class LegalDocument(
    val id: Int,
    val title: String,
    val paragraphs: List<DocParagraph>,
    val fileType: FileType = FileType.PLAIN_TEXT,
    val date: LocalDate,
)

@Serializable
data class DocumentSummary(
    val id: Int,
    val title: String,
    val paragraphCount: Int,
    val fileType: FileType,
    val date: LocalDate,
)

fun LegalDocument.toSummary() = DocumentSummary(id, title, paragraphs.size, fileType, date)


data class ChatMessage(
    val id: Int,
    val fromUser: Boolean,
    val text: String,
    val citations: List<String> = emptyList(),
    val isStreaming: Boolean = false,
    val isError: Boolean = false,
)

