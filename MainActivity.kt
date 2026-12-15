package com.bulkmessagepro

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.telephony.SmsManager
import android.view.Gravity
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.util.Locale

data class Customer(val name: String, val phone: String)

class MainActivity : Activity() {
    private val customers = linkedMapOf<String, Customer>()
    private lateinit var countView: TextView
    private lateinit var preview: TextView
    private lateinit var messageBox: EditText
    private lateinit var numberBox: EditText
    private val importCode = 301
    private val permissionCode = 302

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun render() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(0xFFF5F7FA.toInt())
        }
        val title = TextView(this).apply {
            text = "Bulk Message Pro"
            textSize = 26f
            setTextColor(0xFF123B32.toInt())
            gravity = Gravity.CENTER_VERTICAL
        }
        layout.addView(title)
        layout.addView(TextView(this).apply {
            text = "Universal business messaging"
            textSize = 14f
            setTextColor(0xFF64748B.toInt())
        })
        countView = TextView(this).apply {
            textSize = 18f
            setPadding(0, 24, 0, 16)
        }
        layout.addView(countView)
        addButton(layout, "Import Excel / CSV contacts") { chooseFile() }
        addButton(layout, "Import saved phone contacts") { loadPhoneContacts() }

        layout.addView(TextView(this).apply {
            text = "Message (use {name} to personalize)"
            textSize = 15f
            setPadding(0, 20, 0, 6)
        })
        messageBox = EditText(this).apply {
            minLines = 3
            setText("Hello {name}, we have an update for you.")
            setPadding(12, 10, 12, 10)
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        layout.addView(messageBox)
        numberBox = EditText(this).apply {
            hint = "Single phone number (optional)"
            inputType = 3
        }
        layout.addView(numberBox)
        addButton(layout, "Open WhatsApp message") { openWhatsApp() }
        addButton(layout, "Send SMS to entered number") { sendSms() }
        addButton(layout, "Show imported contacts") { showContacts() }
        preview = TextView(this).apply {
            textSize = 13f
            setPadding(0, 16, 0, 0)
            setTextColor(0xFF334155.toInt())
        }
        layout.addView(preview)
        layout.addView(TextView(this).apply {
            text = "Safety: message only customers who have agreed to receive your updates. WhatsApp sending is user-confirmed; this starter does not automate WhatsApp."
            textSize = 12f
            setTextColor(0xFF64748B.toInt())
            setPadding(0, 18, 0, 0)
        })
        val scroll = ScrollView(this).apply { addView(layout) }
        setContentView(scroll)
        refreshCount()
    }

    private fun addButton(parent: LinearLayout, label: String, action: () -> Unit) {
        val b = Button(this).apply { text = label; setOnClickListener { action() } }
        parent.addView(b)
    }

    private fun chooseFile() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "text/csv", "text/comma-separated-values", "text/plain"
            ))
        }
        startActivityForResult(i, importCode)
    }

    @Deprecated("Uses the activity result API for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == importCode && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                try {
                    contentResolver.openInputStream(uri)?.use { input ->
                        val name = getFileName(uri).lowercase(Locale.ROOT)
                        if (name.endsWith(".csv") || name.endsWith(".txt")) importCsv(input.bufferedReader().readLines())
                        else importExcel(input)
                    }
                    refreshCount()
                    Toast.makeText(this, "Contacts imported", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Import failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun getFileName(uri: Uri): String {
        return uri.lastPathSegment ?: "contacts.xlsx"
    }

    private fun importCsv(lines: List<String>) {
        lines.drop(1).forEach { line ->
            val cols = line.split(",").map { it.trim().trim('"') }
            if (cols.size >= 2) addCustomer(cols[0], cols[1])
        }
    }

    private fun importExcel(input: java.io.InputStream) {
        WorkbookFactory.create(input).use { workbook ->
            val sheet = workbook.getSheetAt(0)
            for (r in 1..sheet.lastRowNum) {
                val row = sheet.getRow(r) ?: continue
                val name = row.getCell(0)?.toString()?.trim().orEmpty()
                val phone = row.getCell(1)?.toString()?.trim().orEmpty()
                addCustomer(name, phone)
            }
        }
    }

    private fun addCustomer(name: String, rawPhone: String) {
        val phone = rawPhone.filter { it.isDigit() || it == '+' }
        val digits = phone.filter { it.isDigit() }
        if (digits.length in 10..15) {
            val key = digits
            customers[key] = Customer(name.ifBlank { "Customer" }, phone)
        }
    }

    private fun loadPhoneContacts() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_CONTACTS), permissionCode)
            return
        }
        readContacts()
    }

    private fun readContacts() {
        val cursor = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER), null, null, null
        )
        cursor?.use {
            while (it.moveToNext()) {
                val name = it.getString(0) ?: "Customer"
                val phone = it.getString(1) ?: ""
                addCustomer(name, phone)
            }
        }
        refreshCount()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, results)
        if (requestCode == permissionCode && results.firstOrNull() == PackageManager.PERMISSION_GRANTED) readContacts()
    }

    private fun openWhatsApp() {
        val phone = numberBox.text.toString().filter { it.isDigit() }
        if (phone.length < 10) {
            Toast.makeText(this, "Enter one customer number with country code", Toast.LENGTH_LONG).show()
            return
        }
        val msg = Uri.encode(messageBox.text.toString().replace("{name}", "Customer"))
        val url = Uri.parse("https://wa.me/$phone?text=$msg")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url))
        } catch (_: Exception) {
            Toast.makeText(this, "No browser or WhatsApp handler found", Toast.LENGTH_LONG).show()
        }
    }

    private fun sendSms() {
        val phone = numberBox.text.toString().trim()
        val body = messageBox.text.toString()
        if (phone.isBlank() || body.isBlank()) {
            Toast.makeText(this, "Enter a phone number and message", Toast.LENGTH_LONG).show()
            return
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.SEND_SMS), permissionCode + 1)
            return
        }
        try {
            SmsManager.getDefault().sendTextMessage(phone, null, body, null, null)
            Toast.makeText(this, "SMS handed to the mobile network", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "SMS failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun showContacts() {
        val sample = customers.values.take(30).joinToString("\n") { "${it.name} — ${it.phone}" }
        preview.text = if (sample.isBlank()) "No contacts imported yet." else sample
    }

    private fun refreshCount() {
        countView.text = "Contacts available: ${customers.size}"
    }
}
