package com.example.data

data class FirStatePortal(
    val stateUt: String,
    val type: String,
    val portalUrl: String,
    val secondaryUrl: String? = null,
    val secondaryLabel: String? = null,
    val directFirUrl: String? = null,
    val directFirLabel: String? = null,
    val note: String? = null
)

data class FirDirectLink(
    val stateUt: String,
    val label: String,
    val url: String,
    val confirmation: String,
    val note: String
)

data class NationalLegalServiceLink(
    val title: String,
    val category: String,
    val authority: String,
    val url: String,
    val description: String,
    val eligibility: String,
    val feeNote: String,
    val integrationType: String,
    val note: String = ""
) {
    val isPhoneLink: Boolean
        get() = url.startsWith("tel:")
}

object PublicDirectoriesData {

    const val MASTER_DIGITAL_POLICE_URL = "https://digitalpolice.gov.in/DigitalPolice/portal"
    const val PIB_FIR_SOURCE_URL = "https://www.pib.gov.in/PressReleasePage.aspx?PRID=1945048&lang=2&reg=3"

    const val FIR_LEGAL_NOTICE =
        "There is no single all-India website to download every FIR or Zero FIR. Open the State/UT portal where the FIR was registered. Under BNSS Section 173(2), the informant or victim is entitled to a free copy; sensitive cases are excluded from public view."

    val firDirectLinks: List<FirDirectLink> = listOf(
        FirDirectLink(
            stateUt = "Delhi",
            label = "Delhi Police FIR Search",
            url = "https://cctns.delhipolice.gov.in/citizen/firSearch.htm",
            confirmation = "Direct FIR search page",
            note = "Public availability subject to portal rules and sensitive-case exclusions."
        ),
        FirDirectLink(
            stateUt = "Haryana",
            label = "Haryana Police Citizen Portal - View FIR",
            url = "https://haryanapolice.gov.in/login/ViewFIR/ViewFIR/ViewFIR/ViewFIR/Citizen%20Services/Citizen_login",
            confirmation = "ViewFIR login route",
            note = "Portal may require citizen login / OTP."
        ),
        FirDirectLink(
            stateUt = "Uttar Pradesh",
            label = "UP Police - Official View FIR Entry",
            url = "https://uppolice.gov.in/",
            confirmation = "Official View FIR entry",
            note = "Use 'View FIR / CCTNS Portal' link on the site; record availability varies."
        ),
        FirDirectLink(
            stateUt = "Uttar Pradesh",
            label = "UP CCTNS Citizen Portal",
            url = "https://cctnsup.gov.in/",
            confirmation = "MHA/NCRB linked citizen portal",
            note = "Navigate to FIR search/view; record-level availability varies."
        ),
        FirDirectLink(
            stateUt = "Bihar",
            label = "Bihar Police Official Portal",
            url = "https://police.bihar.gov.in/",
            confirmation = "Official state police portal",
            note = "Navigate to citizen services / FIR services."
        ),
        FirDirectLink(
            stateUt = "Chhattisgarh",
            label = "Chhattisgarh Police Citizen Portal",
            url = "https://citizenportal.cgpolice.gov.in/",
            confirmation = "Official citizen portal",
            note = "FIR-related citizen services may be available inside portal menu."
        ),
        FirDirectLink(
            stateUt = "Tamil Nadu",
            label = "Tamil Nadu Police e-Services",
            url = "https://eservices.tnpolice.gov.in/",
            confirmation = "Official police e-services portal",
            note = "Use View FIR service where available."
        ),
        FirDirectLink(
            stateUt = "West Bengal",
            label = "West Bengal CID FIR Records",
            url = "https://cid.wb.gov.in/cid_records/firupload",
            confirmation = "CID FIR records/search page",
            note = "Limited CID records/coverage; not a universal WB FIR search."
        )
    )

