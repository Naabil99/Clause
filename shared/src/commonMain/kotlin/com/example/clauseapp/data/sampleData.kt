package com.example.clauseapp.data

import com.example.clauseapp.models.ChatMessage
import com.example.clauseapp.models.DocParagraph
import com.example.clauseapp.models.LegalDocument

object SampleData {

    val documents = listOf(
        LegalDocument(
            id = 1,
            title = "Mutual Non-Disclosure Agreement",
            paragraphs = listOf(
                DocParagraph("1", "This Agreement is made between Alpine Analytics AG (the \"Company\") and Lakeview Consulting GmbH (the \"Partner\"), together the \"Parties\"."),
                DocParagraph("2", "\"Confidential Information\" means any business, technical or financial information disclosed by one Party to the other, in any form, that is marked as confidential or would reasonably be understood as confidential."),
                DocParagraph("3", "The receiving Party shall use Confidential Information only to evaluate a possible business relationship and shall not disclose it to any third party without prior written consent."),
                DocParagraph("4", "If the receiving Party becomes aware of any unauthorised disclosure, it shall notify the disclosing Party in writing within 48 hours and take reasonable steps to limit the damage."),
                DocParagraph("5", "Obligations under this Agreement do not apply to information that is publicly available, already known to the receiving Party, or required to be disclosed by law."),
                DocParagraph("6", "The Parties agree that a breach may cause irreparable harm, and the disclosing Party may seek injunctive relief in addition to any damages."),
                DocParagraph("7", "This Agreement remains in force for three years from the date of signature. Confidentiality obligations survive termination for a further two years."),
                DocParagraph("8", "This Agreement is governed by Swiss law. The courts of Zug have exclusive jurisdiction."),
            ),
        )
    )
    val contract = documents[0];

    val messages = listOf(
        ChatMessage(
            1,
            fromUser = true,
            text = "What happens if confidential information is leaked?"
        ),
        ChatMessage(
            2, fromUser = false,
            text = "The receiving party must notify the other side in writing within 48 hours and limit the damage. The disclosing party can also seek an injunction on top of damages.",
            citations = listOf("4", "6"),
        ),
    )
}