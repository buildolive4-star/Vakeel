package com.example.data

enum class PropertyPortalCategory(
    val title: String,
    val shortTitle: String,
    val badgeLabel: String
) {
    NATIONAL(
        title = "National & Court Portals",
        shortTitle = "National",
        badgeLabel = "CENTRAL"
    ),
    STATE_LAND_RECORDS(
        title = "State / UT Land Records (RoR)",
        shortTitle = "Land Records",
        badgeLabel = "LAND RoR"
    ),
    REGISTRATION(
        title = "Property Registration Portals",
        shortTitle = "Registration",
        badgeLabel = "REGISTRY"
    ),
    RERA(
        title = "State RERA Portals",
        shortTitle = "RERA",
        badgeLabel = "RERA"
    )
}

data class PanIndiaPropertyPortal(
    val id: String,
    val category: PropertyPortalCategory,
    val title: String,
    val subtitle: String,
    val subCategory: String,
    val url: String,
    val coverage: String
) {
    val displayDomain: String
        get() = url
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}

data class PropertyDirectoryGuidanceItem(
    val title: String,
    val detail: String,
    val url: String? = null
)

object PanIndiaPropertyDirectoryData {

    val nationalPortals: List<PanIndiaPropertyPortal> = listOf(
        PanIndiaPropertyPortal(
            id = "nat_dilrmp",
            category = PropertyPortalCategory.NATIONAL,
            title = "DILRMP National Dashboard",
            subtitle = "Land records digitisation dashboard",
            subCategory = "Land Records",
            url = "https://dilrmp.gov.in/dashboard",
            coverage = "Central"
        ),
        PanIndiaPropertyPortal(
            id = "nat_loksabha_ror",
            category = PropertyPortalCategory.NATIONAL,
            title = "State/UT RoR Links (Lok Sabha Annexure)",
            subtitle = "Official state/UT link compilation (10 Mar 2026)",
            subCategory = "Land Records",
            url = "https://sansad.in/getFile/lsapps/loksabhaquestions/annex/187/AS253_cdcp3v.pdf?source=lsapps#page=4",
            coverage = "Central"
        ),
        PanIndiaPropertyPortal(
            id = "nat_ngdrs_portal",
            category = PropertyPortalCategory.NATIONAL,
            title = "NGDRS National Portal",
            subtitle = "National registration system information",
            subCategory = "Registration",
            url = "https://ngdrs.gov.in/NGDRS_Website/",
            coverage = "Central"
        ),
        PanIndiaPropertyPortal(
            id = "nat_ngdrs_dir",
            category = PropertyPortalCategory.NATIONAL,
            title = "NGDRS State/UT Directory",
            subtitle = "State registration portal directory",
            subCategory = "Registration",
            url = "https://ngdrs.gov.in/NGDRS_Website/state_ut_links.php",
            coverage = "Central"
        ),
        PanIndiaPropertyPortal(
            id = "nat_ecourts_district",
            category = PropertyPortalCategory.NATIONAL,
            title = "eCourts District/Taluka Case Status",
            subtitle = "Search court cases by party name, case number & filters",
            subCategory = "Court Records",
            url = "https://services.ecourts.gov.in/ecourtindia_v6/",
            coverage = "Central"
        ),
        PanIndiaPropertyPortal(
            id = "nat_hc_services",
            category = PropertyPortalCategory.NATIONAL,
            title = "High Court Services",
            subtitle = "High Court case status & orders",
            subCategory = "Court Records",
            url = "https://hcservices.ecourts.gov.in/hcservices/",
            coverage = "Central"
        ),
        PanIndiaPropertyPortal(
            id = "nat_njdg",
            category = PropertyPortalCategory.NATIONAL,
            title = "National Judicial Data Grid (NJDG)",
            subtitle = "Judicial data and court case information",
            subCategory = "Court Records",
            url = "https://njdg.ecourts.gov.in/njdg_v3/",
            coverage = "Central"
        ),
        PanIndiaPropertyPortal(
            id = "nat_sci",
            category = PropertyPortalCategory.NATIONAL,
            title = "Supreme Court Case Status",
            subtitle = "Supreme Court of India case status lookup",
            subCategory = "Court Records",
            url = "https://www.sci.gov.in/case-status-case-no/",
            coverage = "Central"
        ),
        PanIndiaPropertyPortal(
            id = "nat_cersai",
            category = PropertyPortalCategory.NATIONAL,
            title = "CERSAI Public Search",
            subtitle = "Search registered mortgages & security interests (fees/terms may apply)",
            subCategory = "Mortgage / Charge",
            url = "https://www.cersai.org.in/CERSAI/home.prg",
            coverage = "Central"
        ),
        PanIndiaPropertyPortal(
            id = "nat_rera_unified",
            category = PropertyPortalCategory.NATIONAL,
            title = "Unified RERA Portal (MoHUA)",
            subtitle = "Ministry portal for RERA information and state links",
            subCategory = "RERA",
            url = "https://rera.mohua.gov.in/",
            coverage = "Central"
        ),
        PanIndiaPropertyPortal(
            id = "nat_naksha",
            category = PropertyPortalCategory.NATIONAL,
            title = "NAKSHA Portal",
            subtitle = "Urban land and property mapping initiative",
            subCategory = "Urban Property",
            url = "https://naksha.gov.in/",
            coverage = "Central"
        )
    )