    val allStateUtFirPortals: List<FirStatePortal> = listOf(
        FirStatePortal("Andhra Pradesh", "State", "https://citizen.appolice.gov.in/"),
        FirStatePortal("Arunachal Pradesh", "State", "https://www.arunpol.gov.in/"),
        FirStatePortal("Assam", "State", "https://assampolice.assam.gov.in/"),
        FirStatePortal(
            stateUt = "Bihar",
            type = "State",
            portalUrl = "https://police.bihar.gov.in/",
            note = "Navigate to Citizen Services > FIR Services."
        ),
        FirStatePortal("Chhattisgarh", "State", "https://citizenportal.cgpolice.gov.in/"),
        FirStatePortal("Goa", "State", "https://www.goapolice.gov.in/"),
        FirStatePortal("Gujarat", "State", "https://gujhome.gujarat.gov.in/"),
        FirStatePortal(
            stateUt = "Haryana",
            type = "State",
            portalUrl = "https://haryanapoliceonline.gov.in/",
            directFirUrl = "https://haryanapolice.gov.in/login/ViewFIR/ViewFIR/ViewFIR/ViewFIR/Citizen%20Services/Citizen_login",
            directFirLabel = "View FIR Login"
        ),
        FirStatePortal("Himachal Pradesh", "State", "https://citizenportal.hppolice.gov.in/"),
        FirStatePortal("Jharkhand", "State", "https://citizen.jhpolice.gov.in/"),
        FirStatePortal("Karnataka", "State", "https://policeseva.ksp.gov.in/"),
        FirStatePortal("Kerala", "State", "https://thuna.keralapolice.gov.in/"),
        FirStatePortal("Madhya Pradesh", "State", "https://citizen.mppolice.gov.in/"),
        FirStatePortal("Maharashtra", "State", "https://citizen.mahapolice.gov.in/"),
        FirStatePortal("Manipur", "State", "https://mnpcitizenportal.gov.in/"),
        FirStatePortal("Meghalaya", "State", "https://citizen.megpolice.gov.in/"),
        FirStatePortal("Mizoram", "State", "https://cctns.mizoram.gov.in/"),
        FirStatePortal("Nagaland", "State", "https://cp.police.nagaland.gov.in/"),
        FirStatePortal("Odisha", "State", "https://citizenportal-op.gov.in/"),
        FirStatePortal("Punjab", "State", "https://ppsaanjh.in/"),
        FirStatePortal("Rajasthan", "State", "https://police.rajasthan.gov.in/"),
        FirStatePortal("Sikkim", "State", "https://citizen.sikkimpolice.nic.in/"),
        FirStatePortal(
            stateUt = "Tamil Nadu",
            type = "State",
            portalUrl = "https://eservices.tnpolice.gov.in/",
            note = "Use View FIR service where available."
        ),
        FirStatePortal("Telangana", "State", "https://www.tspolice.gov.in/"),
        FirStatePortal("Tripura", "State", "https://citizenportal.tripurapolice.nic.in/"),
        FirStatePortal(
            stateUt = "Uttar Pradesh",
            type = "State",
            portalUrl = "https://cctnsup.gov.in/",
            secondaryUrl = "https://uppolice.gov.in/",
            secondaryLabel = "UP Police Site",
            directFirUrl = "https://cctnsup.gov.in/",
            directFirLabel = "CCTNS FIR Portal"
        ),
        FirStatePortal("Uttarakhand", "State", "https://policecitizenportal.uk.gov.in/"),
        FirStatePortal(
            stateUt = "West Bengal",
            type = "State",
            portalUrl = "https://policesohaiyota.wbpolice.gov.in/",
            directFirUrl = "https://cid.wb.gov.in/cid_records/firupload",
            directFirLabel = "CID FIR Records",
            note = "CID records cover limited units only."
        ),
        FirStatePortal("Andaman & Nicobar Islands", "UT", "https://citizen.andaman.gov.in/"),
        FirStatePortal("Chandigarh", "UT", "https://citizenportal.chandigarhpolice.gov.in/"),
        FirStatePortal(
            stateUt = "Dadra & Nagar Haveli and Daman & Diu",
            type = "UT",
            portalUrl = "https://citizen.dnhpolice.gov.in/",
            secondaryUrl = "https://citizen.ddpolice.gov.in/",
            secondaryLabel = "Daman & Diu Portal",
            note = "Combined UT with separate citizen portals for DNH and DD."
        ),
        FirStatePortal(
            stateUt = "Delhi",
            type = "UT",
            portalUrl = "https://delhipolice.nic.in/",
            directFirUrl = "https://cctns.delhipolice.gov.in/citizen/firSearch.htm",
            directFirLabel = "Direct FIR Search"
        ),
        FirStatePortal("Jammu & Kashmir", "UT", "https://www.jkpoliceeservices.gov.in/"),
        FirStatePortal(
            stateUt = "Ladakh",
            type = "UT",
            portalUrl = "https://police.ladakh.gov.in/",
            note = "Not listed separately in MHA/NCRB directory; confirm FIR-copy route with Ladakh Police."
        ),
        FirStatePortal("Lakshadweep", "UT", "https://citizen.lakshadweeppolice.gov.in/"),
        FirStatePortal("Puducherry", "UT", "https://www.citizenportal.police.py.gov.in/")
    )

