package com.example.data

/**
 * Curated directory data for VakeelDesk Academy sourced from:
 * 1. VakeelDesk_Free_Legal_Courses_Directory.xlsx (17 Free Certificate Courses + Research + Excluded)
 * 2. VakeelDesk_Academy_Admissions_Demo.html (Admissions & DBRAU Verification Notes)
 * 3. VakeelDesk_AIBE_Academy_Demo.html (AIBE Syllabus, 10 Official Links, MCQ Quiz, Junior Advocate Track)
 * 4. VakeelDesk_Pan_India_Free_Judiciary_Resources.xlsx (24 Pan-India Judiciary Resources)
 */

data class AcademyCourseEntry(
    val id: String,
    val category: String,
    val title: String,
    val provider: String,
    val country: String,
    val portalUrl: String,
    val directUrl: String,
    val duration: String,
    val learningFee: String,
    val certificateFee: String,
    val isConditional: Boolean,
    val statusLabel: String,
    val relevance: String,
    val verificationNote: String
)

data class AcademyResourceLink(
    val badge: String,
    val title: String,
    val description: String,
    val url: String,
    val isOfficial: Boolean = true
)

data class AibeQuizQuestion(
    val id: Int,
    val questionEn: String,
    val questionHi: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class JuniorAdvocateTrack(
    val tag: String,
    val title: String,
    val summary: String
)

data class JudiciaryResourceEntry(
    val id: String,
    val category: String,
    val name: String,
    val description: String,
    val stateCoverage: String,
    val language: String,
    val url: String,
    val sourceType: String,
    val loginRequired: String,
    val freeNote: String,
    val status: String
)

data class ExcludedPlatformEntry(
    val platform: String,
    val condition: String,
    val treatment: String,
    val url: String
)

data class EcosystemLinkEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String
)

data class CourtPortalLink(
    val id: String,
    val shortTitle: String,
    val title: String,
    val subtitle: String,
    val url: String,
    val accentHex: Long,
    val jurisdiction: String = "India",
    val category: String = "Court"
)

object VakeelDeskAcademyData {

    const val DBRAU_SHARED_URL = "https://share.google/ESrHKhDhp6HeLrzxt"
    const val DBRAU_ADMISSION_URL = "https://dbrau.ac.in/"
    const val DBRAU_RULES_URL = "https://dbrau.ac.in/"

    val ecosystemLinks: List<EcosystemLinkEntry> = listOf(
        EcosystemLinkEntry(
            id = "lawyers_loan",
            title = "Lawyer's Loan",
            subtitle = "Practice & Office Finance",
            url = "https://www.bajajfinserv.in/loan-for-lawyers"
        ),
        EcosystemLinkEntry(
            id = "doc_dispatch",
            title = "Doc. Dispatch",
            subtitle = "India Post Speed Post Portal",
            url = "https://app.indiapost.gov.in/customer-selfservice/login"
        ),
        EcosystemLinkEntry(
            id = "health_wellness",
            title = "Health & Wellness",
            subtitle = "eSanjeevani Govt OPD",
            url = "https://esanjeevani.mohfw.gov.in/#/patient/signin"
        ),
        EcosystemLinkEntry(
            id = "lawmart_store",
            title = "LawMart Store",
            subtitle = "Bare Acts, Robes & Gear",
            url = "https://www.lawmart.in/"
        )
    )

    val defaultCourtPortals: List<CourtPortalLink> = listOf(
        CourtPortalLink(
            id = "supreme_court",
            shortTitle = "Supreme Court",
            title = "Supreme Court of India",
            subtitle = "sci.gov.in",
            url = "https://sci.gov.in/",
            accentHex = 0xFF1E3A8A,
            jurisdiction = "India",
            category = "Supreme Court"
        ),
        CourtPortalLink(
            id = "ecourts_district",
            shortTitle = "District Courts",
            title = "District & Sessions Court",
            subtitle = "services.ecourts.gov.in",
            url = "https://services.ecourts.gov.in/",
            accentHex = 0xFF047857,
            jurisdiction = "All India",
            category = "District / Subordinate Court"
        ),
        CourtPortalLink(
            id = "high_courts",
            shortTitle = "High Courts",
            title = "25 High Courts of India",
            subtitle = "Tap for 25 States",
            url = "https://hcservices.ecourts.gov.in/hcservices/",
            accentHex = 0xFF7C3AED,
            jurisdiction = "25 High Courts",
            category = "High Court"
        ),
        CourtPortalLink(
            id = "tribunals_all",
            shortTitle = "Tribunals (11)",
            title = "National & Tax Tribunals",
            subtitle = "NCLT • CAT • DRT • ITAT",
            url = "https://efiling.nclt.gov.in/",
            accentHex = 0xFF0F766E,
            jurisdiction = "India",
            category = "Tribunal"
        ),
        CourtPortalLink(
            id = "ncdrc",
            shortTitle = "Consumer Court",
            title = "NCDRC Consumer Commission",
            subtitle = "e-jagriti.gov.in",
            url = "https://e-jagriti.gov.in/",
            accentHex = 0xFF9F1239,
            jurisdiction = "India",
            category = "Consumer Commission"
        ),
        CourtPortalLink(
            id = "njdg_grid",
            shortTitle = "NJDG Grid (3)",
            title = "National Judicial Data Grid",
            subtitle = "District • HC • SC Grid",
            url = "https://njdg.ecourts.gov.in/",
            accentHex = 0xFF4338CA,
            jurisdiction = "India",
            category = "Judicial Data Grid"
        ),
        CourtPortalLink(
            id = "judgments",
            shortTitle = "Judgments",
            title = "eCourts Judgments",
            subtitle = "judgments.ecourts.gov.in",
            url = "https://judgments.ecourts.gov.in/",
            accentHex = 0xFFB45309,
            jurisdiction = "India",
            category = "Judgments"
        ),
        CourtPortalLink(
            id = "virtual_traffic",
            shortTitle = "Virtual Courts",
            title = "Challan & Virtual Court",
            subtitle = "vcourts.gov.in",
            url = "https://vcourts.gov.in/virtualcourt/",
            accentHex = 0xFF1D4ED8,
            jurisdiction = "India",
            category = "Virtual Court"
        )
    )

