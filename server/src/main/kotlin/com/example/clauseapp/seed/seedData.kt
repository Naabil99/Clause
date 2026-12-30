package com.example.clauseapp.seed

import com.example.clauseapp.models.DocParagraph
import com.example.clauseapp.models.FileType
import com.example.clauseapp.models.LegalDocument
import kotlinx.datetime.LocalDate

/**
 * Realistic (but fictional) seed data: 12 contract templates × 4 variants = 48 documents.
 * Real firms work exactly like this: many contracts built from the same templates,
 * with different parties, amounts, dates and terms.
 * All companies and people are invented.
 */
object SeedData {

    val documents: List<LegalDocument> by lazy { generate() }

    private const val VARIANTS_PER_TEMPLATE = 4

    // Exactly 12 companies: the formula below guarantees party A and B are never the same
    private val companies = listOf(
        "Alpine Analytics AG", "Lakeview Consulting GmbH", "Rigiblick Software AG",
        "Lindenhof Logistics GmbH", "Aare Biotech AG", "Säntis Capital Partners AG",
        "Seefeld Design Studio GmbH", "Uetliberg Energy AG", "Limmat Health Technologies AG",
        "Glärnisch Construction AG", "Brunnen Foods AG", "Reuss Mobility GmbH",
    )
    private val people = listOf(
        "Lena Fischer", "Marco Bianchi", "Sara Keller", "Jonas Meier", "Elena Rossi", "David Brunner",
        "Nina Schmid", "Luca Moretti", "Anna Weber", "Tim Huber", "Laura Gerber", "Samuel Baumann",
    )
    private val cities = listOf("Zug", "Zurich", "Lucerne", "Basel", "Bern", "Geneva", "Lausanne", "Lugano")
    private val roles = listOf(
        "Senior Software Engineer", "Product Designer", "Data Analyst",
        "Mobile Developer", "Legal Counsel", "Project Manager",
    )
    private val months = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    )

    private class Template(
        val title: String,
        val partyBIsPerson: Boolean,
        val clauses: List<String>,
    )

    private fun generate(): List<LegalDocument> {
        val documents = mutableListOf<LegalDocument>()
        var nextId = 1

        templates.forEachIndexed { templateIndex, template ->
            repeat(VARIANTS_PER_TEMPLATE) { variant ->
                val n = templateIndex * VARIANTS_PER_TEMPLATE + variant // unique per document
                val day = n % 27 + 1
                val monthIndex = n % 12
                val year = 2024 + n % 3
                val date = LocalDate(year, monthIndex + 1, day)
                val values = mapOf(
                    "{A}" to companies[n % companies.size],
                    "{B}" to if (template.partyBIsPerson) people[n % people.size]
                    else companies[(n * 7 + 3) % companies.size],
                    "{CITY}" to cities[n % cities.size],
                    "{DATE}" to "$day ${months[monthIndex]} $year",
                    "{YEARS}" to listOf("two", "three", "five")[n % 3],
                    "{DAYS}" to listOf("30", "60", "90")[(n + 1) % 3],
                    "{AMOUNT}" to listOf("CHF 48,000", "CHF 120,000", "CHF 250,000", "CHF 600,000")[n % 4],
                    "{SALARY}" to listOf("CHF 95,000", "CHF 110,000", "CHF 125,000", "CHF 140,000")[n % 4],
                    "{RENT}" to listOf("CHF 9,500", "CHF 12,800", "CHF 15,200", "CHF 18,600")[n % 4],
                    "{DEAL}" to listOf("CHF 4.5 million", "CHF 12 million", "CHF 27 million", "CHF 60 million")[n % 4],
                    "{ROLE}" to roles[n % roles.size],
                )

                fun fill(text: String) =
                    values.entries.fold(text) { acc, (key, value) -> acc.replace(key, value) }

                documents += LegalDocument(
                    id = nextId++,
                    title = fill(template.title),
                    paragraphs = template.clauses.mapIndexed { i, clause ->
                        DocParagraph(id = (i + 1).toString(), text = fill(clause))
                    },
                    fileType = FileType.PLAIN_TEXT,
                    date = date
                )
            }
        }
        return documents
    }

    private val templates = listOf(
        Template(
            title = "Mutual Non-Disclosure Agreement – {B}",
            partyBIsPerson = false,
            clauses = listOf(
                "This Mutual Non-Disclosure Agreement is entered into on {DATE} between {A} and {B} (each a \"Party\").",
                "\"Confidential Information\" means all business, technical, financial and personal information disclosed by one Party to the other, in any form, that is marked as confidential or would reasonably be understood to be confidential.",
                "The receiving Party shall use Confidential Information solely to evaluate a potential collaboration and shall not disclose it to any third party without the prior written consent of the disclosing Party.",
                "Disclosure is permitted to employees and advisers who need to know the information and who are bound by confidentiality obligations at least as strict as those in this Agreement.",
                "These obligations do not apply to information that is or becomes publicly available, was lawfully known to the receiving Party beforehand, or must be disclosed by law or court order.",
                "If the receiving Party becomes aware of any unauthorised disclosure, it shall notify the disclosing Party in writing within 48 hours and take all reasonable steps to limit the damage.",
                "On request, the receiving Party shall return or destroy all Confidential Information and confirm this in writing within {DAYS} days.",
                "This Agreement remains in force for {YEARS} years from the date of signature. Confidentiality obligations survive termination for a further two years.",
                "This Agreement is governed by Swiss law. The courts of {CITY} have exclusive jurisdiction.",
            ),
        ),
        Template(
            title = "SaaS Subscription Agreement – {B}",
            partyBIsPerson = false,
            clauses = listOf(
                "This Subscription Agreement dated {DATE} is made between {A} (the \"Provider\") and {B} (the \"Customer\").",
                "The Provider grants the Customer a non-exclusive, non-transferable right to access and use the hosted platform for its internal business purposes during the Subscription Term.",
                "The Subscription Term starts on the effective date and runs for {YEARS} years. It renews automatically for successive one-year periods unless either party gives {DAYS} days' written notice before the end of the current term.",
                "The Customer shall pay an annual subscription fee of {AMOUNT}, invoiced in advance and payable within 30 days of the invoice date.",
                "The Provider shall use commercially reasonable efforts to make the platform available 99.5% of the time in each calendar month, excluding scheduled maintenance announced at least 48 hours in advance.",
                "If availability falls below the agreed level, the Customer is entitled to service credits as set out in the Service Level Annex, which are its sole remedy for unavailability.",
                "The Customer retains all rights in the data it uploads. The Provider processes Customer data only to provide the service and in accordance with the Data Processing Agreement.",
                "Each party's total liability under this Agreement is limited to the fees paid by the Customer in the twelve months before the event giving rise to the claim, except in cases of gross negligence or wilful misconduct.",
                "This Agreement is governed by Swiss law. The courts of {CITY} have exclusive jurisdiction.",
            ),
        ),
        Template(
            title = "Data Processing Agreement – {B}",
            partyBIsPerson = false,
            clauses = listOf(
                "This Data Processing Agreement forms part of the services agreement between {A} (the \"Controller\") and {B} (the \"Processor\") dated {DATE}.",
                "The Processor shall process personal data only on documented instructions from the Controller and only to the extent necessary to provide the agreed services.",
                "Processing is carried out in accordance with the Swiss Federal Act on Data Protection and, where applicable, the EU General Data Protection Regulation.",
                "The Processor shall implement appropriate technical and organisational measures, including encryption in transit and at rest, access controls and regular security testing.",
                "The Processor may engage sub-processors only with the Controller's prior written authorisation and shall impose equivalent data protection obligations on them.",
                "Personal data may be transferred outside Switzerland and the EEA only to countries with an adequate level of protection or on the basis of approved standard contractual clauses.",
                "The Processor shall notify the Controller without undue delay, and in any case within 48 hours, after becoming aware of a personal data breach.",
                "On termination of the services, the Processor shall delete or return all personal data within {DAYS} days, unless storage is required by law.",
                "The Controller may audit the Processor's compliance once per year with at least 30 days' prior notice.",
            ),
        ),
        Template(
            title = "Employment Contract – {B}",
            partyBIsPerson = true,
            clauses = listOf(
                "This Employment Contract is concluded on {DATE} between {A} (the \"Employer\") and {B} (the \"Employee\").",
                "The Employee is employed as {ROLE} with a workload of 100%. The place of work is the Employer's office in {CITY}, with the possibility of working from home up to two days per week.",
                "The employment starts on the first day of the month following signature and is concluded for an indefinite period. The first three months are a probation period with a notice period of seven days.",
                "After the probation period, either party may terminate the employment with {DAYS} days' notice to the end of a month.",
                "The Employee receives an annual gross salary of {SALARY}, paid in thirteen monthly instalments.",
                "Regular working time is 42 hours per week. Overtime is compensated with time off of equal duration.",
                "The Employee is entitled to 25 working days of paid holiday per calendar year.",
                "The Employee shall keep confidential all business secrets of the Employer during and after the employment relationship.",
                "In all other respects, the provisions of the Swiss Code of Obligations apply. The place of jurisdiction is {CITY}.",
            ),
        ),
        Template(
            title = "Commercial Lease – Offices in {CITY}",
            partyBIsPerson = false,
            clauses = listOf(
                "This Lease Agreement is made on {DATE} between {A} (the \"Landlord\") and {B} (the \"Tenant\").",
                "The Landlord leases to the Tenant office premises of approximately 420 square metres on the third floor of the Landlord's building in {CITY}, together with six parking spaces.",
                "The lease begins on the first day of the following quarter and is concluded for a fixed term of {YEARS} years, with one option for the Tenant to extend by five years.",
                "The monthly net rent is {RENT}, plus a monthly advance payment of CHF 1,800 for heating and service charges, payable in advance on the first day of each month.",
                "The rent is indexed to the Swiss consumer price index and may be adjusted once a year with 30 days' written notice.",
                "The Tenant shall provide a rent deposit equal to three months' net rent, held in a blocked account in the Tenant's name.",
                "The Tenant may carry out alterations to the premises only with the Landlord's prior written consent. At the end of the lease, the premises must be returned in their original condition, normal wear and tear excepted.",
                "Sub-letting of all or part of the premises requires the Landlord's prior written consent, which may not be unreasonably withheld.",
                "This Agreement is governed by Swiss law. Disputes are subject to the conciliation authority and the courts at the location of the premises.",
            ),
        ),
        Template(
            title = "Consulting Services Agreement – {B}",
            partyBIsPerson = false,
            clauses = listOf(
                "This Consulting Services Agreement dated {DATE} is made between {A} (the \"Client\") and {B} (the \"Consultant\").",
                "The Consultant shall provide advisory services relating to the Client's digital transformation programme, as further described in each Statement of Work signed by both parties.",
                "The Consultant performs the services independently and is free to determine the means and methods of its work, subject to the agreed deliverables and timelines.",
                "Fees are charged on a time-and-materials basis at the daily rates set out in the Statement of Work, up to a maximum of {AMOUNT} per year unless otherwise agreed in writing.",
                "The Consultant invoices monthly in arrears. Invoices are payable within 30 days. Pre-approved travel expenses are reimbursed at cost.",
                "All work results created specifically for the Client become the property of the Client upon full payment. The Consultant retains its pre-existing know-how, tools and methods.",
                "Either party may terminate this Agreement with {DAYS} days' written notice. Services performed until the termination date remain payable.",
                "The Consultant shall maintain professional liability insurance with a coverage of at least CHF 2 million for the duration of this Agreement.",
                "This Agreement is governed by Swiss law. The courts of {CITY} have exclusive jurisdiction.",
            ),
        ),
        Template(
            title = "Software License Agreement – {B}",
            partyBIsPerson = false,
            clauses = listOf(
                "This Software License Agreement is entered into on {DATE} between {A} (the \"Licensor\") and {B} (the \"Licensee\").",
                "The Licensor grants the Licensee a non-exclusive, non-transferable licence to install and use the software for up to 250 named users within its group of companies.",
                "The Licensee shall not copy, modify, decompile or reverse engineer the software, except to the extent expressly permitted by mandatory law.",
                "The Licensee shall pay a one-time licence fee of {AMOUNT} and an annual maintenance fee of 18% of the licence fee.",
                "Maintenance includes bug fixes, security updates and new minor releases. Major releases are offered to the Licensee at a discounted upgrade price.",
                "The Licensor warrants that the software will materially conform to its documentation for twelve months from delivery. The Licensee's sole remedy is correction or replacement of the defective software.",
                "The Licensor shall defend the Licensee against third-party claims that the software infringes intellectual property rights and bear any damages finally awarded.",
                "The licence is granted for an indefinite period but may be terminated by either party for material breach that is not remedied within {DAYS} days of written notice.",
                "This Agreement is governed by Swiss law. The courts of {CITY} have exclusive jurisdiction.",
            ),
        ),
        Template(
            title = "Share Purchase Agreement – Acquisition of {B}",
            partyBIsPerson = false,
            clauses = listOf(
                "This Share Purchase Agreement is signed on {DATE} between {A} (the \"Buyer\") and the shareholders of {B} (together the \"Sellers\").",
                "The Sellers agree to sell and the Buyer agrees to purchase 100% of the issued share capital of {B} (the \"Company\").",
                "The purchase price amounts to {DEAL}, of which 80% is payable at closing and 20% is held in escrow for eighteen months as security for warranty claims.",
                "Closing is subject to the absence of any material adverse change and to the approval of the competition authority, if required.",
                "The Sellers warrant that the Company's financial statements give a true and fair view of its financial position and that there are no undisclosed liabilities.",
                "Warranty claims must be notified in writing within eighteen months of closing. The Sellers' aggregate liability is limited to 30% of the purchase price.",
                "For {YEARS} years after closing, the Sellers shall not compete with the Company or solicit its employees or customers.",
                "Each party bears its own costs, including the fees of its legal and financial advisers.",
                "This Agreement is governed by Swiss law. Disputes are settled by arbitration under the Swiss Rules of International Arbitration, with the seat in {CITY}.",
            ),
        ),
        Template(
            title = "Supply Agreement – {B}",
            partyBIsPerson = false,
            clauses = listOf(
                "This Supply Agreement is concluded on {DATE} between {A} (the \"Supplier\") and {B} (the \"Buyer\").",
                "The Supplier shall manufacture and deliver the products listed in Annex 1 in accordance with the agreed specifications and quality standards.",
                "The Buyer shall place binding purchase orders at least {DAYS} days before the requested delivery date and provide a non-binding twelve-month forecast each quarter.",
                "Prices are fixed for the first contract year. Thereafter, the Supplier may adjust prices once a year to reflect documented changes in raw material costs.",
                "Deliveries are made DAP to the Buyer's warehouse in {CITY} (Incoterms 2020). Risk passes to the Buyer upon delivery.",
                "The Buyer shall inspect the products within ten working days of delivery and notify any visible defects in writing. Hidden defects must be notified promptly after discovery.",
                "The Supplier warrants that the products are free from defects for 24 months from delivery and will repair or replace defective products at its own cost.",
                "If the Supplier delays delivery by more than two weeks, the Buyer may claim a penalty of 0.5% of the order value per week of delay, up to a maximum of 5%.",
                "This Agreement runs for {YEARS} years and is governed by Swiss law, excluding the UN Convention on Contracts for the International Sale of Goods.",
            ),
        ),
        Template(
            title = "Loan Agreement – {B}",
            partyBIsPerson = false,
            clauses = listOf(
                "This Loan Agreement is made on {DATE} between {A} (the \"Lender\") and {B} (the \"Borrower\").",
                "The Lender grants the Borrower a loan of {AMOUNT} to finance the expansion of its operations.",
                "The loan bears interest at a fixed rate of 4.25% per annum, calculated on the outstanding principal and payable quarterly in arrears.",
                "The loan shall be repaid in equal quarterly instalments over {YEARS} years, starting twelve months after disbursement.",
                "The Borrower may repay the loan early in whole or in part with {DAYS} days' written notice, without prepayment penalty.",
                "The Borrower shall provide its audited annual financial statements within six months of the end of each financial year.",
                "The Lender may declare the loan immediately due if the Borrower fails to pay any amount within 30 days of its due date or becomes insolvent.",
                "The Borrower shall not grant security over its assets to any other lender without the Lender's prior written consent.",
                "This Agreement is governed by Swiss law. The courts of {CITY} have exclusive jurisdiction.",
            ),
        ),
        Template(
            title = "Freelance Agreement – {B}",
            partyBIsPerson = true,
            clauses = listOf(
                "This Freelance Agreement is concluded on {DATE} between {A} (the \"Company\") and {B} (the \"Freelancer\").",
                "The Freelancer shall provide services as {ROLE} for the Company's product team, as described in the project brief attached to this Agreement.",
                "The Freelancer works as an independent contractor and is responsible for paying their own social security contributions and taxes.",
                "The Company pays an hourly rate of CHF 120, excluding VAT, for a maximum of 80 hours per month. Hours must be documented in the Company's time-tracking tool.",
                "The Freelancer invoices monthly. Invoices are payable within 30 days of receipt.",
                "All rights in work results created under this Agreement are transferred to the Company upon creation.",
                "The Freelancer may work for other clients, provided this does not create a conflict of interest with the Company's business.",
                "Either party may terminate this Agreement with {DAYS} days' written notice.",
                "This Agreement is governed by Swiss law. The place of jurisdiction is {CITY}.",
            ),
        ),
        Template(
            title = "Joint Venture Agreement – {B}",
            partyBIsPerson = false,
            clauses = listOf(
                "This Joint Venture Agreement is entered into on {DATE} between {A} and {B} (together the \"Partners\").",
                "The Partners agree to establish a joint venture company in {CITY} to develop and market solutions combining their respective technologies.",
                "{A} and {B} each hold 50% of the shares of the joint venture company and each appoint two members of its board of directors.",
                "Each Partner shall contribute {AMOUNT} in cash on incorporation. Further funding requires the unanimous approval of the board.",
                "Important decisions, including the annual budget, the appointment of the CEO and any acquisition, require the approval of both Partners.",
                "If the Partners cannot agree on an important decision within {DAYS} days, the matter is escalated to the CEOs of both Partners for a final attempt at resolution.",
                "Neither Partner may transfer its shares in the joint venture company to a third party without first offering them to the other Partner on the same terms.",
                "The Partners shall not compete with the joint venture company in its field of activity for as long as they hold shares and for {YEARS} years thereafter.",
                "This Agreement is governed by Swiss law. Disputes are settled by arbitration with the seat in {CITY}.",
            ),
        ),
    )
}