    val nationalLegalServiceCategories: List<String> = listOf(
        "All",
        "Free Legal Aid",
        "Court Services",
        "Police & FIR",
        "Cyber & Emergency",
        "Rights & Consumer",
        "Citizen Services",
        "Govt Directory"
    )

    val nationalLegalServices: List<NationalLegalServiceLink> = listOf(
        // Free Legal Aid
        NationalLegalServiceLink(
            title = "Tele-Law",
            category = "Free Legal Aid",
            authority = "Department of Justice / CSC",
            url = "https://www.tele-law.in/",
            description = "Pre-litigation legal advice through panel lawyers via video/phone with CSC support.",
            eligibility = "Eligible citizens",
            feeNote = "Free scheme service",
            integrationType = "External portal",
            note = "Check current registration and service process."
        ),
        NationalLegalServiceLink(
            title = "Tele-Law FAQs",
            category = "Free Legal Aid",
            authority = "Tele-Law",
            url = "https://www.tele-law.in/faq.html",
            description = "Frequently asked questions about the Tele-Law scheme and access process.",
            eligibility = "Citizens / CSC users",
            feeNote = "Free information",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "Tele-Law Overview",
            category = "Free Legal Aid",
            authority = "Tele-Law",
            url = "https://www.tele-law.in/overview-of-tele-law.html",
            description = "Overview of Tele-Law objectives, delivery model and services.",
            eligibility = "Citizens / stakeholders",
            feeNote = "Free information",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "Tele-Law Contact",
            category = "Free Legal Aid",
            authority = "Tele-Law",
            url = "https://www.tele-law.in/contact.html",
            description = "Contact details and grievance-related information for Tele-Law support.",
            eligibility = "Users needing support",
            feeNote = "Free information",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "Tele-Law CSC / VLE Details",
            category = "Free Legal Aid",
            authority = "Tele-Law",
            url = "https://www.tele-law.in/tele-law-details-of-cscvle.html",
            description = "Information for CSC/VLE participation and legal advice delivery.",
            eligibility = "CSC / VLE stakeholders",
            feeNote = "Free information",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "Nyaya Bandhu (Pro Bono Legal Services)",
            category = "Free Legal Aid",
            authority = "Department of Justice",
            url = "https://probono-doj.in/",
            description = "Connects eligible persons with volunteer pro bono advocates.",
            eligibility = "Eligible applicants",
            feeNote = "Free / pro bono",
            integrationType = "External portal",
            note = "Subject to programme eligibility & onboarding rules."
        ),
        NationalLegalServiceLink(
            title = "NALSA (National Legal Services Authority)",
            category = "Free Legal Aid",
            authority = "NALSA",
            url = "https://nalsa.gov.in/",
            description = "Free legal aid schemes, authority info and state authority directory.",
            eligibility = "Eligible under LSA Act",
            feeNote = "Free legal aid",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "NALSA Legal Services Management System",
            category = "Free Legal Aid",
            authority = "NALSA",
            url = "https://scourtapp.nic.in/LSMS_New/",
            description = "Online legal services application and management entry point.",
            eligibility = "Legal aid applicants",
            feeNote = "Free legal aid",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "NALSA Helpline 15100",
            category = "Free Legal Aid",
            authority = "NALSA",
            url = "tel:15100",
            description = "National free legal aid helpline contact route.",
            eligibility = "All citizens",
            feeNote = "Helpline",
            integrationType = "Phone link"
        ),
        NationalLegalServiceLink(
            title = "Tele-Law Helpline 14454",
            category = "Free Legal Aid",
            authority = "Tele-Law",
            url = "tel:14454",
            description = "Tele-Law scheme pre-litigation legal assistance helpline.",
            eligibility = "Tele-Law users",
            feeNote = "Helpline",
            integrationType = "Phone link"
        ),
        NationalLegalServiceLink(
            title = "State Legal Services Authorities",
            category = "Free Legal Aid",
            authority = "NALSA",
            url = "https://nalsa.gov.in/",
            description = "Gateway to State Legal Services Authorities (SLSA) & legal aid resources.",
            eligibility = "Eligible applicants",
            feeNote = "Free legal aid",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "Lok Adalat",
            category = "Free Legal Aid",
            authority = "NALSA",
            url = "https://nalsa.gov.in/lok-adalats/",
            description = "Information about Lok Adalats and amicable settlement of eligible disputes.",
            eligibility = "Parties to eligible disputes",
            feeNote = "Generally no court fee",
            integrationType = "External portal"
        ),

        // Court Services
        NationalLegalServiceLink(
            title = "eCourts Services",
            category = "Court Services",
            authority = "eCommittee / Supreme Court",
            url = "https://ecourts.gov.in/",
            description = "National eCourts portal and gateway for Indian court services.",
            eligibility = "Litigants, advocates & public",
            feeNote = "Free access",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "eCourts Case Status",
            category = "Court Services",
            authority = "eCourts",
            url = "https://services.ecourts.gov.in/",
            description = "Search case status by CNR, case number, party or advocate name.",
            eligibility = "Litigants / advocates / public",
            feeNote = "Free access",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "eCourts Judgments",
            category = "Court Services",
            authority = "eCourts",
            url = "https://judgments.ecourts.gov.in/",
            description = "Search and read High Court & District Court judgments.",
            eligibility = "Advocates, students & public",
            feeNote = "Free access",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "eCourts Cause Lists",
            category = "Court Services",
            authority = "eCourts",
            url = "https://ecourts.gov.in/ecourts_home/",
            description = "Entry point for daily court cause-list information and court links.",
            eligibility = "Advocates / litigants",
            feeNote = "Free access",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "e-Filing Portal",
            category = "Court Services",
            authority = "eCommittee / Supreme Court",
            url = "https://efiling.ecourts.gov.in/",
            description = "Electronic filing portal for supported courts and case types.",
            eligibility = "Registered advocates / litigants",
            feeNote = "Portal-specific",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "Supreme Court of India",
            category = "Court Services",
            authority = "Supreme Court of India",
            url = "https://www.sci.gov.in/",
            description = "Official Supreme Court website, notices, services & info.",
            eligibility = "Advocates / litigants / public",
            feeNote = "Free access",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "Supreme Court Case Status",
            category = "Court Services",
            authority = "Supreme Court of India",
            url = "https://www.sci.gov.in/case-status-case-no/",
            description = "Case-status search entry point for Supreme Court matters.",
            eligibility = "Advocates / litigants / public",
            feeNote = "Free access",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "Supreme Court Judgments",
            category = "Court Services",
            authority = "Supreme Court of India",
            url = "https://www.sci.gov.in/judgements/",
            description = "Official Supreme Court judgments and orders access page.",
            eligibility = "Advocates, students & public",
            feeNote = "Free access",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "National Judicial Data Grid (NJDG)",
            category = "Court Services",
            authority = "eCommittee / DoJ",
            url = "https://njdg.ecourts.gov.in/",
            description = "Aggregated judicial pendency and disposal data dashboards.",
            eligibility = "Public / researchers / advocates",
            feeNote = "Free access",
            integrationType = "External portal"
        ),

        // Police & FIR
        NationalLegalServiceLink(
            title = "Digital Police Portal",
            category = "Police & FIR",
            authority = "NCRB / MHA",
            url = "https://digitalpolice.gov.in/DigitalPolice/portal",
            description = "Central directory for all State/UT police citizen portals & services.",
            eligibility = "Citizens",
            feeNote = "Free access",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "Delhi Police FIR Search",
            category = "Police & FIR",
            authority = "Delhi Police",
            url = "https://cctns.delhipolice.gov.in/citizen/firSearch.htm",
            description = "Search publicly accessible Delhi Police FIR records.",
            eligibility = "Citizens",
            feeNote = "Free access",
            integrationType = "External portal",
            note = "Sensitive-case exclusions apply."
        ),
        NationalLegalServiceLink(
            title = "Uttar Pradesh Police",
            category = "Police & FIR",
            authority = "UP Police",
            url = "https://uppolice.gov.in/",
            description = "Official UP Police site for View FIR / e-FIR citizen services.",
            eligibility = "UP citizens",
            feeNote = "Free access",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "Bihar Police",
            category = "Police & FIR",
            authority = "Bihar Police",
            url = "https://police.bihar.gov.in/",
            description = "Official Bihar Police website and citizen-service entry point.",
            eligibility = "Bihar citizens",
            feeNote = "Free access",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "Chhattisgarh Police Citizen Portal",
            category = "Police & FIR",
            authority = "Chhattisgarh Police",
            url = "https://citizen.cgpolice.gov.in/",
            description = "Citizen portal with FIR-related services subject to portal rules.",
            eligibility = "Chhattisgarh citizens",
            feeNote = "Free access",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "Tamil Nadu Police e-Services",
            category = "Police & FIR",
            authority = "Tamil Nadu Police",
            url = "https://eservices.tnpolice.gov.in/",
            description = "TN Police e-services portal including View FIR where available.",
            eligibility = "Tamil Nadu citizens",
            feeNote = "Free access",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "West Bengal CID FIR Records",
            category = "Police & FIR",
            authority = "West Bengal CID",
            url = "https://cid.wb.gov.in/cid_records/firupload",
            description = "CID FIR records/search page (limited unit coverage).",
            eligibility = "Users seeking CID records",
            feeNote = "Free access",
            integrationType = "External portal"
        ),

        // Cyber & Emergency
        NationalLegalServiceLink(
            title = "National Cyber Crime Reporting Portal",
            category = "Cyber & Emergency",
            authority = "Ministry of Home Affairs",
            url = "https://cybercrime.gov.in/",
            description = "Report cybercrime online and track complaint status.",
            eligibility = "Victims / complainants",
            feeNote = "Free complaint filing",
            integrationType = "External portal",
            note = "For financial cyber fraud, call 1930 promptly."
        ),
        NationalLegalServiceLink(
            title = "Cyber Crime Helpline 1930",
            category = "Cyber & Emergency",
            authority = "I4C / MHA",
            url = "tel:1930",
            description = "Rapid helpline for reporting financial cyber fraud.",
            eligibility = "Cyber fraud victims",
            feeNote = "Helpline",
            integrationType = "Phone link"
        ),
        NationalLegalServiceLink(
            title = "Emergency Response Support (112)",
            category = "Cyber & Emergency",
            authority = "MHA / States",
            url = "https://112.gov.in/",
            description = "Pan-India emergency response access & portal information.",
            eligibility = "Emergency situations",
            feeNote = "Emergency service",
            integrationType = "External portal"
        ),

        // Rights & Consumer
        NationalLegalServiceLink(
            title = "National Commission for Women (NCW)",
            category = "Rights & Consumer",
            authority = "NCW",
            url = "https://www.ncw.gov.in/",
            description = "Women's rights information and complaint-related services.",
            eligibility = "Women seeking support",
            feeNote = "Free public service",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "National Human Rights Commission (NHRC)",
            category = "Rights & Consumer",
            authority = "NHRC India",
            url = "https://nhrc.nic.in/",
            description = "Human-rights info and online complaint mechanism.",
            eligibility = "Alleged rights violations",
            feeNote = "Free public service",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "Child Rights Commission (NCPCR)",
            category = "Rights & Consumer",
            authority = "NCPCR",
            url = "https://ncpcr.gov.in/",
            description = "Child rights protection and complaint-related resources.",
            eligibility = "Children & guardians",
            feeNote = "Free public service",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "National Consumer Helpline",
            category = "Rights & Consumer",
            authority = "Dept. of Consumer Affairs",
            url = "https://consumerhelpline.gov.in/",
            description = "Consumer grievance registration and tracking portal.",
            eligibility = "Consumers",
            feeNote = "Free grievance support",
            integrationType = "External portal"
        ),

        // Citizen Services
        NationalLegalServiceLink(
            title = "CPGRAMS Public Grievance Portal",
            category = "Citizen Services",
            authority = "DARPG / Govt of India",
            url = "https://pgportal.gov.in/",
            description = "Submit and track grievances against government departments.",
            eligibility = "Citizens",
            feeNote = "Free",
            integrationType = "External portal",
            note = "Not for private disputes or court appeals."
        ),
        NationalLegalServiceLink(
            title = "RTI Online",
            category = "Citizen Services",
            authority = "DoPT / Govt of India",
            url = "https://rtionline.gov.in/",
            description = "File RTI applications & first appeals for Central Govt authorities.",
            eligibility = "Citizens",
            feeNote = "Govt prescribed fee",
            integrationType = "External portal",
            note = "State RTI applications use separate state portals."
        ),
        NationalLegalServiceLink(
            title = "National Portal of India - Services",
            category = "Citizen Services",
            authority = "Government of India",
            url = "https://services.india.gov.in/",
            description = "Directory of government services across categories & states.",
            eligibility = "General public",
            feeNote = "Varies by service",
            integrationType = "External directory"
        ),

        // Govt Directory & Legal Awareness
        NationalLegalServiceLink(
            title = "Legal Literacy & Awareness Programme",
            category = "Govt Directory",
            authority = "Department of Justice",
            url = "https://doj.gov.in/legal-literacy-and-legal-awareness-programmeme-lllp/",
            description = "Government legal literacy & legal awareness programme info.",
            eligibility = "Citizens & educators",
            feeNote = "Free information",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "Department of Justice (DoJ)",
            category = "Govt Directory",
            authority = "Ministry of Law & Justice",
            url = "https://doj.gov.in/",
            description = "Policies, judiciary initiatives and official government notices.",
            eligibility = "General public / advocates",
            feeNote = "Free information",
            integrationType = "External portal"
        ),
        NationalLegalServiceLink(
            title = "Ministry of Law & Justice",
            category = "Govt Directory",
            authority = "Government of India",
            url = "https://lawmin.gov.in/",
            description = "Ministry info, departments, legislation resources and notices.",
            eligibility = "General public / advocates",
            feeNote = "Free information",
            integrationType = "External portal"
        )
    )
}