    val highCourtPortals: List<CourtPortalLink> = listOf(
        CourtPortalLink("hc_allahabad", "Allahabad HC", "Allahabad High Court", "Uttar Pradesh", "https://allahabadhighcourt.in/", 0xFF1E3A8A, "Uttar Pradesh", "High Court"),
        CourtPortalLink("hc_andhra", "Andhra HC", "Andhra Pradesh High Court", "Andhra Pradesh", "https://aphc.gov.in/", 0xFF047857, "Andhra Pradesh", "High Court"),
        CourtPortalLink("hc_bombay", "Bombay HC", "Bombay High Court", "Maharashtra", "https://bombayhighcourt.gov.in/", 0xFF7C3AED, "Maharashtra", "High Court"),
        CourtPortalLink("hc_calcutta", "Calcutta HC", "Calcutta High Court", "West Bengal", "https://calcuttahighcourt.gov.in/", 0xFF0F766E, "West Bengal", "High Court"),
        CourtPortalLink("hc_chhattisgarh", "Chhattisgarh", "Chhattisgarh High Court", "Chhattisgarh", "https://highcourt.cg.gov.in/", 0xFFB45309, "Chhattisgarh", "High Court"),
        CourtPortalLink("hc_delhi", "Delhi HC", "Delhi High Court", "Delhi", "https://delhihighcourt.nic.in/", 0xFF9F1239, "Delhi", "High Court"),
        CourtPortalLink("hc_gauhati", "Gauhati HC", "Gauhati High Court", "Assam & NE", "https://ghconline.gov.in/", 0xFF1D4ED8, "Assam & NE States", "High Court"),
        CourtPortalLink("hc_gujarat", "Gujarat HC", "Gujarat High Court", "Gujarat", "https://gujarathighcourt.nic.in/", 0xFF4338CA, "Gujarat", "High Court"),
        CourtPortalLink("hc_himachal", "Himachal HC", "Himachal Pradesh High Court", "Himachal Pradesh", "https://hphighcourt.nic.in/", 0xFF0E7490, "Himachal Pradesh", "High Court"),
        CourtPortalLink("hc_jk", "J&K Ladakh", "Jammu & Kashmir and Ladakh High Court", "J&K and Ladakh", "https://jkhighcourt.nic.in/", 0xFF1E3A8A, "Jammu & Kashmir and Ladakh", "High Court"),
        CourtPortalLink("hc_jharkhand", "Jharkhand HC", "Jharkhand High Court", "Jharkhand", "https://jharkhandhighcourt.nic.in/", 0xFF047857, "Jharkhand", "High Court"),
        CourtPortalLink("hc_karnataka", "Karnataka HC", "Karnataka High Court", "Karnataka", "https://karnatakajudiciary.kar.nic.in/", 0xFF7C3AED, "Karnataka", "High Court"),
        CourtPortalLink("hc_kerala", "Kerala HC", "Kerala High Court", "Kerala", "https://highcourt.kerala.gov.in/", 0xFF0F766E, "Kerala", "High Court"),
        CourtPortalLink("hc_mp", "Madhya Pradesh", "Madhya Pradesh High Court", "Madhya Pradesh", "https://mphc.gov.in/", 0xFFB45309, "Madhya Pradesh", "High Court"),
        CourtPortalLink("hc_madras", "Madras HC", "Madras High Court", "TN & Puducherry", "https://hcmadras.tn.gov.in/", 0xFF9F1239, "Tamil Nadu and Puducherry", "High Court"),
        CourtPortalLink("hc_manipur", "Manipur HC", "Manipur High Court", "Manipur", "https://hcmimphal.nic.in/", 0xFF1D4ED8, "Manipur", "High Court"),
        CourtPortalLink("hc_meghalaya", "Meghalaya HC", "Meghalaya High Court", "Meghalaya", "https://meghalayahighcourt.nic.in/", 0xFF4338CA, "Meghalaya", "High Court"),
        CourtPortalLink("hc_orissa", "Orissa HC", "Orissa High Court", "Odisha", "https://orissahighcourt.nic.in/", 0xFF0E7490, "Odisha", "High Court"),
        CourtPortalLink("hc_patna", "Patna HC", "Patna High Court", "Bihar", "https://patnahighcourt.gov.in/", 0xFF1E3A8A, "Bihar", "High Court"),
        CourtPortalLink("hc_punjab_haryana", "Punjab & Har.", "Punjab & Haryana High Court", "PB, HR & CHD", "https://highcourtchd.gov.in/", 0xFF047857, "Punjab, Haryana and Chandigarh", "High Court"),
        CourtPortalLink("hc_rajasthan", "Rajasthan HC", "Rajasthan High Court", "Rajasthan", "https://hcraj.nic.in/", 0xFF7C3AED, "Rajasthan", "High Court"),
        CourtPortalLink("hc_sikkim", "Sikkim HC", "Sikkim High Court", "Sikkim", "https://hcs.gov.in/", 0xFF0F766E, "Sikkim", "High Court"),
        CourtPortalLink("hc_telangana", "Telangana HC", "Telangana High Court", "Telangana", "https://tshc.gov.in/", 0xFFB45309, "Telangana", "High Court"),
        CourtPortalLink("hc_tripura", "Tripura HC", "Tripura High Court", "Tripura", "https://thc.nic.in/", 0xFF9F1239, "Tripura", "High Court"),
        CourtPortalLink("hc_uttarakhand", "Uttarakhand", "Uttarakhand High Court", "Uttarakhand", "https://highcourtofuttarakhand.gov.in/", 0xFF1D4ED8, "Uttarakhand", "High Court")
    )

