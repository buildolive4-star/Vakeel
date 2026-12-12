package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

object VakilsearchAssetLoader {

    fun docsHintForCaCsService(name: String): String {
        val n = name.lowercase()
        return when {
            "company registration" in n || "section-8" in n || "llp" in n ->
                "2 Proposed Names, Aadhaar & PAN of Directors/Partners, Premises Proof & Electricity Bill, Bank Statement, Photo & Signature."
            "gst filing" in n || "gstr" in n || "gst revoke" in n || "gst correction" in n || "gst cancellation" in n ->
                "GST Login ID & Password, Sales & Purchase Bills / Correction Details."
            "gst" in n ->
                "PAN Card, Aadhaar Card, Photo, Electricity Bill, Rent Agreement/NOC, Business Name, Mobile & Email."
            "itr" in n || "balance sheet" in n ->
                "Income Tax Login ID & Password, Form-16 / Turnover Details, Bank Statement, Aadhaar, PAN & Capital Gain Details."
            "fssai" in n ->
                "PAN, Aadhaar, Photo, Electricity Bill, Rent Agreement/NOC, Food Product List & Business Name."
            "trademark" in n || "copyright" in n ->
                "Mark Name & Logo, Aadhaar & PAN, MSME/Company COI, Goods/Services Description & Signed POA."
            "iso" in n ->
                "Firm Name & Address, GST/MSME Certificate, 1 Sale & 1 Purchase Bill, Authorized Person Aadhaar & PAN."
            "dsc" in n ->
                "Aadhaar Card, PAN Card, Mobile Number & Email ID (Video Verification)."
            else ->
                "Aadhaar Card, PAN Card, Mobile Number, Email ID & Business Address Proof."
        }
    }

    suspend fun loadCaCsCatalog(context: Context): List<CaCsServiceItem> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.assets.open("cacs_catalog.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val name = obj.optString("name").trim()
                    if (name.isNotEmpty()) {
                        add(
                            CaCsServiceItem(
                                sr = obj.optInt("sr", i + 1),
                                name = name,
                                govtFeeInr = obj.optLong("govt", 0L),
                                serviceFeeInr = obj.optLong("svc", 0L),
                                category = obj.optString("cat", "ROC, DSC & NGO"),
                                docsHint = docsHintForCaCsService(name)
                            )
                        )
                    }
                }
            }
        }.getOrElse { emptyList() }
    }

    suspend fun loadDirectoryAdvocates(context: Context): List<DirectoryAdvocate> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.assets.open("advocates_directory.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val row = arr.getJSONArray(i)
                    add(
                        DirectoryAdvocate(
                            name = row.optString(0),
                            enrollmentNo = row.optString(1),
                            barRef = row.optString(2),
                            barCouncil = row.optString(3),
                            practiceArea = row.optString(4),
                            courts = row.optString(5)
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }
}
