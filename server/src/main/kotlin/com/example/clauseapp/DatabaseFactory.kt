package com.example.clauseapp

import com.example.clauseapp.seed.SeedData
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

object DatabaseFactory {

    fun init() {
        val config = HikariConfig().apply {
            jdbcUrl = env("DATABASE_URL")
            username = env("DATABASE_USER")
            password = env("DATABASE_PASSWORD")
            driverClassName = "org.postgresql.Driver"
            maximumPoolSize = 3   // the free plan doesn't need more
        }
        Database.connect(HikariDataSource(config))

        transaction {
            SchemaUtils.create(Documents, Paragraphs)   // CREATE TABLE IF NOT EXISTS
            seedIfEmpty()
        }
    }

    // Fills the tables with the mock data the first time only
    private fun seedIfEmpty() {
        if (!Documents.selectAll().empty()) return

        SeedData.documents.forEach { doc ->
            Documents.insert {
                it[Documents.id] = doc.id
                it[Documents.title] = doc.title
                it[Documents.fileType] = doc.fileType.name
                it[Documents.date] = doc.date
            }
            Paragraphs.batchInsert(doc.paragraphs.withIndex()) { (index, paragraph) ->
                this[Paragraphs.documentId] = doc.id
                this[Paragraphs.paragraphId] = paragraph.id
                this[Paragraphs.position] = index
                this[Paragraphs.text] = paragraph.text
            }
        }
    }

    private fun env(name: String): String =
        System.getenv(name) ?: error("Environment variable $name is not set")
}