    val tribunalPortals: List<CourtPortalLink> = listOf(
        CourtPortalLink("tr_nclt", "NCLT", "National Company Law Tribunal (NCLT)", "efiling.nclt.gov.in", "https://efiling.nclt.gov.in/", 0xFF0F766E, "India", "Tribunal"),
        CourtPortalLink("tr_nclat", "NCLAT", "National Company Law Appellate Tribunal (NCLAT)", "nclat.gov.in", "https://nclat.gov.in/", 0xFF1E3A8A, "India", "Tribunal"),
        CourtPortalLink("tr_cat", "CAT", "Central Administrative Tribunal (CAT)", "cis.cgat.gov.in", "https://cis.cgat.gov.in/", 0xFF4338CA, "India", "Tribunal"),
        CourtPortalLink("tr_drt", "DRT / DRAT", "Debt Recovery Tribunal / Appellate Tribunal", "drt.etribunals.gov.in", "https://drt.etribunals.gov.in/", 0xFFB45309, "India", "Tribunal"),
        CourtPortalLink("tr_cestat", "CESTAT", "Customs, Excise & Service Tax Appellate Tribunal", "cestat.gov.in", "https://cestat.gov.in/", 0xFF7C3AED, "India", "Tribunal"),
        CourtPortalLink("tr_ngt", "NGT", "National Green Tribunal (NGT)", "greentribunal.gov.in", "https://greentribunal.gov.in/", 0xFF047857, "India", "Tribunal"),
        CourtPortalLink("tr_itat", "ITAT", "Income Tax Appellate Tribunal (ITAT)", "itat.gov.in", "https://itat.gov.in/", 0xFF1D4ED8, "India", "Tribunal"),
        CourtPortalLink("tr_sat", "SAT", "Securities Appellate Tribunal (SAT)", "sat.gov.in", "https://sat.gov.in/", 0xFF9F1239, "India", "Tribunal"),
        CourtPortalLink("tr_aptel", "APTEL", "Appellate Tribunal for Electricity (APTEL)", "aptel.gov.in", "https://aptel.gov.in/", 0xFF0E7490, "India", "Tribunal"),
        CourtPortalLink("tr_tdsat", "TDSAT", "Telecom Disputes Settlement & Appellate Tribunal", "tdsat.gov.in", "https://tdsat.gov.in/", 0xFF1E3A8A, "India", "Tribunal"),
        CourtPortalLink("tr_gstat", "GSTAT", "Goods & Services Tax Appellate Tribunal (GSTAT)", "gstat.gov.in", "https://gstat.gov.in/", 0xFF0F766E, "India", "Tribunal")
    )

    val njdgPortals: List<CourtPortalLink> = listOf(
        CourtPortalLink("njdg_district", "District NJDG", "District Courts NJDG", "njdg.ecourts.gov.in", "https://njdg.ecourts.gov.in/", 0xFF047857, "India", "Judicial Data Grid"),
        CourtPortalLink("njdg_hc", "High Court NJDG", "High Courts NJDG", "hcnjdgnew", "https://njdg.ecourts.gov.in/hcnjdgnew/", 0xFF7C3AED, "India", "Judicial Data Grid"),
        CourtPortalLink("njdg_sc", "Supreme NJDG", "Supreme Court NJDG", "scnjdg", "https://scdg.sci.gov.in/scnjdg/", 0xFF1E3A8A, "India", "Judicial Data Grid")
    )

