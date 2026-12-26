package com.example.clauseapp.models

data class DocParagraph(val id: String, val text: String)

data class LegalDocument(val id: Int, val title: String, val paragraphs: List<DocParagraph>)

data class ChatMessage(
    val id: Int,
    val fromUser: Boolean,
    val text: String,
    val citations: List<String> = emptyList(),
)

