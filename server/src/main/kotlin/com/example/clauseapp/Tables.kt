package com.example.clauseapp

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.date

object Documents : Table("documents") {
    val id = integer("id")
    val title = varchar("title", 255)
    val fileType = varchar("file_type", 32)
    val date = date("document_date")
    override val primaryKey = PrimaryKey(id)
}

object Paragraphs : Table("paragraphs") {
    val documentId = integer("document_id").references(Documents.id)   // foreign key
    val paragraphId = varchar("paragraph_id", 16)
    val position = integer("position")   // keeps the paragraph order
    val text = text("text")

    override val primaryKey = PrimaryKey(documentId, paragraphId)
}