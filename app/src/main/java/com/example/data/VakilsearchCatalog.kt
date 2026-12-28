package com.example.data

object VakilsearchCatalog {

    val indianStates: List<String> = listOf(
        "Delhi NCR",
        "Uttar Pradesh",
        "Haryana",
        "Maharashtra",
        "Karnataka",
        "Tamil Nadu",
        "Telangana",
        "Gujarat",
        "West Bengal",
        "Rajasthan",
        "Kerala",
        "Madhya Pradesh",
        "Punjab",
        "Andhra Pradesh",
        "Bihar",
        "Odisha",
        "Assam",
        "Jharkhand",
        "Chhattisgarh",
        "Uttarakhand",
        "Himachal Pradesh",
        "Goa",
        "Jammu & Kashmir",
        "Chandigarh",
        "Puducherry",
        "Tripura",
        "Meghalaya",
        "Manipur",
        "Nagaland",
        "Arunachal Pradesh",
        "Mizoram",
        "Sikkim",
        "Ladakh",
        "Andaman & Nicobar",
        "Dadra & Nagar Haveli",
        "Lakshadweep"
    )

    val services: List<LegalServiceItem> = listOf(
        LegalServiceItem(
            id = "court_marriage",
            title = "Court Marriage Registration",
            shortTitle = "Court Marriage",
            subtitle = "Arya Samaj, Nikah/Muslim Marriage, Special Marriage Act-1954 & Tatkal registration across PAN India.",
            category = ServiceCategory.COURT_PERSONAL,
            startingPriceInr = 101L,
            govtFeeNote = "Registration ₹101 • Professional Fees – As Determined by the Advocate",
            turnaroundLabel = "PAN India • Same-Day / 1–2 Days",
            rating = "4.9",
            popular = true,
            featuredTop = true,
            requiredDocs = listOf(
                "Aadhaar / Passport / Voter ID of Bride & Groom",
                "Age Proof (10th Marksheet / Birth Certificate)",
                "4 Passport Photos each + 2 Witnesses with ID",
                "Affidavit / Nikahnama / Statutory Application (Advocate Assisted)"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Arya Samaj - Court Marriage",
                    priceInr = 101L,
                    highlights = listOf(
                        "Only ₹101 Initial Registration Fee",
                        "Arya Samaj Solemnization & Court Filing",
                        "PAN India Advocate Desk Support"
                    )
                ),
                ServicePlan(
                    name = "Nikah/Muslim Marriage - Court Marriage",
                    priceInr = 101L,
                    highlights = listOf(
                        "Only ₹101 Initial Registration Fee",
                        "Nikahnama Verification & Marriage Registration",
                        "PAN India Advocate & Registrar Support"
                    )
                ),
                ServicePlan(
                    name = "Special Marriage - Act-1954",
                    priceInr = 101L,
                    highlights = listOf(
                        "Only ₹101 Initial Registration Fee",
                        "30-Day Statutory Notice & Civil Filing",
                        "Valid Inter-Faith / Civil Certificate"
                    )
                ),
                ServicePlan(
                    name = "Tatkal Same-Day - Court Marriage",
                    priceInr = 101L,
                    badge = "Fastest",
                    highlights = listOf(
                        "Only ₹101 Initial Registration Fee",
                        "Same-Day Priority Advocate Assignment",
                        "Professional Fees – As Determined by the Advocate"
                    )
                )
            )
        ),
        LegalServiceItem(
            id = "rent_agreement",
            title = "Online Rent Agreement (E-Stamp)",
            shortTitle = "Rent Agreement",
            subtitle = "Legally valid 11, 35 & 59-month rent agreement drafting for Delhi NCR & Uttar Pradesh.",
            category = ServiceCategory.LEGAL_DOCS,
            startingPriceInr = 499L,
            govtFeeNote = "Stamp duty excluded (varies by state & lease value)",
            turnaroundLabel = "Delhi NCR & UP • Same Day",
            rating = "4.9",
            popular = true,
            featuredTop = true,
            requiredDocs = listOf(
                "Landlord & Tenant Name + Aadhaar/PAN details",
                "Complete Rented Property Address (Delhi NCR / UP)",
                "Monthly Rent, Security Deposit & Notice Period"
            ),
            plans = listOf(
                ServicePlan(
                    name = "11 / 35 / 59-Month Digital Draft",
                    priceInr = 499L,
                    badge = "Flat ₹499",
                    highlights = listOf(
                        "Lawyer-Approved Rent Agreement Draft",
                        "1, 3 & 5 Yr Terms (11 / 35 / 59 Months)",
                        "Stamp Duty Excluded (Payable Separately)"
                    )
                ),
                ServicePlan(
                    name = "Notarized + Doorstep",
                    priceInr = 999L,
                    badge = "Delhi NCR & UP",
                    highlights = listOf(
                        "Everything in Digital Draft",
                        "Notary Attestation & Physical Hardcopy",
                        "Custom Lock-in & Maintenance Clauses"
                    )
                )
            )
        ),
        LegalServiceItem(
            id = "vehicle_challan",
            title = "Vehicle & Court Challan Settlement",
            shortTitle = "Vehicle / Court Challan",
            subtitle = "E-Court & Lok Adalat (₹299) or Virtual Court & RC/DL Release (₹499+) in Delhi NCR, UP & Haryana.",
            category = ServiceCategory.COURT_PERSONAL,
            startingPriceInr = 299L,
            govtFeeNote = "E-Court & Lok Adalat ₹299 • Virtual Court & RC/DL ₹499+",
            turnaroundLabel = "Delhi NCR, UP & Haryana",
            rating = "4.9",
            popular = true,
            featuredTop = true,
            requiredDocs = listOf(
                "Vehicle Registration Number (e.g., DL01AB1234)",
                "Challan Number / Virtual Court Notice (if available)",
                "RC Copy & Owner Mobile Number"
            ),
            plans = listOf(
                ServicePlan(
                    name = "E-Court & Lok Adalat",
                    priceInr = 299L,
                    highlights = listOf(
                        "Pending Parivahan / E-Court Challan Check",
                        "Lok Adalat Fine Settlement Filing",
                        "Zero Court Visit Required"
                    )
                ),
                ServicePlan(
                    name = "Virtual Court & RC/DL Release",
                    priceInr = 499L,
                    badge = "₹499+",
                    highlights = listOf(
                        "Virtual Court Notice Disposal",
                        "RC / DL Seizure Release Assistance",
                        "Official Court Disposal Receipt & NOC"
                    )
                )
            )
        ),
        LegalServiceItem(
            id = "pvt_ltd",
            title = "Private Limited Company Registration",
            shortTitle = "Private Limited",
            subtitle = "Complete MCA incorporation with DIN, DSC, MoA, AoA, PAN & TAN.",
            category = ServiceCategory.BUSINESS_SETUP,
            startingPriceInr = 6999L,
            govtFeeNote = "+ Govt & stamp duty as per state",
            turnaroundLabel = "7–10 Days",
            rating = "4.9",
            popular = true,
            requiredDocs = listOf(
                "PAN & Aadhaar of all Directors",
                "Passport-size photographs",
                "Registered Office utility bill (latest 2 months)",
                "Rent Agreement & Owner NOC"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Starter",
                    priceInr = 6999L,
                    highlights = listOf(
                        "Company Name Reservation (RUN)",
                        "2 DSC & 2 DIN",
                        "Certificate of Incorporation, PAN & TAN"
                    )
                ),
                ServicePlan(
                    name = "Standard",
                    priceInr = 10999L,
                    badge = "Most Popular",
                    highlights = listOf(
                        "Everything in Starter",
                        "MoA & AoA Custom Drafting",
                        "Current Bank Account Opening Assistance",
                        "INC-20A Commencement Filing"
                    )
                )
            )
        ),
        LegalServiceItem(
            id = "gst_reg",
            title = "GST Registration Online",
            shortTitle = "GST Registration",
            subtitle = "Hassle-free GSTIN allotment with HSN/SAC classification & ARN tracking.",
            category = ServiceCategory.TAX_GST,
            startingPriceInr = 1499L,
            govtFeeNote = "Zero govt fee • CA reviewed",
            turnaroundLabel = "3–7 Days",
            rating = "4.8",
            popular = true,
            requiredDocs = listOf(
                "PAN of Business / Proprietor",
                "Aadhaar Card & Photo of Authorised Signatory",
                "Electricity bill / Property tax receipt",
                "Cancelled cheque or bank statement"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Starter",
                    priceInr = 1499L,
                    highlights = listOf(
                        "GST Application Filing (REG-01)",
                        "ARN Generation within 24 hrs",
                        "GST Certificate Delivery"
                    )
                ),
                ServicePlan(
                    name = "Standard",
                    priceInr = 2999L,
                    badge = "Recommended",
                    highlights = listOf(
                        "GST Registration + Clarification Reply",
                        "3 Months Nil/Basic GST Return Filing",
                        "HSN/SAC Code Advisory"
                    )
                )
            )
        ),
        LegalServiceItem(
            id = "trademark_reg",
            title = "Trademark Registration",
            shortTitle = "Trademark Filing",
            subtitle = "Protect your brand name & logo with TM symbol use within 24 hours.",
            category = ServiceCategory.TRADEMARK_IP,
            startingPriceInr = 1499L,
            govtFeeNote = "+ ₹4,500 Govt fee (MSME/Individual)",
            turnaroundLabel = "1–2 Days Filing",
            rating = "4.9",
            popular = true,
            requiredDocs = listOf(
                "Brand Logo / Wordmark in JPEG",
                "Signed TM-48 Power of Attorney",
                "Udyam / Startup India cert (for 50% fee rebate)",
                "User Affidavit if already in use"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Starter",
                    priceInr = 1499L,
                    highlights = listOf(
                        "Comprehensive Trademark Search Report",
                        "1 Class Application Filing (TM-A)",
                        "Use ™ Symbol within 24 hrs"
                    )
                ),
                ServicePlan(
                    name = "Standard",
                    priceInr = 3999L,
                    badge = "IP Shield",
                    highlights = listOf(
                        "Everything in Starter",
                        "IP Attorney Consultation Call",
                        "Free Examination Report Monitoring",
                        "Drafting of User Affidavit"
                    )
                )
            )
        ),
        LegalServiceItem(
            id = "llp_reg",
            title = "LLP Registration",
            shortTitle = "LLP Setup",
            subtitle = "Ideal for agencies, consultancies & co-founders with lower annual compliance.",
            category = ServiceCategory.BUSINESS_SETUP,
            startingPriceInr = 4999L,
            govtFeeNote = "+ Govt fees based on capital",
            turnaroundLabel = "8–12 Days",
            rating = "4.8",
            popular = false,
            requiredDocs = listOf(
                "PAN & Aadhaar of Designated Partners",
                "Address Proof of Partners",
                "Registered Office Proof & NOC"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Starter",
                    priceInr = 4999L,
                    highlights = listOf(
                        "2 DSC & 2 DPIN",
                        "RUN-LLP Name Approval",
                        "LLP Certificate of Incorporation"
                    )
                ),
                ServicePlan(
                    name = "Standard",
                    priceInr = 7999L,
                    badge = "Complete",
                    highlights = listOf(
                        "Everything in Starter",
                        "Custom LLP Agreement Drafting",
                        "Form 3 Filing within 30 days",
                        "PAN & TAN Included"
                    )
                )
            )
        ),
        LegalServiceItem(
            id = "itr_filing",
            title = "Income Tax Return (ITR) Filing",
            shortTitle = "ITR Filing",
            subtitle = "CA-assisted ITR-1 to ITR-4 filing with tax-saving review & AIS reconciliation.",
            category = ServiceCategory.TAX_GST,
            startingPriceInr = 799L,
            govtFeeNote = "100% CA verified filing",
            turnaroundLabel = "24–48 Hours",
            rating = "4.9",
            popular = true,
            requiredDocs = listOf(
                "PAN & Aadhaar linked",
                "Form 16 / Salary slips / P&L statement",
                "Bank interest & 26AS / AIS summary"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Salaried (ITR-1)",
                    priceInr = 799L,
                    highlights = listOf(
                        "Form 16 Review & Filing",
                        "Chapter VI-A Deduction Check",
                        "ITR-V Acknowledgement"
                    )
                ),
                ServicePlan(
                    name = "Business / Capital Gains",
                    priceInr = 2499L,
                    badge = "CA Expert",
                    highlights = listOf(
                        "ITR-2 / ITR-3 / ITR-4 Filing",
                        "Stocks, F&O & Crypto Capital Gains",
                        "30-Min Tax Advisory Call"
                    )
                )
            )
        ),
        LegalServiceItem(
            id = "gst_returns",
            title = "Monthly GST Return Filing",
            shortTitle = "GST Filing",
            subtitle = "Timely GSTR-1 & GSTR-3B reconciliation with ITC matching to avoid notices.",
            category = ServiceCategory.TAX_GST,
            startingPriceInr = 999L,
            govtFeeNote = "Per quarter / flexible monthly",
            turnaroundLabel = "Same-Day Filing",
            rating = "4.7",
            requiredDocs = listOf(
                "GST Portal Credentials",
                "Sales & Purchase Invoice Register",
                "GSTR-2B Input Tax Credit summary"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Quarterly Starter",
                    priceInr = 999L,
                    highlights = listOf(
                        "GSTR-1 & GSTR-3B Filing (3 Months)",
                        "Dedicated Tax Executive",
                        "Penalty Alert Reminders"
                    )
                ),
                ServicePlan(
                    name = "Annual Growth",
                    priceInr = 4999L,
                    badge = "Save 30%",
                    highlights = listOf(
                        "12 Months GSTR-1 & GSTR-3B",
                        "Monthly GSTR-2B ITC Reconciliation",
                        "Dedicated CA Review"
                    )
                )
            )
        ),
        LegalServiceItem(
            id = "msme_udyam",
            title = "Sole Proprietorship & Udyam MSME",
            shortTitle = "MSME Udyam",
            subtitle = "Fast-track Udyam registration for bank loans, subsidies & govt tenders.",
            category = ServiceCategory.BUSINESS_SETUP,
            startingPriceInr = 999L,
            govtFeeNote = "Zero govt fee",
            turnaroundLabel = "1–2 Days",
            rating = "4.9",
            requiredDocs = listOf(
                "Aadhaar linked with mobile OTP",
                "PAN Card of Proprietor",
                "Bank Account IFSC & Number"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Express",
                    priceInr = 999L,
                    highlights = listOf(
                        "Udyam MSME Certificate",
                        "NIC Business Activity Selection",
                        "Lifetime Validity Guidance"
                    )
                )
            )
        ),
        LegalServiceItem(
            id = "fssai_license",
            title = "FSSAI Food License",
            shortTitle = "FSSAI License",
            subtitle = "Mandatory food safety registration for restaurants, cloud kitchens & D2C brands.",
            category = ServiceCategory.LICENSES,
            startingPriceInr = 1999L,
            govtFeeNote = "+ Govt fee (1–5 yr validity)",
            turnaroundLabel = "5–10 Days",
            rating = "4.8",
            requiredDocs = listOf(
                "Photo & ID Proof of FBO",
                "Kitchen / Premises Address Proof",
                "List of Food Categories"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Basic Registration",
                    priceInr = 1999L,
                    highlights = listOf(
                        "Turnover up to ₹12 Lakhs/yr",
                        "FoSCoS Portal Filing",
                        "14-Digit FSSAI Certificate"
                    )
                ),
                ServicePlan(
                    name = "State License",
                    priceInr = 4999L,
                    badge = "Cloud Kitchens",
                    highlights = listOf(
                        "Turnover ₹12L – ₹20Cr",
                        "Complete Documentation Drafting",
                        "Clarification Handling Included"
                    )
                )
            )
        ),
        LegalServiceItem(
            id = "iec_code",
            title = "Import Export Code (IEC)",
            shortTitle = "IEC License",
            subtitle = "DGFT 10-digit code required for global exports, SaaS payments & Amazon Global.",
            category = ServiceCategory.LICENSES,
            startingPriceInr = 1999L,
            govtFeeNote = "+ ₹500 DGFT govt fee",
            turnaroundLabel = "2–4 Days",
            rating = "4.9",
            requiredDocs = listOf(
                "Business PAN & Address Proof",
                "Cancelled Cheque of Current Account",
                "DSC or Aadhaar OTP"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Express DGFT",
                    priceInr = 1999L,
                    highlights = listOf(
                        "DGFT IEC Registration",
                        "Lifetime Code with Annual Update Guide",
                        "Export Bank AD Code Advisory"
                    )
                )
            )
        ),
        LegalServiceItem(
            id = "legal_notice",
            title = "Legal Notice Drafting & Dispatch",
            shortTitle = "Legal Notice",
            subtitle = "Formal advocate-signed legal notice for payment recovery, cheque bounce or tenant disputes.",
            category = ServiceCategory.LEGAL_DOCS,
            startingPriceInr = 1999L,
            govtFeeNote = "Sent via Registered Post AD",
            turnaroundLabel = "48 Hours",
            rating = "4.8",
            requiredDocs = listOf(
                "Relevant invoices, contracts or chat proof",
                "Opposite party name & postal address",
                "Brief chronology of events"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Advocate Notice",
                    priceInr = 1999L,
                    highlights = listOf(
                        "1-on-1 Case Review with Advocate",
                        "Drafting on Advocate Letterhead",
                        "Speed Post / Email Dispatch & Tracking"
                    )
                )
            )
        ),
        LegalServiceItem(
            id = "bail_criminal",
            title = "Anticipatory Bail & Police Notice Support",
            shortTitle = "Bail & FIR Help",
            subtitle = "Urgent criminal & cyber law representation across District & High Courts (BNS/BNSS).",
            category = ServiceCategory.COURT_PERSONAL,
            startingPriceInr = 4999L,
            govtFeeNote = "Confidential Advocate assignment",
            turnaroundLabel = "Same Day Urgent",
            rating = "4.9",
            requiredDocs = listOf(
                "FIR Copy / Police Notice (if received)",
                "Applicant ID Proof & Brief Fact Timeline",
                "Relevant Court / Police Station Jurisdiction"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Legal Strategy & Drafting",
                    priceInr = 4999L,
                    highlights = listOf(
                        "Senior Criminal Advocate Case Review",
                        "Bail Application / Reply Drafting",
                        "Court Filing Guidance"
                    )
                ),
                ServicePlan(
                    name = "Full Court Appearance",
                    priceInr = 14999L,
                    badge = "Priority",
                    highlights = listOf(
                        "Complete Drafting & Court Filing",
                        "Advocate Representation at Hearing",
                        "Certified Order Copy Support"
                    )
                )
            )
        )
    )

    fun defaultManagedServiceEntities(): List<ManagedServiceEntity> = services.map { s ->
        val stdPrice = s.plans.getOrNull(1)?.priceInr ?: (s.startingPriceInr + 1500L)
        ManagedServiceEntity(
            id = s.id,
            title = s.title,
            shortTitle = s.shortTitle,
            subtitle = s.subtitle,
            category = s.category.key,
            startingPriceInr = s.startingPriceInr,
            standardPriceInr = stdPrice,
            govtFeeNote = s.govtFeeNote,
            turnaroundLabel = s.turnaroundLabel,
            rating = s.rating,
            popular = s.popular,
            featuredTop = s.featuredTop,
            isActive = true,
            requiredDocsCsv = s.requiredDocs.joinToString("|")
        )
    }

    fun mergeManagedEntity(entity: ManagedServiceEntity): LegalServiceItem {
        val base = services.firstOrNull { it.id == entity.id }
        val updatedPlans = if (base != null && base.plans.isNotEmpty()) {
            base.plans.mapIndexed { idx, plan ->
                when (idx) {
                    0 -> plan.copy(priceInr = entity.startingPriceInr)
                    1 -> plan.copy(priceInr = entity.standardPriceInr)
                    else -> plan
                }
            }
        } else {
            listOf(
                ServicePlan(
                    name = "Standard",
                    priceInr = entity.startingPriceInr,
                    highlights = listOf(
                        "Verified VakeelDesk Advocate / CA Handling",
                        "Document Preparation & Filing",
                        "Live Tracking & Digital Delivery"
                    )
                ),
                ServicePlan(
                    name = "Priority Express",
                    priceInr = entity.standardPriceInr,
                    badge = "Recommended",
                    highlights = listOf(
                        "Everything in Standard",
                        "Priority Senior Expert Assignment",
                        "Dedicated WhatsApp & Call Updates"
                    )
                )
            )
        }
        val parsedDocs = entity.requiredDocsCsv
            .split("|", "\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty {
                base?.requiredDocs ?: listOf(
                    "Aadhaar & PAN Card of Applicant",
                    "Supporting Case / Property / Business Documents"
                )
            }
        return LegalServiceItem(
            id = entity.id,
            title = entity.title,
            shortTitle = entity.shortTitle,
            subtitle = entity.subtitle,
            category = ServiceCategory.fromKey(entity.category),
            startingPriceInr = entity.startingPriceInr,
            govtFeeNote = entity.govtFeeNote,
            turnaroundLabel = entity.turnaroundLabel,
            rating = entity.rating,
            popular = entity.popular,
            featuredTop = entity.featuredTop,
            isActive = entity.isActive,
            requiredDocs = parsedDocs,
            plans = updatedPlans
        )
    }

    fun defaultProfessionals(): List<ProfessionalProfileEntity> = listOf(
        ProfessionalProfileEntity(
            id = "exp_meera",
            name = "Adv. Meera Nair",
            role = ExpertRole.LAWYER.key,
            credentials = "LL.M, Bar Council of Delhi",
            licenseNumber = "D/4821/2015",
            experienceYears = 11,
            practiceArea = "Court Marriage, Family & Corporate Law",
            languagesCsv = "English,Hindi,Malayalam",
            rating = "4.9",
            consultationsDone = "1,420+",
            city = "Delhi NCR",
            phone = "+91 98110 22301",
            email = "meera.nair@vakeeldesk.in",
            verificationStatus = VerificationStatus.APPROVED.key,
            isRecommended = true,
            chargesLabel = "Audio ₹99 • Video ₹499 • Marriage ₹101",
            nextAvailable = "Available Now"
        ),
        ProfessionalProfileEntity(
            id = "exp_rohan",
            name = "CA Rohan Deshmukh",
            role = ExpertRole.CA.key,
            credentials = "FCA, ICAI Member",
            licenseNumber = "ICAI-149280",
            experienceYears = 14,
            practiceArea = "GST Notices, ITR & Tax Advisory",
            languagesCsv = "English,Hindi,Marathi",
            rating = "4.9",
            consultationsDone = "2,180+",
            city = "Mumbai",
            phone = "+91 98201 33412",
            email = "rohan.ca@vakeeldesk.in",
            verificationStatus = VerificationStatus.APPROVED.key,
            isRecommended = true,
            chargesLabel = "Audio ₹99 • GST/ITR Desk ₹499+",
            nextAvailable = "Today, 3:30 PM"
        ),
        ProfessionalProfileEntity(
            id = "exp_rajesh",
            name = "Adv. Rajeshwari Kulkarni",
            role = ExpertRole.LAWYER.key,
            credentials = "B.A. LL.B, High Court Advocate",
            licenseNumber = "MAH/3910/2010",
            experienceYears = 16,
            practiceArea = "Traffic Challan, Property & Rent Disputes",
            languagesCsv = "English,Hindi,Marathi",
            rating = "4.9",
            consultationsDone = "1,850+",
            city = "Pune",
            phone = "+91 98230 77814",
            email = "rajeshwari.adv@vakeeldesk.in",
            verificationStatus = VerificationStatus.APPROVED.key,
            isTicketVerified = true,
            isRecommended = true,
            chargesLabel = "Challan ₹299 • Audio ₹99",
            nextAvailable = "Available Now"
        ),
        ProfessionalProfileEntity(
            id = "exp_vikram",
            name = "CS Vikramaditya Iyer",
            role = ExpertRole.CS.key,
            credentials = "ACS, ICSI Fellow",
            licenseNumber = "ICSI-A41209",
            experienceYears = 12,
            practiceArea = "MCA, ROC Filings & Company Setup",
            languagesCsv = "English,Tamil,Hindi",
            rating = "4.9",
            consultationsDone = "1,310+",
            city = "Chennai",
            phone = "+91 98400 55102",
            email = "vikram.cs@vakeeldesk.in",
            verificationStatus = VerificationStatus.APPROVED.key,
            isRecommended = true,
            chargesLabel = "Audio ₹99 • ROC Desk ₹999+",
            nextAvailable = "Today, 5:00 PM"
        ),
        ProfessionalProfileEntity(
            id = "exp_ananya",
            name = "Adv. Ananya Verma",
            role = ExpertRole.IP_ATTORNEY.key,
            credentials = "Registered Trademark & Patent Agent",
            licenseNumber = "IN/PA-3319",
            experienceYears = 9,
            practiceArea = "Trademark Objections & Brand IP",
            languagesCsv = "English,Hindi",
            rating = "4.8",
            consultationsDone = "980+",
            city = "New Delhi",
            phone = "+91 98102 88940",
            email = "ananya.ip@vakeeldesk.in",
            verificationStatus = VerificationStatus.APPROVED.key,
            isRecommended = true,
            chargesLabel = "TM Consult ₹99 • Filing ₹1,499+",
            nextAvailable = "Today, 4:30 PM"
        ),
        ProfessionalProfileEntity(
            id = "exp_siddharth",
            name = "CA Siddharth Bansal",
            role = ExpertRole.CA.key,
            credentials = "ACA, Startup Valuation & Audit",
            licenseNumber = "ICAI-529104",
            experienceYears = 8,
            practiceArea = "Virtual CFO, GST & TDS Compliance",
            languagesCsv = "English,Hindi",
            rating = "4.8",
            consultationsDone = "790+",
            city = "Gurugram",
            phone = "+91 98180 61209",
            email = "siddharth.ca@vakeeldesk.in",
            verificationStatus = VerificationStatus.APPROVED.key,
            isRecommended = true,
            chargesLabel = "Audio ₹99 • CFO Desk ₹1,999+",
            nextAvailable = "Tomorrow, 11:00 AM"
        ),
        // Two sample pending verification profiles so Admin can test Verify & Approve immediately
        ProfessionalProfileEntity(
            id = "pending_adv_kabir",
            name = "Adv. Kabir Malhotra",
            role = ExpertRole.LAWYER.key,
            credentials = "LL.B, Bar Council of Punjab & Haryana",
            licenseNumber = "P/2194/2018",
            experienceYears = 7,
            practiceArea = "Court Marriage, Bail & Traffic Challan",
            languagesCsv = "Hindi,English,Punjabi",
            rating = "4.8",
            consultationsDone = "New",
            city = "Chandigarh",
            phone = "+91 98765 44120",
            email = "kabir.adv@example.in",
            verificationStatus = VerificationStatus.PENDING.key,
            nextAvailable = "Upon Approval"
        ),
        ProfessionalProfileEntity(
            id = "pending_cs_neha",
            name = "CS Neha Agarwal",
            role = ExpertRole.CS.key,
            credentials = "ACS, ICSI Member",
            licenseNumber = "ICSI-A60842",
            experienceYears = 6,
            practiceArea = "Pvt Ltd Setup, Secretarial Audit & FEMA",
            languagesCsv = "English,Hindi",
            rating = "4.8",
            consultationsDone = "New",
            city = "Noida",
            phone = "+91 98114 90231",
            email = "neha.cs@example.in",
            verificationStatus = VerificationStatus.PENDING.key,
            nextAvailable = "Upon Approval"
        )
    )

    val compliancePresets: List<CompliancePreset> = listOf(
        CompliancePreset(
            title = "GSTR-3B Monthly Summary Return",
            category = "GST",
            dueDateLabel = "20 Dec 2026",
            priority = "HIGH",
            notes = "Reconcile output tax liability and ITC from GSTR-2B before payment."
        ),
        CompliancePreset(
            title = "GSTR-1 Outward Supplies Filing",
            category = "GST",
            dueDateLabel = "11 Jan 2027",
            priority = "HIGH",
            notes = "Upload B2B invoices & HSN summary on GST portal."
        ),
        CompliancePreset(
            title = "Advance Tax Q3 Installment (75%)",
            category = "INCOME_TAX",
            dueDateLabel = "15 Dec 2026",
            priority = "HIGH",
            notes = "Mandatory if estimated annual tax liability exceeds ₹10,000."
        ),
        CompliancePreset(
            title = "TDS Quarterly Return (24Q / 26Q)",
            category = "INCOME_TAX",
            dueDateLabel = "31 Jan 2027",
            priority = "MEDIUM",
            notes = "Verify challan CIN details before filing Q3 TDS statement."
        ),
        CompliancePreset(
            title = "ROC Form AOC-4 & MGT-7 Annual Filing",
            category = "ROC_MCA",
            dueDateLabel = "29 Oct 2027",
            priority = "MEDIUM",
            notes = "File audited financial statements and annual return on MCA V3."
        ),
        CompliancePreset(
            title = "Rent Agreement 11-Month Renewal",
            category = "LABOR_PF",
            dueDateLabel = "15 Jan 2027",
            priority = "LOW",
            notes = "Renew office/residential lease with fresh E-Stamp before expiry."
        )
    )

    val consultationSlots: List<String> = listOf(
        "Instant (Next 10m)",
        "11:30 AM",
        "02:00 PM",
        "04:00 PM",
        "06:00 PM",
        "08:00 PM"
    )

    val consultationDates: List<String> = listOf(
        "Today",
        "Tomorrow",
        "14 Dec 2026",
        "15 Dec 2026",
        "16 Dec 2026"
    )

    val trademarkClasses: List<Pair<String, String>> = listOf(
        "Class 9" to "Software, Mobile Apps, Electronics & AI SaaS",
        "Class 25" to "Clothing, Footwear, Fashion & Apparel",
        "Class 30" to "Coffee, Tea, Spices, Bakery & Packaged Foods",
        "Class 35" to "Advertising, E-Commerce, Retail & Business Consulting",
        "Class 41" to "Education, EdTech, Training & Entertainment",
        "Class 42" to "IT Services, Cloud Platforms, Engineering & Design",
        "Class 43" to "Restaurants, Cloud Kitchens, Cafes & Hospitality",
        "Class 44" to "Healthcare, Clinics, Wellness & Beauty Services",
        "Class 45" to "Legal Services, Compliance & Security"
    )

    val practiceAreaSolutions: List<PracticeAreaSolution> = listOf(
        PracticeAreaSolution(
            id = "criminal_bail",
            title = "Criminal & Bail Matters",
            matchCategory = "Criminal Defence & Urgent Bail",
            description = "FIR quashing, anticipatory/regular bail, police station assistance & BNS defence.",
            accentHex = 0xFFE11D48L
        ),
        PracticeAreaSolution(
            id = "divorce_family",
            title = "Divorce & Family Law",
            matchCategory = "Divorce & Family Law",
            description = "Mutual consent divorce, child custody, alimony, maintenance & domestic disputes.",
            accentHex = 0xFFD97706L
        ),
        PracticeAreaSolution(
            id = "property_real_estate",
            title = "Property & Real Estate",
            matchCategory = "Property Disputes & Title Check",
            description = "Sale deed verification, RERA builder delays, partition suits & tenant eviction.",
            accentHex = 0xFF0284C7L
        ),
        PracticeAreaSolution(
            id = "cheque_bounce",
            title = "Cheque Bounce & Recovery",
            matchCategory = "Cheque Bounce & Recovery",
            description = "Section 138 NI Act legal notices, commercial payment recovery & summary suits.",
            accentHex = 0xFF059669L
        ),
        PracticeAreaSolution(
            id = "cyber_crime",
            title = "Cyber Crime & Bank Freeze",
            matchCategory = "Cyber Crime & Online Fraud",
            description = "Cyber cell complaints, bank account unfreeze petitions & digital fraud recovery.",
            accentHex = 0xFF4F46E5L
        ),
        PracticeAreaSolution(
            id = "consumer_court",
            title = "Consumer Court Claims",
            matchCategory = "Consumer Court & Refunds",
            description = "Defective products, insurance claim rejections, airline & e-commerce refunds.",
            accentHex = 0xFF7C3AEDL
        ),
        PracticeAreaSolution(
            id = "startup_dpiit",
            title = "Startup & DPIIT Desk",
            matchCategory = "Startup India DPIIT & Business",
            description = "Startup India certificate (₹1,499), founder agreements, ESOPs & compliance.",
            accentHex = 0xFF0F766EL
        ),
        PracticeAreaSolution(
            id = "legal_notices",
            title = "Legal Notices & Contracts",
            matchCategory = "Legal Notice & Contract Drafting",
            description = "Advocate-signed legal notices, NDA, employment contracts & vendor agreements.",
            accentHex = 0xFFEA580CL
        )
    )

    val matchCategories: List<String> = listOf(
        "General Legal Consultation",
        "Court Marriage",
        "Rent Agreement",
        "Vehicle/Court Challan",
        "Criminal Defence & Urgent Bail",
        "Divorce & Family Law",
        "Property Disputes & Title Check",
        "Cheque Bounce & Recovery",
        "Cyber Crime & Online Fraud",
        "Consumer Court & Refunds",
        "Startup India DPIIT & Business",
        "Legal Notice & Contract Drafting"
    )

    val faqItems: List<FaqItem> = listOf(
        FaqItem(
            question = "How fast is a Court Marriage registration completed?",
            answer = "Under the Hindu Marriage Act, Arya Samaj solemnization and Sub-Registrar registration typically complete within 1–2 working days. Under the Special Marriage Act (inter-faith/civil), a mandatory 30-day statutory notice period applies."
        ),
        FaqItem(
            question = "How does the 10-minute CA / CS & Advocate expert assignment work?",
            answer = "Once you submit your request, VakeelDesk generates a tracking ID (e.g. VD-1042) and routes your matter to an available Bar-verified Advocate or ICAI/ICSI expert within 10 minutes for document review and filing."
        ),
        FaqItem(
            question = "Can pending Vehicle / Traffic Court Challans be settled in Lok Adalat?",
            answer = "Yes. Eligible compoundable traffic challans pending in Virtual Court or District Court can be taken up in Lok Adalat or disposed of online through an enrolled advocate with an official court receipt."
        ),
        FaqItem(
            question = "Are Rent Agreements with E-Stamp & Notary legally valid?",
            answer = "Yes. 11-month residential and commercial rent agreements drafted by an advocate on state-approved e-Stamp paper and notarized are legally valid for HRA, passport, police verification, and GST proof."
        )
    )

    val partnerMembershipPlans: List<PartnerPlan> = listOf(
        PartnerPlan(
            id = "starter",
            name = "Advocate Registration",
            priceLabel = "FREE Registration",
            subtitle = "Zero subscription fee • Bar-verified profile in VakeelDesk Directory.",
            badge = "FREE FOREVER",
            highlights = listOf(
                "Verified Bar Council Badge",
                "Court Marriage, Challan & Civil Leads",
                "Zero Monthly Subscription"
            )
        ),
        PartnerPlan(
            id = "growth",
            name = "CA / CS Desk",
            priceLabel = "FREE Registration",
            subtitle = "Free onboarding for Chartered Accountants & Company Secretaries.",
            badge = "ZERO SUBSCRIPTION",
            highlights = listOf(
                "Verified ICAI / ICSI Badge",
                "Instant Dashboard & Lead Alerts",
                "GST, ITR & ROC Client Enquiries"
            )
        ),
        PartnerPlan(
            id = "premier",
            name = "Law Firm / Chamber",
            priceLabel = "FREE Registration",
            subtitle = "Multi-practice legal desk across PAN India with zero joining cost.",
            badge = "PAN INDIA",
            highlights = listOf(
                "Featured Chamber Listing",
                "Unlimited Client Enquiries & Callbacks",
                "100% Free Registration • No Subscription"
            )
        )
    )

    val barCouncilStates: List<String> = listOf(
        "All",
        "Delhi",
        "Uttar Pradesh",
        "Punjab & Haryana",
        "Maharashtra & Goa",
        "Madhya Pradesh",
        "Andhra Pradesh",
        "Bihar",
        "Karnataka",
        "Tamil Nadu",
        "Odisha",
        "Rajasthan",
        "Jharkhand",
        "West Bengal",
        "Gujarat",
        "Chhattisgarh",
        "Telangana",
        "Jammu & Kashmir",
        "Kerala",
        "Himachal Pradesh",
        "Uttarakhand"
    )

    fun defaultReviews(): List<ClientReview> = listOf(
        ClientReview(
            id = "rev_1",
            reviewerName = "Siddharth & Kavya",
            city = "Ghaziabad",
            stars = 5,
            reviewText = "Got our Court Marriage registration done smoothly in 2 days with zero hassle. Advocate guided us at every step.",
            createdAtMillis = System.currentTimeMillis() - 86_400_000L
        ),
        ClientReview(
            id = "rev_2",
            reviewerName = "Manish Agarwal",
            city = "Noida",
            stars = 5,
            reviewText = "Booked GST registration and 11-month Rent Agreement through VakeelDesk. Expert was assigned within 10 minutes!",
            createdAtMillis = System.currentTimeMillis() - 172_800_000L
        )
    )

    fun defaultSampleLeads(): List<ServiceApplication> {
        val now = System.currentTimeMillis()
        return listOf(
            ServiceApplication(
                id = "lead_1042",
                serviceId = "court_marriage",
                serviceTitle = "Court Marriage Registration",
                category = ServiceCategory.COURT_PERSONAL.key,
                planName = "Arya Samaj - Court Marriage",
                amountInr = 101L,
                businessName = "Rohan & Neha",
                applicantName = "Rohan Sharma",
                phone = "+91 98110 44210",
                state = "Uttar Pradesh",
                notes = "City: Ghaziabad • Sub-Registrar registration & witness check",
                status = ApplicationStage.SUBMITTED.key,
                referenceCode = "VD-1042",
                createdAtMillis = now - 3_600_000L,
                updatedAtMillis = now - 3_600_000L
            ),
            ServiceApplication(
                id = "lead_1043",
                serviceId = "rent_agreement",
                serviceTitle = "Online Rent Agreement (E-Stamp)",
                category = ServiceCategory.LEGAL_DOCS.key,
                planName = "Digital Rent Draft",
                amountInr = 499L,
                businessName = "Amitabh Singh ↔ Verma Properties",
                applicantName = "Amitabh Singh",
                phone = "+91 98180 77312",
                state = "Uttar Pradesh",
                notes = "City: Indirapuram • 11 Months • ₹15,000/mo • Stamp Duty Actuals",
                status = ApplicationStage.SUBMITTED.key,
                referenceCode = "VD-1043",
                createdAtMillis = now - 7_200_000L,
                updatedAtMillis = now - 7_200_000L
            ),
            ServiceApplication(
                id = "lead_1044",
                serviceId = "vehicle_challan",
                serviceTitle = "Vehicle & Court Challan Settlement",
                category = ServiceCategory.COURT_PERSONAL.key,
                planName = "Court / Lok Adalat Settlement",
                amountInr = 299L,
                businessName = "UP14DQ8821",
                applicantName = "Vikas Yadav",
                phone = "+91 98991 12045",
                state = "Delhi NCR",
                notes = "E-Court / Lok Adalat traffic challan disposal",
                status = ApplicationStage.SUBMITTED.key,
                referenceCode = "VD-1044",
                createdAtMillis = now - 10_800_000L,
                updatedAtMillis = now - 10_800_000L
            )
        )
    }

    const val AMBEDKAR_UNIVERSITY_URL = "https://share.google/ESrHKhDhp6HeLrzxt"

    val freeLegalCourses: List<FreeLegalCourse> = listOf(
        FreeLegalCourse(
            id = "swayam_law",
            title = "Constitutional, Criminal & Business Law (MOOCs)",
            provider = "SWAYAM / Govt. of India (NPTEL & NLU)",
            duration = "Self-Paced • 4–12 Weeks",
            level = "100% FREE",
            summary = "Official Ministry of Education free online law courses from National Law Universities & IITs.",
            url = "https://swayam.gov.in/explorer?category=LAW"
        ),
        FreeLegalCourse(
            id = "epg_pathshala_law",
            title = "UGC e-PG Pathshala — Complete Legal Studies",
            provider = "UGC / INFLIBNET (Govt. of India)",
            duration = "Open Access Modules",
            level = "100% FREE",
            summary = "Free postgraduate-level video lectures & e-texts on Constitutional, Criminal, Corporate & Family Law.",
            url = "https://epgp.inflibnet.ac.in/"
        ),
        FreeLegalCourse(
            id = "ignou_egyankosh_law",
            title = "IGNOU eGyanKosh — School of Law Study Material",
            provider = "IGNOU National Digital Repository",
            duration = "Unlimited Free PDFs",
            level = "100% FREE",
            summary = "Free study books covering RTI, Consumer Protection, Cyber Law, Human Rights & IPR.",
            url = "https://egyankosh.ac.in/handle/123456789/2654"
        ),
        FreeLegalCourse(
            id = "india_code_bns",
            title = "India Code — Official Bare Acts (BNS, BNSS, BSA)",
            provider = "Legislative Dept., Ministry of Law & Justice",
            duration = "Always Updated",
            level = "100% FREE",
            summary = "Read complete Central & State Bare Acts including Bharatiya Nyaya Sanhita & Special Marriage Act.",
            url = "https://www.indiacode.nic.in/"
        ),
        FreeLegalCourse(
            id = "nalsa_legal_literacy",
            title = "Citizen Legal Rights, Free Aid & Lok Adalat Guide",
            provider = "NALSA — Supreme Court Legal Services",
            duration = "Quick Citizen Handbook",
            level = "100% FREE",
            summary = "Practical free legal literacy modules on FIR rights, women & senior citizen protections, and Lok Adalat.",
            url = "https://nalsa.gov.in/"
        ),
        FreeLegalCourse(
            id = "doj_ecourts_training",
            title = "eCourts & Digital Legal Awareness Portal",
            provider = "Department of Justice, Govt. of India",
            duration = "Free Video Guides",
            level = "100% FREE",
            summary = "Learn e-Filing, CNR case tracking, Virtual Courts & tele-law legal remedies step by step.",
            url = "https://doj.gov.in/"
        )
    )
}