    val stateLandRecordPortals: List<PanIndiaPropertyPortal> = listOf(
        PanIndiaPropertyPortal("land_ap", PropertyPortalCategory.STATE_LAND_RECORDS, "Andhra Pradesh", "Meebhoomi — Online land records / RoR", "State RoR", "https://meebhoomi.ap.gov.in/", "Andhra Pradesh"),
        PanIndiaPropertyPortal("land_as", PropertyPortalCategory.STATE_LAND_RECORDS, "Assam", "ILRMS Assam — Land records", "State RoR", "https://ilrms.assam.gov.in/", "Assam"),
        PanIndiaPropertyPortal("land_br", PropertyPortalCategory.STATE_LAND_RECORDS, "Bihar", "BiharBhumi — Land records", "State RoR", "https://biharbhumi.bihar.gov.in/", "Bihar"),
        PanIndiaPropertyPortal("land_ch", PropertyPortalCategory.STATE_LAND_RECORDS, "Chandigarh (UT)", "Revenue / land records", "UT RoR", "https://revenue.chd.gov.in/", "Chandigarh (UT)"),
        PanIndiaPropertyPortal("land_cg", PropertyPortalCategory.STATE_LAND_RECORDS, "Chhattisgarh", "Bhuiyan — Land records", "State RoR", "https://bhuiyan.cg.nic.in/", "Chhattisgarh"),
        PanIndiaPropertyPortal("land_dn", PropertyPortalCategory.STATE_LAND_RECORDS, "Dadra & Nagar Haveli and Daman & Diu (UT)", "Avanika — Joint UT land records portal", "UT RoR", "https://dnh.nlrmp.in/avanika/", "DNH & DD (UT)"),
        PanIndiaPropertyPortal("land_dl", PropertyPortalCategory.STATE_LAND_RECORDS, "Delhi (NCT)", "DLRC — Delhi land records", "NCT RoR", "https://dlrc.delhigovt.nic.in", "Delhi (NCT)"),
        PanIndiaPropertyPortal("land_ga", PropertyPortalCategory.STATE_LAND_RECORDS, "Goa", "DSLR Goa — Land records", "State RoR", "https://dslr.goa.gov.in", "Goa"),
        PanIndiaPropertyPortal("land_gj", PropertyPortalCategory.STATE_LAND_RECORDS, "Gujarat", "AnyRoR — 7/12 & land records", "State RoR", "https://anyror.gujarat.gov.in/", "Gujarat"),
        PanIndiaPropertyPortal("land_hr", PropertyPortalCategory.STATE_LAND_RECORDS, "Haryana", "Jamabandi / land records", "State RoR", "https://jamabandi.nic.in/defaultpages/default", "Haryana"),
        PanIndiaPropertyPortal("land_hp", PropertyPortalCategory.STATE_LAND_RECORDS, "Himachal Pradesh", "HimBhoomi — Land records", "State RoR", "https://ehimbhoomi.nic.in/", "Himachal Pradesh"),
        PanIndiaPropertyPortal("land_jk", PropertyPortalCategory.STATE_LAND_RECORDS, "Jammu & Kashmir (UT)", "J&K Land Records", "UT RoR", "https://landrecords.jk.gov.in", "Jammu & Kashmir (UT)"),
        PanIndiaPropertyPortal("land_jh", PropertyPortalCategory.STATE_LAND_RECORDS, "Jharkhand", "Jharbhoomi — Land records", "State RoR", "https://jharbhoomi.jharkhand.gov.in/", "Jharkhand"),
        PanIndiaPropertyPortal("land_ka", PropertyPortalCategory.STATE_LAND_RECORDS, "Karnataka", "Bhoomi — Land records (RTC / Pahani)", "State RoR", "https://landrecords.karnataka.gov.in/service2", "Karnataka"),
        PanIndiaPropertyPortal("land_kl", PropertyPortalCategory.STATE_LAND_RECORDS, "Kerala", "Revenue / land records", "State RoR", "https://www.revenue.kerala.gov.in", "Kerala"),
        PanIndiaPropertyPortal("land_ld", PropertyPortalCategory.STATE_LAND_RECORDS, "Lakshadweep (UT)", "Lakshadweep land records portal", "UT RoR", "https://land.utl.gov.in/Process/Login-Page", "Lakshadweep (UT)"),
        PanIndiaPropertyPortal("land_mp", PropertyPortalCategory.STATE_LAND_RECORDS, "Madhya Pradesh", "MP Bhulekh — Khasra & Khatauni", "State RoR", "https://mpbhulekh.gov.in", "Madhya Pradesh"),
        PanIndiaPropertyPortal("land_mh", PropertyPortalCategory.STATE_LAND_RECORDS, "Maharashtra", "Mahabhumi — 7/12 & Property Card", "State RoR", "https://mahabhumi.gov.in/mahabhumilink", "Maharashtra"),
        PanIndiaPropertyPortal("land_mn", PropertyPortalCategory.STATE_LAND_RECORDS, "Manipur", "Loucha Pathap — Land records", "State RoR", "https://louchapathap.nic.in", "Manipur"),
        PanIndiaPropertyPortal("land_od", PropertyPortalCategory.STATE_LAND_RECORDS, "Odisha", "Bhulekh Odisha — RoR / Khatiyan", "State RoR", "https://bhulekh.ori.nic.in/", "Odisha"),
        PanIndiaPropertyPortal("land_py", PropertyPortalCategory.STATE_LAND_RECORDS, "Puducherry (UT)", "Nilamagal — Land records", "UT RoR", "https://nilamagal.py.gov.in/", "Puducherry (UT)"),
        PanIndiaPropertyPortal("land_pb", PropertyPortalCategory.STATE_LAND_RECORDS, "Punjab", "Jamabandi — Fard & Mutation", "State RoR", "https://jamabandi.punjab.gov.in", "Punjab"),
        PanIndiaPropertyPortal("land_rj", PropertyPortalCategory.STATE_LAND_RECORDS, "Rajasthan", "Apna Khata — Jamabandi & Nakal", "State RoR", "https://apnakhata.rajasthan.gov.in/", "Rajasthan"),
        PanIndiaPropertyPortal("land_sk", PropertyPortalCategory.STATE_LAND_RECORDS, "Sikkim", "ILRMS Sikkim — Land records", "State RoR", "https://ilrms.sikkim.gov.in/", "Sikkim"),
        PanIndiaPropertyPortal("land_tn", PropertyPortalCategory.STATE_LAND_RECORDS, "Tamil Nadu", "e-Services — Patta / Chitta land records", "State RoR", "https://eservices.tn.gov.in/eservicesnew/index.html", "Tamil Nadu"),
        PanIndiaPropertyPortal("land_ts", PropertyPortalCategory.STATE_LAND_RECORDS, "Telangana", "Bhu Bharati — Know land status", "State RoR", "https://bhubharati.telangana.gov.in/knowLandStatus", "Telangana"),
        PanIndiaPropertyPortal("land_tr", PropertyPortalCategory.STATE_LAND_RECORDS, "Tripura", "Jami — Land records", "State RoR", "https://jami.tripura.gov.in/", "Tripura"),
        PanIndiaPropertyPortal("land_up", PropertyPortalCategory.STATE_LAND_RECORDS, "Uttar Pradesh", "UP Bhulekh — Khatauni & Khasra", "State RoR", "https://upbhulekh.gov.in", "Uttar Pradesh"),
        PanIndiaPropertyPortal("land_uk", PropertyPortalCategory.STATE_LAND_RECORDS, "Uttarakhand", "Bhulekh Uttarakhand — Khatauni", "State RoR", "https://bhulekh.uk.gov.in", "Uttarakhand"),
        PanIndiaPropertyPortal("land_wb", PropertyPortalCategory.STATE_LAND_RECORDS, "West Bengal", "BanglarBhumi — Khatian & Plot info", "State RoR", "https://banglarbhumi.gov.in/BanglarBhumi/Home.action", "West Bengal"),
        PanIndiaPropertyPortal("land_an", PropertyPortalCategory.STATE_LAND_RECORDS, "Andaman & Nicobar Islands (UT)", "Record of Rights (Form F)", "UT RoR", "http://db.and.nic.in/ROR/view1/formf.aspx", "Andaman & Nicobar (UT)")
    )