    val aorResources: List<AcademyResourceLink> = listOf(
        AcademyResourceLink("SCI OFFICIAL", "AOR Exam Circulars", "Supreme Court Advocate-on-Record notices, dates & results.", "https://www.sci.gov.in/", true),
        AcademyResourceLink("SCI RULES", "SC Rules & Practice", "Supreme Court Rules, 2013 & Practice Directions.", "https://www.sci.gov.in/supreme-court-rules/", true),
        AcademyResourceLink("E-FILING", "SC e-Filing Portal", "Official Supreme Court e-Filing & defect curing.", "https://efiling.sci.gov.in/", true),
        AcademyResourceLink("JUDGMENTS", "Supreme Court Reports", "Searchable official SCR leading cases & Constitution Bench.", "https://scr.sci.gov.in/scrsearch/", true),
        AcademyResourceLink("ORDERS", "Daily Orders & Cause List", "Supreme Court cause lists & daily ROP updates.", "https://www.sci.gov.in/daily-order-rop/", true),
        AcademyResourceLink("STATUTES", "India Code Bare Acts", "Central statutes for SLP, Writ & Constitutional Law.", "https://www.indiacode.nic.in/", true),
        AcademyResourceLink("DRAFTING", "SLP & Writ Guide", "eCourts & Constitutional drafting reference.", "https://judgments.ecourts.gov.in/", true),
        AcademyResourceLink("ETHICS", "Advocates Act, 1961", "BCI Standards & AOR Professional Conduct rules.", "https://www.barcouncilofindia.org/info", true)
    )

    val aibeSyllabusBreakdown: List<Pair<String, String>> = listOf(
        "Constitutional Law" to "10 questions",
        "Criminal Procedure / BNSS" to "10 questions",
        "Code of Civil Procedure" to "10 questions",
        "IPC / BNS" to "8 questions",
        "Evidence / BSA" to "8 questions"
    )

