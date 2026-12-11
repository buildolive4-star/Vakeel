package com.example.data

object VakilsearchCatalog {

    val indianStates: List<String> = listOf(
        "Maharashtra",
        "Karnataka",
        "Delhi NCR",
        "Tamil Nadu",
        "Telangana",
        "Gujarat",
        "Uttar Pradesh",
        "West Bengal",
        "Rajasthan",
        "Kerala",
        "Haryana",
        "Madhya Pradesh",
        "Punjab",
        "Andhra Pradesh",
        "Bihar",
        "Odisha"
    )

    val services: List<LegalServiceItem> = listOf(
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
                ),
                ServicePlan(
                    name = "Premium",
                    priceInr = 18999L,
                    badge = "Founder Suite",
                    highlights = listOf(
                        "Everything in Standard",
                        "GST Registration + MSME Udyam",
                        "1st Year Auditor Appointment (ADT-1)",
                        "Dedicated CS Consultation"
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
            popular = true,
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
            id = "opc_reg",
            title = "One Person Company (OPC)",
            shortTitle = "OPC Setup",
            subtitle = "Limited liability corporate status tailored for solo entrepreneurs.",
            category = ServiceCategory.BUSINESS_SETUP,
            startingPriceInr = 5499L,
            govtFeeNote = "+ Govt fees as applicable",
            turnaroundLabel = "7–10 Days",
            rating = "4.8",
            requiredDocs = listOf(
                "PAN & Aadhaar of Sole Director & Nominee",
                "Nominee Consent (INC-3)",
                "Office Address Proof & NOC"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Standard",
                    priceInr = 5499L,
                    badge = "Solo Founder",
                    highlights = listOf(
                        "1 DSC & 1 DIN + Nominee Filing",
                        "Name Approval, MoA & AoA",
                        "COI, PAN & TAN"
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
            id = "tm_objection",
            title = "Trademark Objection Reply",
            shortTitle = "TM Objection",
            subtitle = "Drafting & filing legal reply under Section 9/11 by Senior IP Attorneys.",
            category = ServiceCategory.TRADEMARK_IP,
            startingPriceInr = 2499L,
            govtFeeNote = "Includes case law citations",
            turnaroundLabel = "2–3 Days",
            rating = "4.8",
            requiredDocs = listOf(
                "Trademark Application Number",
                "Examination Report PDF",
                "Invoices / Social Media usage proof"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Attorney Reply",
                    priceInr = 2499L,
                    badge = "High Approval",
                    highlights = listOf(
                        "Detailed Section 9 / 11 Legal Rebuttal",
                        "Online Registry Submission",
                        "Status Tracking until Accepted"
                    )
                )
            )
        ),
        LegalServiceItem(
            id = "copyright_reg",
            title = "Copyright Registration",
            shortTitle = "Copyright",
            subtitle = "Secure legal ownership over software code, books, music, videos & designs.",
            category = ServiceCategory.TRADEMARK_IP,
            startingPriceInr = 3499L,
            govtFeeNote = "+ Statutory filing fee",
            turnaroundLabel = "3–5 Days Filing",
            rating = "4.7",
            requiredDocs = listOf(
                "2 copies of creative work / source code",
                "Applicant PAN & ID Proof",
                "NOC from author if applicant differs"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Standard",
                    priceInr = 3499L,
                    highlights = listOf(
                        "Diary Number Generation",
                        "Filing under Literary / Software / Artistic",
                        "Attorney Compliance Review"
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
            id = "founders_agmt",
            title = "Founders & Shareholders Agreement",
            shortTitle = "Founders Agmt",
            subtitle = "Investor-ready equity split, vesting schedule, IP assignment & exit clauses.",
            category = ServiceCategory.LEGAL_DOCS,
            startingPriceInr = 2999L,
            govtFeeNote = "Drafted by Corporate Lawyers",
            turnaroundLabel = "3–4 Days",
            rating = "4.9",
            requiredDocs = listOf(
                "Co-founder details & equity percentages",
                "Vesting & cliff preferences",
                "Roles & IP ownership scope"
            ),
            plans = listOf(
                ServicePlan(
                    name = "Custom Draft",
                    priceInr = 2999L,
                    badge = "Startup Ready",
                    highlights = listOf(
                        "30-Min Lawyer Briefing Call",
                        "Bespoke Equity & Vesting Clauses",
                        "2 Rounds of Revisions (Word + PDF)"
                    )
                )
            )
        ),
        LegalServiceItem(
            id = "legal_notice",
            title = "Legal Notice Drafting & Dispatch",
            shortTitle = "Legal Notice",
            subtitle = "Formal advocate-signed legal notice for payment recovery, breach or tenant disputes.",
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
        )
    )

    val experts: List<ExpertSpecialist> = listOf(
        ExpertSpecialist(
            id = "exp_meera",
            name = "Adv. Meera Nair",
            role = ExpertRole.LAWYER,
            credentials = "LL.M, Bar Council of Karnataka",
            experienceYears = 11,
            practiceArea = "Startup & Corporate Law",
            languages = listOf("English", "Hindi", "Malayalam"),
            rating = "4.9",
            consultationsDone = "1,420+",
            feeInr = 599L,
            nextAvailable = "Today, 4:00 PM",
            city = "Bengaluru"
        ),
        ExpertSpecialist(
            id = "exp_rohan",
            name = "CA Rohan Deshmukh",
            role = ExpertRole.CA,
            credentials = "FCA, ICAI Member",
            experienceYears = 14,
            practiceArea = "GST Notices, ITR & Tax Planning",
            languages = listOf("English", "Hindi", "Marathi"),
            rating = "4.9",
            consultationsDone = "2,180+",
            feeInr = 499L,
            nextAvailable = "Today, 3:30 PM",
            city = "Mumbai"
        ),
        ExpertSpecialist(
            id = "exp_ananya",
            name = "Adv. Ananya Verma",
            role = ExpertRole.IP_ATTORNEY,
            credentials = "Registered Trademark & Patent Agent",
            experienceYears = 9,
            practiceArea = "Trademark Objections & Brand IP",
            languages = listOf("English", "Hindi"),
            rating = "4.8",
            consultationsDone = "980+",
            feeInr = 549L,
            nextAvailable = "Today, 5:00 PM",
            city = "New Delhi"
        ),
        ExpertSpecialist(
            id = "exp_vikram",
            name = "CS Vikramaditya Iyer",
            role = ExpertRole.CS,
            credentials = "ACS, ICSI Fellow",
            experienceYears = 12,
            practiceArea = "MCA, ROC Filings & FEMA",
            languages = listOf("English", "Tamil", "Hindi"),
            rating = "4.9",
            consultationsDone = "1,310+",
            feeInr = 599L,
            nextAvailable = "Tomorrow, 10:30 AM",
            city = "Chennai"
        ),
        ExpertSpecialist(
            id = "exp_rajesh",
            name = "Adv. Rajeshwari Kulkarni",
            role = ExpertRole.LAWYER,
            credentials = "B.A. LL.B, High Court Advocate",
            experienceYears = 16,
            practiceArea = "Property, Civil & Cheque Bounce",
            languages = listOf("English", "Hindi", "Marathi"),
            rating = "4.8",
            consultationsDone = "1,850+",
            feeInr = 449L,
            nextAvailable = "Today, 6:00 PM",
            city = "Pune"
        ),
        ExpertSpecialist(
            id = "exp_siddharth",
            name = "CA Siddharth Bansal",
            role = ExpertRole.CA,
            credentials = "ACA, Startup Valuation & Audit",
            experienceYears = 8,
            practiceArea = "Virtual CFO, Fundraising & TDS",
            languages = listOf("English", "Hindi"),
            rating = "4.8",
            consultationsDone = "790+",
            feeInr = 699L,
            nextAvailable = "Tomorrow, 11:00 AM",
            city = "Gurugram"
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
            title = "PF & ESIC Monthly Contribution",
            category = "LABOR_PF",
            dueDateLabel = "15 Jan 2027",
            priority = "LOW",
            notes = "Generate ECR challan and remit employee/employer share."
        )
    )

    val consultationSlots: List<String> = listOf(
        "10:30 AM",
        "11:30 AM",
        "02:00 PM",
        "04:00 PM",
        "05:30 PM",
        "07:00 PM"
    )

    val consultationDates: List<String> = listOf(
        "12 Dec 2026",
        "13 Dec 2026",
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
}