    val registrationPortals: List<PanIndiaPropertyPortal> = listOf(
        PanIndiaPropertyPortal("reg_ap", PropertyPortalCategory.REGISTRATION, "Andhra Pradesh", "IGRS / Property Registration & EC", "IGRS", "https://registration.ap.gov.in/igrs", "Andhra Pradesh"),
        PanIndiaPropertyPortal("reg_br", PropertyPortalCategory.REGISTRATION, "Bihar", "Nibandhan — Deed Registration", "IGRS", "https://nibandhan.bihar.gov.in/", "Bihar"),
        PanIndiaPropertyPortal("reg_dl", PropertyPortalCategory.REGISTRATION, "Delhi", "NGDRS Delhi — Sub-Registrar Portal", "NGDRS", "https://ngdrs.delhi.gov.in/NGDRS_DL/", "Delhi"),
        PanIndiaPropertyPortal("reg_gj", PropertyPortalCategory.REGISTRATION, "Gujarat", "GARVI — Registration & Jantri", "IGRS", "https://garvi.gujarat.gov.in/", "Gujarat"),
        PanIndiaPropertyPortal("reg_hr", PropertyPortalCategory.REGISTRATION, "Haryana", "Jamabandi / Registration-related services", "IGRS", "https://jamabandi.nic.in/", "Haryana"),
        PanIndiaPropertyPortal("reg_jh", PropertyPortalCategory.REGISTRATION, "Jharkhand", "Jharnibandhan — Deed Registration", "IGRS", "https://jharnibandhan.gov.in/", "Jharkhand"),
        PanIndiaPropertyPortal("reg_ka", PropertyPortalCategory.REGISTRATION, "Karnataka", "Department of Stamps & Registration", "IGRS", "https://igr.karnataka.gov.in/", "Karnataka"),
        PanIndiaPropertyPortal("reg_kl", PropertyPortalCategory.REGISTRATION, "Kerala", "Kerala Registration Department", "IGRS", "https://keralaregistration.gov.in/", "Kerala"),
        PanIndiaPropertyPortal("reg_mh", PropertyPortalCategory.REGISTRATION, "Maharashtra", "IGR Maharashtra / iSarita e-Registration", "IGRS", "https://isarita.igrmaharashtra.gov.in/PDE_2_0", "Maharashtra"),
        PanIndiaPropertyPortal("reg_od", PropertyPortalCategory.REGISTRATION, "Odisha", "IGR Odisha — Stamps & Registration", "IGRS", "https://igrodisha.gov.in/", "Odisha"),
        PanIndiaPropertyPortal("reg_pb", PropertyPortalCategory.REGISTRATION, "Punjab", "Easy Registry — Property Registration", "IGRS", "https://easyregistry.punjab.gov.in/", "Punjab"),
        PanIndiaPropertyPortal("reg_rj", PropertyPortalCategory.REGISTRATION, "Rajasthan", "e-Panjiyan — Deed & Encumbrance Search", "IGRS", "https://epanjiyan.rajasthan.gov.in/", "Rajasthan"),
        PanIndiaPropertyPortal("reg_tn", PropertyPortalCategory.REGISTRATION, "Tamil Nadu", "TNREGINET — EC & Guideline Value", "IGRS", "https://tnreginet.gov.in/", "Tamil Nadu"),
        PanIndiaPropertyPortal("reg_ts", PropertyPortalCategory.REGISTRATION, "Telangana", "Registration & Stamps Department", "IGRS", "https://registration.telangana.gov.in/", "Telangana"),
        PanIndiaPropertyPortal("reg_up", PropertyPortalCategory.REGISTRATION, "Uttar Pradesh", "IGRS UP — Barah Sala (EC) & Registry", "IGRS", "https://igrsup.gov.in/", "Uttar Pradesh"),
        PanIndiaPropertyPortal("reg_wb", PropertyPortalCategory.REGISTRATION, "West Bengal", "WB Registration — Deed & e-Assessment", "IGRS", "https://wbregistration.gov.in/", "West Bengal"),
        PanIndiaPropertyPortal("reg_all", PropertyPortalCategory.REGISTRATION, "All Other States / UTs", "NGDRS State Directory — Verify portal availability", "National", "https://ngdrs.gov.in/NGDRS_Website/state_ut_links.php", "All States/UTs")
    )

