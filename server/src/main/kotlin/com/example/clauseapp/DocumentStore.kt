package com.example.clauseapp

import com.example.clauseapp.models.DocParagraph
import com.example.clauseapp.models.DocumentSummary
import com.example.clauseapp.models.FileType
import com.example.clauseapp.models.LegalDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.count
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class DocumentStore {

    // SELECT d.id, d.title, d.file_type, COUNT(p.paragraph_id)
    // FROM documents d LEFT JOIN paragraphs p ON ... GROUP BY ... ORDER BY d.id
    suspend fun allSummaries(): List<DocumentSummary> = dbQuery {
        val paragraphCount = Paragraphs.paragraphId.count()

        (Documents leftJoin Paragraphs)
            .select(Documents.id, Documents.title, Documents.fileType,Documents.date, paragraphCount)
            .groupBy(Documents.id, Documents.title, Documents.fileType, Documents.date)
            .orderBy(Documents.date to SortOrder.DESC, Documents.id to SortOrder.ASC)
            .map { row ->
                DocumentSummary(
                    id = row[Documents.id],
                    title = row[Documents.title],
                    paragraphCount = row[paragraphCount].toInt(),
                    fileType = FileType.valueOf(row[Documents.fileType]),
                    date = row[Documents.date],
                )
            }
    }

    suspend fun byId(id: Int): LegalDocument? = dbQuery {
        val row = Documents.selectAll()
            .where { Documents.id eq id }
            .singleOrNull()
            ?: return@dbQuery null   // no such document → 404 in the route

        val paragraphs = Paragraphs.selectAll()
            .where { Paragraphs.documentId eq id }
            .orderBy(Paragraphs.position)
            .map { DocParagraph(it[Paragraphs.paragraphId], it[Paragraphs.text]) }

        LegalDocument(
            id = row[Documents.id],
            title = row[Documents.title],
            paragraphs = paragraphs,
            fileType = FileType.valueOf(row[Documents.fileType]),
            date = row[Documents.date],
        )
    }

    // Runs blocking database code on the IO thread pool
    private suspend fun <T> dbQuery(block: () -> T): T =
        withContext(Dispatchers.IO) { transaction { block() } }
}