    // 17 Free Certificate Courses from VakeelDesk_Free_Legal_Courses_Directory.xlsx
    val freeCourses: List<AcademyCourseEntry> = listOf(
        AcademyCourseEntry(
            id = "VD-001",
            category = "International commercial law",
            title = "Introduction to UNCITRAL",
            provider = "United Nations (UNCITRAL)",
            country = "International",
            portalUrl = "https://uncitral.un.org/en/onlinecourses",
            directUrl = "https://uncitral.un.org/en/onlinecourses",
            duration = "Self-paced online",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Free e-Certificate)",
            isConditional = false,
            statusLabel = "Publish",
            relevance = "Introduction to international trade law and UNCITRAL's work.",
            verificationNote = "Official UNCITRAL portal. Verify individual course availability before enrolment."
        ),
        AcademyCourseEntry(
            id = "VD-002",
            category = "Government contracts / procurement",
            title = "UNCITRAL Texts on Public Procurement and PPPs",
            provider = "United Nations (UNCITRAL)",
            country = "International",
            portalUrl = "https://uncitral.un.org/en/onlinecourses",
            directUrl = "https://uncitral.un.org/en/onlinecourses",
            duration = "Self-paced online",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Free e-Certificate)",
            isConditional = false,
            statusLabel = "Publish",
            relevance = "Global model rules for public procurement, tenders and PPP contracts.",
            verificationNote = "Official UNCITRAL portal listing."
        ),
        AcademyCourseEntry(
            id = "VD-003",
            category = "Insolvency law",
            title = "Introduction to UNCITRAL Insolvency Texts",
            provider = "United Nations (UNCITRAL)",
            country = "International",
            portalUrl = "https://uncitral.un.org/en/onlinecourses",
            directUrl = "https://uncitral.un.org/en/onlinecourses",
            duration = "Self-paced online",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Free e-Certificate)",
            isConditional = false,
            statusLabel = "Publish",
            relevance = "Cross-border insolvency frameworks useful alongside IBC 2016 practice.",
            verificationNote = "Official UNCITRAL portal listing."
        ),
        AcademyCourseEntry(
            id = "VD-004",
            category = "Arbitration",
            title = "International Commercial Arbitration",
            provider = "United Nations (UNCITRAL)",
            country = "International",
            portalUrl = "https://uncitral.un.org/en/onlinecourses",
            directUrl = "https://uncitral.un.org/en/onlinecourses",
            duration = "Self-paced online",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Free e-Certificate)",
            isConditional = false,
            statusLabel = "Publish",
            relevance = "UNCITRAL Model Law principles widely mirrored in India's Arbitration Act.",
            verificationNote = "Official UNCITRAL portal listing."
        ),
        AcademyCourseEntry(
            id = "VD-005",
            category = "Mediation / ADR",
            title = "UNCITRAL Mediation Framework",
            provider = "United Nations (UNCITRAL)",
            country = "International",
            portalUrl = "https://uncitral.un.org/en/onlinecourses",
            directUrl = "https://uncitral.un.org/en/onlinecourses",
            duration = "Self-paced online",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Free e-Certificate)",
            isConditional = false,
            statusLabel = "Publish",
            relevance = "Commercial mediation and Singapore Convention context for ADR counsel.",
            verificationNote = "Official UNCITRAL portal listing."
        ),
        AcademyCourseEntry(
            id = "VD-006",
            category = "International contract law",
            title = "Introduction to CISG",
            provider = "United Nations (UNCITRAL)",
            country = "International",
            portalUrl = "https://uncitral.un.org/en/onlinecourses",
            directUrl = "https://uncitral.un.org/en/onlinecourses",
            duration = "Self-paced online",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Free e-Certificate)",
            isConditional = false,
            statusLabel = "Publish",
            relevance = "UN Convention on Contracts for the International Sale of Goods.",
            verificationNote = "Official UNCITRAL portal listing."
        ),
        AcademyCourseEntry(
            id = "VD-007",
            category = "Banking / secured transactions",
            title = "UNCITRAL Model Law on Secured Transactions",
            provider = "United Nations (UNCITRAL)",
            country = "International",
            portalUrl = "https://uncitral.un.org/en/onlinecourses",
            directUrl = "https://uncitral.un.org/en/onlinecourses",
            duration = "Self-paced online",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Free e-Certificate)",
            isConditional = false,
            statusLabel = "Publish",
            relevance = "Secured credit and collateral frameworks relevant to banking lawyers.",
            verificationNote = "Official UNCITRAL portal listing."
        ),
        AcademyCourseEntry(
            id = "VD-008",
            category = "Cyber / technology law",
            title = "UNCITRAL Electronic Commerce / Digital Trade",
            provider = "United Nations (UNCITRAL)",
            country = "International",
            portalUrl = "https://uncitral.un.org/en/onlinecourses",
            directUrl = "https://uncitral.un.org/en/onlinecourses",
            duration = "Self-paced online",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Free e-Certificate)",
            isConditional = false,
            statusLabel = "Publish",
            relevance = "E-signatures, electronic contracts and digital trade foundations.",
            verificationNote = "Official UNCITRAL portal listing."
        ),
        AcademyCourseEntry(
            id = "VD-009",
            category = "Corporate / MSME law",
            title = "UNCITRAL Texts for the Life Cycle of MSMEs",
            provider = "United Nations (UNCITRAL)",
            country = "International",
            portalUrl = "https://uncitral.un.org/en/onlinecourses",
            directUrl = "https://uncitral.un.org/en/onlinecourses",
            duration = "Self-paced online",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Free e-Certificate)",
            isConditional = false,
            statusLabel = "Publish",
            relevance = "Simplified business registration, credit and MSME dispute resolution.",
            verificationNote = "Official UNCITRAL portal listing."
        ),
        AcademyCourseEntry(
            id = "VD-010",
            category = "AI / technology / judicial ethics",
            title = "AI, Justice and the Rule of Law",
            provider = "University of Oxford / UNESCO",
            country = "International",
            portalUrl = "https://www.unesco.org/en/articles/unesco-and-university-oxford-launch-free-global-course-ai-and-rule-law",
            directUrl = "https://www.sbs.ox.ac.uk/programmes/online-learning/oxford-said-online-partnerships/unesco",
            duration = "~12 guided hrs",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Digital Certificate)",
            isConditional = true,
            statusLabel = "Conditional",
            relevance = "AI evidence, judicial independence, access to justice and tech in courts.",
            verificationNote = "Confirm current enrolment window and free digital certificate terms."
        ),
        AcademyCourseEntry(
            id = "VD-011",
            category = "Human rights / constitutional values",
            title = "An Introduction to Human Rights",
            provider = "Amnesty International Academy",
            country = "International",
            portalUrl = "https://academy.amnesty.org/",
            directUrl = "https://academy.amnesty.org/learn/courses/115/an-introduction-to-human-rights/",
            duration = "~90 minutes",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Completion Credential)",
            isConditional = false,
            statusLabel = "Publish",
            relevance = "Human rights principles, dignity, equality and rights protection.",
            verificationNote = "Recheck course page availability; account may be required."
        ),
        AcademyCourseEntry(
            id = "VD-012",
            category = "Prison law / human rights",
            title = "The Nelson Mandela Rules",
            provider = "UNODC eLearning",
            country = "International",
            portalUrl = "https://www.unodc.org/elearning/en/courses/public.html",
            directUrl = "https://www.unodc.org/elearning/en/courses/public.html",
            duration = "~3.5 hrs (7 modules)",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (80% post-test)",
            isConditional = false,
            statusLabel = "Publish",
            relevance = "Prisoner rights, administration and international minimum standards.",
            verificationNote = "Free UNODC certificate upon passing assessment."
        ),
        AcademyCourseEntry(
            id = "VD-013",
            category = "Criminal law / organised crime",
            title = "Organized Crime",
            provider = "UNODC eLearning",
            country = "International",
            portalUrl = "https://www.unodc.org/elearning/en/courses/public.html",
            directUrl = "https://www.unodc.org/elearning/en/courses/public.html",
            duration = "Self-paced online",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Free e-Certificate)",
            isConditional = false,
            statusLabel = "Publish",
            relevance = "Transnational organised crime concepts useful for criminal law study.",
            verificationNote = "Register on UNODC public eLearning catalogue."
        ),
        AcademyCourseEntry(
            id = "VD-014",
            category = "Anti-corruption / economic offences",
            title = "Introduction to Anti-Corruption",
            provider = "UNODC eLearning",
            country = "International",
            portalUrl = "https://www.unodc.org/elearning/en/courses/public.html",
            directUrl = "https://www.unodc.org/elearning/en/courses/public.html",
            duration = "Self-paced online",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Free e-Certificate)",
            isConditional = false,
            statusLabel = "Publish",
            relevance = "Foundations of anti-corruption law and economic offence compliance.",
            verificationNote = "Register on UNODC public eLearning catalogue."
        ),
        AcademyCourseEntry(
            id = "VD-015",
            category = "Anti-corruption / compliance",
            title = "Advanced Anti-Corruption: Prevention of Corruption",
            provider = "UNODC eLearning",
            country = "International",
            portalUrl = "https://www.unodc.org/elearning/en/courses/public.html",
            directUrl = "https://www.unodc.org/elearning/en/courses/public.html",
            duration = "Self-paced online",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Free e-Certificate)",
            isConditional = false,
            statusLabel = "Publish",
            relevance = "Preventive governance, whistleblower and compliance mechanisms.",
            verificationNote = "Register on UNODC public eLearning catalogue."
        ),
        AcademyCourseEntry(
            id = "VD-016",
            category = "Contract law",
            title = "Contract Law for Beginners",
            provider = "insiderOne University",
            country = "India",
            portalUrl = "https://insiderone.com/",
            directUrl = "https://insiderone.com/",
            duration = "~2.5 hours",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Conditional)",
            isConditional = true,
            statusLabel = "Conditional",
            relevance = "Indian Contract Act concepts: offer, acceptance, consideration, breach and damages.",
            verificationNote = "Recheck direct course URL and current free certificate terms. Not a university/BCI credential."
        ),
        AcademyCourseEntry(
            id = "VD-017",
            category = "Data protection / technology law",
            title = "DPDP Act for Beginners",
            provider = "insiderOne University",
            country = "India",
            portalUrl = "https://insiderone.com/",
            directUrl = "https://insiderone.com/",
            duration = "~2.5 hours",
            learningFee = "₹0 (Free)",
            certificateFee = "₹0 (Conditional)",
            isConditional = true,
            statusLabel = "Conditional",
            relevance = "Digital Personal Data Protection Act, privacy, consent and fiduciary duties.",
            verificationNote = "Recheck direct URL and confirm course reflects current DPDP rules."
        )
    )

    val researchEssentials: List<AcademyResourceLink> = listOf(
        AcademyResourceLink("OFFICIAL", "India Code", "Official central and state legislation repository.", "https://www.indiacode.gov.in/", true),
        AcademyResourceLink("OFFICIAL", "Supreme Court of India – SCR", "Supreme Court Reports and searchable judgments.", "https://scr.sci.gov.in/scrsearch/", true),
        AcademyResourceLink("OFFICIAL", "eCourts Services", "Case status, cause lists, orders and court services.", "https://ecourts.gov.in/", true),
        AcademyResourceLink("OFFICIAL", "eCourts Judgment Search", "Search judgments by metadata and keywords.", "https://judgments.ecourts.gov.in/", true),
        AcademyResourceLink("OFFICIAL", "NALSA Legal Aid", "Legal aid, Lok Adalat, mediation and legal awareness.", "https://nalsa.gov.in/", true)
    )

    val excludedOrConditionalPlatforms: List<ExcludedPlatformEntry> = listOf(
        ExcludedPlatformEntry("SWAYAM law courses", "Free learning; certificate exam generally paid", "Excluded from ₹0 certificate list", "https://swayam.gov.in/"),
        ExcludedPlatformEntry("NPTEL law-related courses", "Free learning; paid proctored certificate exam", "Excluded from ₹0 certificate list", "https://nptel.ac.in/"),
        ExcludedPlatformEntry("Coursera audit courses", "Audit free; certificate usually paid unless sponsored", "Verify before listing", "https://www.coursera.org/"),
        ExcludedPlatformEntry("Council of Europe HELP", "Statement of Accomplishment conditions vary", "Listed separately as learning", "https://help.elearning.ext.coe.int/")
    )

    // AIBE Academy links from VakeelDesk_AIBE_Academy_Demo.html
    val aibeResources: List<AcademyResourceLink> = listOf(
        AcademyResourceLink("OFFICIAL", "AIBE Official Portal", "Notifications, registration, admit card, results and exam updates.", "https://www.allindiabarexamination.com/", true),
        AcademyResourceLink("OFFICIAL", "Bar Council of India", "BCI notices and official AIBE information.", "https://www.barcouncilofindia.org/info", true),
        AcademyResourceLink("OFFICIAL PDF", "AIBE XXII Syllabus", "Verify latest syllabus and exam applicability on the official portal.", "https://www.allindiabarexamination.com/img/SyllabusAIBE-XXIIExam.pdf", true),
        AcademyResourceLink("REFERENCE", "AIBE XXI & Previous Papers", "Year-wise question paper collection; availability varies by set.", "https://alucorner.in/aibe", false),
        AcademyResourceLink("OFFICIAL", "India Code", "Central and state legislation database (Bare Acts).", "https://www.indiacode.nic.in/", true),
        AcademyResourceLink("GOVERNMENT", "New Criminal Laws – NCRB", "BNS, BNSS, BSA sections and corresponding tables.", "https://cytrain.ncrb.gov.in/staticpage/web_pages/Index.html", true),
        AcademyResourceLink("OFFICIAL PDF", "Advocates Act, 1961", "Official India Code PDF copy of the Act.", "https://upload.indiacode.nic.in/showfile?actid=AC_CEN_3_46_00001_196125_1517807320172&filename=a1961-25.pdf&type=actfile", true),
        AcademyResourceLink("FREE PRACTICE", "Bare Acts Online", "Third-party AIBE practice portal. Confirm current terms.", "https://bareactsonline.com/", false),
        AcademyResourceLink("VIDEO SEARCH", "Hindi & English Lectures", "Find subject-wise AIBE lectures and PYQ discussions on YouTube.", "https://www.youtube.com/results?search_query=AIBE+subject+wise+lectures+Hindi+English", false),
        AcademyResourceLink("VIDEO COURSE", "PW AIBE Free Batch", "Check batch availability, login requirements and validity.", "https://www.pw.live/judiciary/batches/aibe-21-free-batch-340958", false)
    )

    // 5-question AIBE Interactive MCQ Quiz from VakeelDesk_AIBE_Academy_Demo.html
    val aibeQuizQuestions: List<AibeQuizQuestion> = listOf(
        AibeQuizQuestion(
            id = 1,
            questionEn = "Which Article of the Constitution guarantees equality before law?",
            questionHi = "संविधान का कौन सा अनुच्छेद कानून के समक्ष समानता की गारंटी देता है?",
            options = listOf("Article 12", "Article 14", "Article 19", "Article 21"),
            correctIndex = 1,
            explanation = "Article 14 guarantees equality before the law and equal protection of the laws."
        ),
        AibeQuizQuestion(
            id = 2,
            questionEn = "The Advocates Act was enacted in which year?",
            questionHi = "अधिवक्ता अधिनियम (Advocates Act) किस वर्ष लागू हुआ था?",
            options = listOf("1950", "1956", "1961", "1973"),
            correctIndex = 2,
            explanation = "The Advocates Act, 1961 regulates the legal profession and Bar Councils in India."
        ),
        AibeQuizQuestion(
            id = 3,
            questionEn = "Which statute replaced the Indian Evidence Act, 1872?",
            questionHi = "भारतीय साक्ष्य अधिनियम, 1872 का स्थान किस नए कानून ने लिया है?",
            options = listOf("BNS, 2023", "BNSS, 2023", "BSA, 2023", "CPC, 1908"),
            correctIndex = 2,
            explanation = "The Bharatiya Sakshya Adhiniyam (BSA), 2023 replaced the Indian Evidence Act, 1872."
        ),
        AibeQuizQuestion(
            id = 4,
            questionEn = "Which Article deals with constitutional remedies?",
            questionHi = "संवैधानिक उपचारों का अधिकार किस अनुच्छेद में दिया गया है?",
            options = listOf("Article 14", "Article 19", "Article 21", "Article 32"),
            correctIndex = 3,
            explanation = "Article 32 provides the right to move the Supreme Court for enforcement of Fundamental Rights."
        ),
        AibeQuizQuestion(
            id = 5,
            questionEn = "Professional misconduct by advocates is addressed under which framework?",
            questionHi = "वकीलों के व्यावसायिक कदाचार (Professional Misconduct) पर किस कानून के तहत कार्रवाई होती है?",
            options = listOf("Advocates Act & BCI Rules", "Transfer of Property Act", "Companies Act only", "Evidence Act only"),
            correctIndex = 0,
            explanation = "The Advocates Act, 1961 and Bar Council of India Rules govern professional conduct and discipline."
        )
    )

    val juniorAdvocateTracks: List<JuniorAdvocateTrack> = listOf(
        JuniorAdvocateTrack("PRACTICE", "Court filing basics", "Cause title, index, pagination, annexures, affidavits and filing checklists."),
        JuniorAdvocateTrack("DRAFTING", "Legal drafting fundamentals", "Notices, applications, replies, vakalatnama basics and drafting structure."),
        JuniorAdvocateTrack("PROCEDURE", "Case lifecycle", "From client conference and limitation check to filing, hearings and orders."),
        JuniorAdvocateTrack("ETHICS", "Professional conduct", "Advocates Act, BCI Rules, confidentiality, conflicts and client communication."),
        JuniorAdvocateTrack("RESEARCH", "Legal research skills", "Finding statutes, amendments, judgments and checking whether a decision is current."),
        JuniorAdvocateTrack("CAREER", "Starting legal practice", "Court observation, mentorship, professional profile and practice organisation.")
    )

    // 24 Pan-India Free Judiciary Resources from VakeelDesk_Pan_India_Free_Judiciary_Resources.xlsx
    val judiciaryResources: List<JudiciaryResourceEntry> = listOf(
        JudiciaryResourceEntry("J-01", "Bare Acts & Legislation", "India Code", "Central and State legislation", "All India", "English", "https://www.indiacode.nic.in/", "Government", "No (public)", "Free public access", "Active"),
        JudiciaryResourceEntry("J-02", "Bare Acts & Legislation", "Legislative Department", "Constitution, amendments and legislative publications", "All India", "English/Hindi", "https://legislative.gov.in/", "Government", "No (public)", "Official government source", "Active"),
        JudiciaryResourceEntry("J-03", "Bare Acts & Legislation", "e-Gazette of India", "Official Gazette notifications", "All India", "English/Hindi", "https://egazette.gov.in/", "Government", "No (public)", "Official notifications; public access", "Active"),
        JudiciaryResourceEntry("J-04", "Bare Acts & Legislation", "NCRB", "Criminal law resources and official publications", "All India", "English", "https://www.ncrb.gov.in/", "Government", "No (public)", "Official publications", "Active"),
        JudiciaryResourceEntry("J-05", "Bare Acts & Legislation", "Indian Kanoon", "Searchable judgments and legislation", "All India", "English", "https://indiankanoon.org/", "Independent", "No (public)", "Free search/access", "Active"),
        JudiciaryResourceEntry("J-06", "Bare Acts & Legislation", "eCourts India Code", "Section-wise legislation reader", "All India", "English", "https://indiacode.ecourtsindia.com/", "Independent", "No (public)", "Verify URL before publishing", "Verify"),
        JudiciaryResourceEntry("J-07", "Judgments & Case Law", "Supreme Court of India", "Judgments, orders and cause lists", "All India", "English", "https://www.sci.gov.in/", "Judiciary", "No (public)", "Official Supreme Court portal", "Active"),
        JudiciaryResourceEntry("J-08", "Judgments & Case Law", "Supreme Court Reports (SCR)", "Reported Supreme Court judgments", "All India", "English", "https://scr.sci.gov.in/scrsearch/", "Judiciary", "No (public)", "Official searchable reports portal", "Active"),
        JudiciaryResourceEntry("J-09", "Judgments & Case Law", "eCourts Judgments", "Judgments search portal", "All India", "English", "https://judgments.ecourts.gov.in/", "Judiciary", "No (public)", "Official eCourts portal", "Active"),
        JudiciaryResourceEntry("J-10", "Legal Research", "Shodhganga", "Indian theses and dissertations including law research", "All India", "English/Indian", "https://shodhganga.inflibnet.ac.in/", "Academic", "No (public)", "Full-text varies by thesis", "Active"),
        JudiciaryResourceEntry("J-11", "Legal Research", "PRS Legislative Research", "Bills, Acts, policy and legislative analysis", "All India", "English", "https://prsindia.org/", "Non-profit", "No (public)", "Free public research material", "Active"),
        JudiciaryResourceEntry("J-12", "Legal Current Affairs", "Press Information Bureau", "Government press releases and updates", "All India", "English/Hindi", "https://pib.gov.in/", "Government", "No (public)", "Official updates", "Active"),
        JudiciaryResourceEntry("J-13", "Legal Current Affairs", "Sansad (Parliament)", "Parliament proceedings, bills and information", "All India", "English/Hindi", "https://sansad.in/", "Government", "No (public)", "Official parliamentary portal", "Active"),
        JudiciaryResourceEntry("J-14", "Legal Current Affairs", "RBI", "Acts, regulations, notifications and reports", "All India", "English", "https://www.rbi.org.in/", "Regulator", "No (public)", "Official regulatory materials", "Active"),
        JudiciaryResourceEntry("J-15", "Legal Current Affairs", "Election Commission of India", "Election laws, rules and official updates", "All India", "English/Hindi", "https://www.eci.gov.in/", "Constitutional", "No (public)", "Official public resources", "Active"),
        JudiciaryResourceEntry("J-16", "Online Courses & Material", "e-PG Pathshala", "University-level e-content including law subjects", "All India", "English", "https://epgp.inflibnet.ac.in/", "Government", "No (public)", "Free learning content", "Active"),
        JudiciaryResourceEntry("J-17", "Online Courses & Material", "SWAYAM", "Online courses including law-related courses", "All India", "English/Hindi", "https://swayam.gov.in/", "Government", "No for learning", "Optional certificate exam may be paid", "Active"),
        JudiciaryResourceEntry("J-18", "Online Courses & Material", "IGNOU eGyanKosh", "Open learning materials including law content", "All India", "English/Hindi", "https://egyankosh.ac.in/", "Public Univ.", "No (public)", "Free repository", "Active"),
        JudiciaryResourceEntry("J-19", "Online Courses & Material", "National Digital Library (NDLI)", "Academic learning resources", "All India", "Multiple", "https://ndl.iitkgp.ac.in/", "Government", "Some items", "Free access to many resources", "Review"),
        JudiciaryResourceEntry("J-20", "Video Lectures", "CEC-UGC", "Educational video lectures", "All India", "English/Hindi", "https://www.youtube.com/@CEC-UGC", "Academic", "No (public)", "Free public YouTube lectures", "Active"),
        JudiciaryResourceEntry("J-21", "Previous Papers", "UPPSC Previous Question Papers", "Official UPPSC previous papers", "Uttar Pradesh", "English/Hindi", "https://uppsc.up.nic.in/OuterPages/PreQuesPapers.aspx?ID=PrevQues", "Govt/PSC", "No (public)", "Official PSC page", "Verify"),
        JudiciaryResourceEntry("J-22", "Previous Papers", "Doon Law Mentor", "Judiciary and allied law exam previous papers", "Multi-state", "English", "https://doonlawmentor.com/previous-year-question-papers", "Independent", "No (public)", "Use individually free papers", "Review"),
        JudiciaryResourceEntry("J-23", "Previous Papers", "APS Judiciary", "Judiciary preparation and paper resources", "Multi-state", "English/Hindi", "https://apsjudiciary.com/", "Independent", "May vary", "Check each item before use", "Review"),
        JudiciaryResourceEntry("J-24", "Judiciary Preparation", "Nyaya Pathshala", "Free lectures, Bare Acts and practice resources", "All India", "English/Hindi", "https://nyayapathshala.co.in/students/", "Independent", "May vary", "Exclude paid/gated items", "Review")
    )
}