    val reraPortals: List<PanIndiaPropertyPortal> = listOf(
        PanIndiaPropertyPortal("rera_ap", PropertyPortalCategory.RERA, "Andhra Pradesh RERA", "AP RERA — Project & Agent Registration", "State RERA", "https://www.rera.ap.gov.in/", "Andhra Pradesh"),
        PanIndiaPropertyPortal("rera_as", PropertyPortalCategory.RERA, "Assam RERA", "Assam RERA — Official Project Registry", "State RERA", "https://rera.assam.gov.in/", "Assam"),
        PanIndiaPropertyPortal("rera_br", PropertyPortalCategory.RERA, "Bihar RERA", "Bihar RERA — Registered Projects & Orders", "State RERA", "https://rera.bihar.gov.in/", "Bihar"),
        PanIndiaPropertyPortal("rera_cg", PropertyPortalCategory.RERA, "Chhattisgarh RERA", "CG RERA — Project Verification", "State RERA", "https://rera.cgstate.gov.in/", "Chhattisgarh"),
        PanIndiaPropertyPortal("rera_dl", PropertyPortalCategory.RERA, "Delhi RERA", "NCT Delhi RERA — Projects & Complaints", "UT RERA", "https://www.rera.delhi.gov.in/", "Delhi"),
        PanIndiaPropertyPortal("rera_ga", PropertyPortalCategory.RERA, "Goa RERA", "Goa RERA — Registered Projects", "State RERA", "https://rera.goa.gov.in/reraApp/", "Goa"),
        PanIndiaPropertyPortal("rera_gj", PropertyPortalCategory.RERA, "Gujarat RERA (GujRERA)", "GujRERA — Project Search & Compliance", "State RERA", "https://gujrera.gujarat.gov.in/", "Gujarat"),
        PanIndiaPropertyPortal("rera_hr", PropertyPortalCategory.RERA, "Haryana RERA (HARERA)", "HARERA — Gurugram / Panchkula Projects", "State RERA", "https://haryanarera.gov.in/", "Haryana"),
        PanIndiaPropertyPortal("rera_hp", PropertyPortalCategory.RERA, "Himachal Pradesh RERA", "HP RERA — Project Registration Check", "State RERA", "http://www.hprera.in/", "Himachal Pradesh"),
        PanIndiaPropertyPortal("rera_jh", PropertyPortalCategory.RERA, "Jharkhand RERA (JHARERA)", "JHARERA — Registered Projects", "State RERA", "https://jharera.jharkhand.gov.in/", "Jharkhand"),
        PanIndiaPropertyPortal("rera_ka", PropertyPortalCategory.RERA, "Karnataka RERA", "K-RERA — Project Status & Complaints", "State RERA", "https://rera.karnataka.gov.in/", "Karnataka"),
        PanIndiaPropertyPortal("rera_kl", PropertyPortalCategory.RERA, "Kerala RERA", "K-RERA — Registered Real Estate Projects", "State RERA", "https://rera.kerala.gov.in/", "Kerala"),
        PanIndiaPropertyPortal("rera_mp", PropertyPortalCategory.RERA, "Madhya Pradesh RERA", "MP RERA — Project & Promoter Check", "State RERA", "https://www.rera.mp.gov.in/", "Madhya Pradesh"),
        PanIndiaPropertyPortal("rera_mh", PropertyPortalCategory.RERA, "Maharashtra RERA (MahaRERA)", "MahaRERA — Project, Agent & Order Search", "State RERA", "https://maharera.maharashtra.gov.in/", "Maharashtra"),
        PanIndiaPropertyPortal("rera_od", PropertyPortalCategory.RERA, "Odisha RERA (ORERA)", "ORERA — Registered Projects", "State RERA", "https://rera.odisha.gov.in/home", "Odisha"),
        PanIndiaPropertyPortal("rera_py", PropertyPortalCategory.RERA, "Puducherry RERA", "Puducherry RERA — Project Registry", "UT RERA", "https://prera.py.gov.in/reraApp/", "Puducherry"),
        PanIndiaPropertyPortal("rera_pb", PropertyPortalCategory.RERA, "Punjab RERA", "Punjab RERA — Approved Projects", "State RERA", "https://rera.punjab.gov.in/", "Punjab"),
        PanIndiaPropertyPortal("rera_rj", PropertyPortalCategory.RERA, "Rajasthan RERA", "Rajasthan RERA — Project & Complaint Search", "State RERA", "http://rera.rajasthan.gov.in/", "Rajasthan"),
        PanIndiaPropertyPortal("rera_tn", PropertyPortalCategory.RERA, "Tamil Nadu RERA (TNRERA)", "TNRERA — Registered Projects & Agents", "State RERA", "https://rera.tn.gov.in/", "Tamil Nadu"),
        PanIndiaPropertyPortal("rera_ts", PropertyPortalCategory.RERA, "Telangana RERA (TSRERA)", "TSRERA — Project Verification", "State RERA", "https://rera.telangana.gov.in/", "Telangana"),
        PanIndiaPropertyPortal("rera_tr", PropertyPortalCategory.RERA, "Tripura RERA", "Tripura RERA — Registered Projects", "State RERA", "https://rera.tripura.gov.in/", "Tripura"),
        PanIndiaPropertyPortal("rera_up", PropertyPortalCategory.RERA, "Uttar Pradesh RERA (UP RERA)", "UP RERA — Noida, Ghaziabad & UP Projects", "State RERA", "https://www.up-rera.in/index", "Uttar Pradesh"),
        PanIndiaPropertyPortal("rera_wb", PropertyPortalCategory.RERA, "West Bengal RERA (WBRERA)", "WBRERA — Registered Projects", "State RERA", "https://rera.wb.gov.in/", "West Bengal"),
        PanIndiaPropertyPortal("rera_other", PropertyPortalCategory.RERA, "Other States / UTs RERA", "MoHUA Unified RERA Directory", "Central", "https://rera.mohua.gov.in/", "Other States/UTs")
    )

