package com.asrsolar.proposal

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var nameEditText: EditText
    private lateinit var addressEditText: EditText
    private lateinit var capacityEditText: EditText
    private lateinit var systemTypeSpinner: Spinner
    private lateinit var projectCostEditText: EditText
    private lateinit var categorySpinner: Spinner
    private lateinit var generateButton: Button
    private lateinit var shareButton: Button
    private lateinit var exportPdfButton: Button
    private lateinit var sharePdfWhatsappButton: Button
    private lateinit var quick3kwButton: Button
    private lateinit var quick5kwButton: Button
    private lateinit var quick10kwButton: Button
    private lateinit var resultTextView: TextView
    private lateinit var historyListView: ListView
    private lateinit var clearHistoryButton: Button

    private val historyList = mutableListOf<String>()
    private lateinit var historyAdapter: ArrayAdapter<String>

    private var lastProposalText: String = ""
    private var lastPdfFile: File? = null

    // Fixed ASR Solar pricing
    private val price3kw = 199999.0
    private val price5kw = 290000.0
    private val price10kw = 0.0 // update if needed

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        nameEditText = findViewById(R.id.editCustomerName)
        addressEditText = findViewById(R.id.editAddress)
        capacityEditText = findViewById(R.id.editCapacity)
        systemTypeSpinner = findViewById(R.id.spinnerSystemType)
        projectCostEditText = findViewById(R.id.editProjectCost)
        categorySpinner = findViewById(R.id.spinnerCategory)
        generateButton = findViewById(R.id.btnGenerate)
        shareButton = findViewById(R.id.btnShare)
        exportPdfButton = findViewById(R.id.btnExportPdf)
        sharePdfWhatsappButton = findViewById(R.id.btnSharePdfWhatsapp)
        quick3kwButton = findViewById(R.id.btnQuick3kw)
        quick5kwButton = findViewById(R.id.btnQuick5kw)
        quick10kwButton = findViewById(R.id.btnQuick10kw)
        resultTextView = findViewById(R.id.textResult)
        historyListView = findViewById(R.id.listHistory)
        clearHistoryButton = findViewById(R.id.btnClearHistory)

        val systemAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.system_type_array,
            android.R.layout.simple_spinner_item
        )
        systemAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        systemTypeSpinner.adapter = systemAdapter

        val categoryAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.category_array,
            android.R.layout.simple_spinner_item
        )
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = categoryAdapter

        historyAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, historyList)
        historyListView.adapter = historyAdapter

        loadHistory()

        shareButton.isEnabled = false
        exportPdfButton.isEnabled = false
        sharePdfWhatsappButton.isEnabled = false

        generateButton.setOnClickListener { generateProposal() }
        shareButton.setOnClickListener { shareProposalText() }
        exportPdfButton.setOnClickListener { exportProposalToPdf() }
        sharePdfWhatsappButton.setOnClickListener { sharePdfOnWhatsApp() }
        clearHistoryButton.setOnClickListener { clearHistory() }

        quick3kwButton.setOnClickListener {
            capacityEditText.setText("3")
            projectCostEditText.setText(price3kw.toInt().toString())
            Toast.makeText(this, "3kW price filled: ₹${price3kw.toInt()}", Toast.LENGTH_SHORT).show()
        }
        quick5kwButton.setOnClickListener {
            capacityEditText.setText("5")
            projectCostEditText.setText(price5kw.toInt().toString())
            Toast.makeText(this, "5kW price filled: ₹${price5kw.toInt()}", Toast.LENGTH_SHORT).show()
        }
        quick10kwButton.setOnClickListener {
            capacityEditText.setText("10")
            projectCostEditText.setText(price10kw.toInt().toString())
            Toast.makeText(this, "10kW price filled (update price10kw)", Toast.LENGTH_SHORT).show()
        }
    }

    private fun formatCurrency(value: Double): String {
        return "₹" + String.format("%,.0f", value)
    }

    private fun generateProposal() {
        val name = nameEditText.text.toString().trim()
        val address = addressEditText.text.toString().trim()
        val capacityKw = capacityEditText.text.toString().toDoubleOrNull() ?: 0.0
        val systemType = systemTypeSpinner.selectedItem.toString()
        val projectCost =
            projectCostEditText.text.toString().replace(",", "").toDoubleOrNull() ?: 0.0
        val category = categorySpinner.selectedItem.toString()

        if (name.isEmpty() || capacityKw <= 0 || projectCost <= 0) {
            Toast.makeText(this, "Please enter customer, capacity & cost", Toast.LENGTH_SHORT).show()
            return
        }

        val centralSubsidy = 78000.0
        val stateSubsidy = if (category == "BC Category") 20000.0 else 0.0
        val totalSubsidy = centralSubsidy + stateSubsidy
        val netPayable = (projectCost - totalSubsidy).coerceAtLeast(0.0)

        val monthlyGeneration = capacityKw * 120.0
        val tariffPerUnit = 6.0
        val monthlySavings = monthlyGeneration * tariffPerUnit
        val paybackYears =
            if (monthlySavings > 0) netPayable / (monthlySavings * 12.0) else 0.0

        val proposal = StringBuilder()
        proposal.append("ASR SOLAR ENERGY
")
        proposal.append("(Energy For Life)
")
        proposal.append("Palamaner, Chittoor Dist., Andhra Pradesh
")
        proposal.append("Mobile: 9398 506650

")

        proposal.append("SOLAR POWER PROJECT PROPOSAL
")
        proposal.append("---------------------------------------

")

        proposal.append("Customer Name: $name
")
        proposal.append("Address: $address

")

        proposal.append("Proposed Solar System:
")
        proposal.append("• Capacity: ${capacityKw} kW
")
        proposal.append("• Type: $systemType

")

        proposal.append("Project Cost Summary:
")
        proposal.append("• Total Project Cost: ${formatCurrency(projectCost)}
")
        proposal.append("• Central Govt Subsidy (PM Surya Ghar): ${formatCurrency(centralSubsidy)}
")
        proposal.append("• AP State Subsidy (BC Category): ${formatCurrency(stateSubsidy)}
")
        proposal.append("• Total Subsidy: ${formatCurrency(totalSubsidy)}
")
        proposal.append("• Net Payable After Subsidy: ${formatCurrency(netPayable)}

")

        proposal.append("Expected Savings & ROI:
")
        proposal.append("• Estimated Monthly Generation: ${String.format("%,.0f", monthlyGeneration)} units
")
        proposal.append("• Approx. Monthly Savings: ${formatCurrency(monthlySavings)}
")
        proposal.append("• Estimated Payback Period: ${String.format("%.1f", paybackYears)} years

")

        proposal.append("Warranty:
")
        proposal.append("• Panels: 25 Years Performance Warranty
")
        proposal.append("• Inverter: 5–10 Years (as per brand)
")
        proposal.append("• Installation: 1 Year Service Warranty

")

        proposal.append("Terms & Conditions:
")
        proposal.append("• Subsidy and policy subject to MNRE & State Govt rules.
")
        proposal.append("• Customer must provide KYC, bank details & electricity bill.
")
        proposal.append("• Net metering approval as per DISCOM norms.
")

        lastProposalText = proposal.toString()
        resultTextView.text = lastProposalText

        shareButton.isEnabled = true
        exportPdfButton.isEnabled = true

        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val dateStr = sdf.format(Date())
        val historyEntry =
            "$dateStr - $name - ${capacityKw}kW - Net: ${formatCurrency(netPayable)}"
        addToHistory(historyEntry)
    }

    private fun shareProposalText() {
        if (lastProposalText.isBlank()) return

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, lastProposalText)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Share solar proposal")
        startActivity(shareIntent)
    }

    private fun exportProposalToPdf() {
        if (lastProposalText.isBlank()) {
            Toast.makeText(this, "Generate proposal first", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val pdfDocument = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val margin = 40f
            val lineHeight = 14f
            val maxWidth = pageWidth - (2 * margin).toInt()

            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas

            val titlePaint = Paint().apply {
                textSize = 14f
                isFakeBoldText = true
            }
            val normalPaint = Paint().apply {
                textSize = 10f
            }
            val smallBoldPaint = Paint().apply {
                textSize = 10f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            var y = margin

            fun drawHeader() {
                try {
                    val logoBitmap = BitmapFactory.decodeResource(resources, R.drawable.asr_logo)
                    val logoWidth = 60
                    val logoHeight = (logoBitmap.height.toFloat() / logoBitmap.width * logoWidth).toInt()
                    val left = (pageWidth / 2) - (logoWidth / 2)
                    canvas.drawBitmap(
                        logoBitmap,
                        null,
                        android.graphics.Rect(left, y.toInt(), left + logoWidth, y.toInt() + logoHeight),
                        null
                    )
                    y += logoHeight + 10
                } catch (e: Exception) { }

                val title = "ASR SOLAR ENERGY"
                val titleWidth = titlePaint.measureText(title)
                canvas.drawText(
                    title,
                    (pageWidth - titleWidth) / 2f,
                    y,
                    titlePaint
                )
                y += lineHeight

                val subtitle = "(Energy For Life)"
                val subWidth = normalPaint.measureText(subtitle)
                canvas.drawText(
                    subtitle,
                    (pageWidth - subWidth) / 2f,
                    y,
                    normalPaint
                )
                y += lineHeight

                val contact = "Palamaner, Chittoor Dist., Andhra Pradesh | Mobile: 9398 506650"
                val contactWidth = normalPaint.measureText(contact)
                canvas.drawText(
                    contact,
                    (pageWidth - contactWidth) / 2f,
                    y,
                    normalPaint
                )
                y += lineHeight + 10

                canvas.drawLine(margin, y, pageWidth - margin, y, normalPaint)
                y += lineHeight
            }

            fun newPage() {
                pdfDocument.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                y = margin
                drawHeader()
            }

            drawHeader()

            val lines = lastProposalText.split("\n".toRegex())
            for (line in lines) {
                var currentLine = line
                if (y > pageHeight - margin) {
                    newPage()
                }

                if (currentLine.trim().endsWith(":")) {
                    canvas.drawText(currentLine, margin, y, smallBoldPaint)
                    y += lineHeight
                    continue
                }

                while (currentLine.isNotEmpty()) {
                    val measured = normalPaint.breakText(currentLine, true, maxWidth.toFloat(), null)
                    val part = currentLine.substring(0, measured)
                    canvas.drawText(part, margin, y, normalPaint)
                    y += lineHeight
                    currentLine = currentLine.substring(measured)
                    if (y > pageHeight - margin) {
                        newPage()
                    }
                }
            }

            pdfDocument.finishPage(page)

            val downloadsDir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            if (downloadsDir == null) {
                Toast.makeText(this, "Storage not available", Toast.LENGTH_SHORT).show()
                pdfDocument.close()
                return
            }

            val fileName = "ASR_Solar_Proposal_${System.currentTimeMillis()}.pdf"
            val file = File(downloadsDir, fileName)
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            pdfDocument.close()
            outputStream.close()

            lastPdfFile = file
            sharePdfWhatsappButton.isEnabled = true

            Toast.makeText(
                this,
                "PDF saved in app Downloads folder:\n${file.absolutePath}",
                Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error creating PDF", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sharePdfOnWhatsApp() {
        val file = lastPdfFile
        if (file == null || !file.exists()) {
            Toast.makeText(this, "Export PDF first", Toast.LENGTH_SHORT).show()
            return
        }

        val uri: Uri = FileProvider.getUriForFile(
            this,
            "${applicationContext.packageName}.fileprovider",
            file
        )

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            `package` = "com.whatsapp"
        }

        try {
            startActivity(sendIntent)
        } catch (e: Exception) {
            val chooser = Intent.createChooser(sendIntent, "Share PDF")
            chooser.`package` = null
            startActivity(chooser)
        }
    }

    private fun loadHistory() {
        val prefs = getSharedPreferences("asr_history", MODE_PRIVATE)
        val set = prefs.getStringSet("proposals", emptySet()) ?: emptySet()
        historyList.clear()
        historyList.addAll(set.sorted())
        historyAdapter.notifyDataSetChanged()
    }

    private fun addToHistory(entry: String) {
        val prefs = getSharedPreferences("asr_history", MODE_PRIVATE)
        val set = prefs.getStringSet("proposals", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        set.add(entry)
        prefs.edit().putStringSet("proposals", set).apply()

        historyList.clear()
        historyList.addAll(set.sorted())
        historyAdapter.notifyDataSetChanged()
    }

    private fun clearHistory() {
        val prefs = getSharedPreferences("asr_history", MODE_PRIVATE)
        prefs.edit().remove("proposals").apply()
        historyList.clear()
        historyAdapter.notifyDataSetChanged()
        Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show()
    }
}