    val allPortals: List<PanIndiaPropertyPortal> =
        nationalPortals + stateLandRecordPortals + registrationPortals + reraPortals

    val guidanceItems: List<PropertyDirectoryGuidanceItem> = listOf(
        PropertyDirectoryGuidanceItem(
            title = "Free Directory vs. State Fees",
            detail = "Portal access may be free, but certified copies, encumbrance certificates (EC), registration extracts, searches, applications or downloads may carry state-specific government fees."
        ),
        PropertyDirectoryGuidanceItem(
            title = "Title Limitation Notice",
            detail = "Online RoR / land record is not conclusive proof of ownership or clean title. Always verify title chain, registered deeds, mutation, encumbrances, possession, boundaries, land use, approvals and litigation."
        ),
        PropertyDirectoryGuidanceItem(
            title = "Court Search Caution",
            detail = "A party-name match on eCourts alone does not establish that a case concerns the specific property. Verify case documents, parties, survey/khasra details and property schedule."
        ),
        PropertyDirectoryGuidanceItem(
            title = "CERSAI Caution",
            detail = "CERSAI search relates to registered security interests; it does not guarantee that every loan, charge or dispute will be found."
        ),
        PropertyDirectoryGuidanceItem(
            title = "Guided Official Checks Only",
            detail = "Do not bypass CAPTCHA, login controls, access restrictions or portal terms. Use official portals manually or hire a VakeelDesk advocate for full certified due diligence."
        ),
        PropertyDirectoryGuidanceItem(
            title = "Source 1 — Lok Sabha RoR Annexure (10 Mar 2026)",
            detail = "Official Government of India compilation of State/UT land record links.",
            url = "https://sansad.in/getFile/lsapps/loksabhaquestions/annex/187/AS253_cdcp3v.pdf?source=lsapps#page=4"
        ),
        PropertyDirectoryGuidanceItem(
            title = "Source 2 — NGDRS State/UT Directory",
            detail = "Official National Generic Document Registration System state links.",
            url = "https://ngdrs.gov.in/NGDRS_Website/state_ut_links.php"
        ),
        PropertyDirectoryGuidanceItem(
            title = "Source 3 — MoHUA Unified RERA Portal",
            detail = "Ministry of Housing & Urban Affairs central RERA portal.",
            url = "https://rera.mohua.gov.in/"
        )
    )

    fun portalsByCategory(category: PropertyPortalCategory): List<PanIndiaPropertyPortal> = when (category) {
        PropertyPortalCategory.NATIONAL -> nationalPortals
        PropertyPortalCategory.STATE_LAND_RECORDS -> stateLandRecordPortals
        PropertyPortalCategory.REGISTRATION -> registrationPortals
        PropertyPortalCategory.RERA -> reraPortals
    }
}
