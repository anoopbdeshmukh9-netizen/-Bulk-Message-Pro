
package com.bulkmessagepro

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.view.Gravity
import android.view.ViewGroup
import android.text.InputType
import android.widget.*

class MainActivity : Activity() {

    private lateinit var phoneInput: EditText
    private lateinit var messageInput: EditText
    private lateinit var statusText: TextView
    private var isDarkMode = false

    private val contacts = ArrayList<Pair<String, String>>()
    private val selectedNumbers = LinkedHashSet<String>()

    private var pendingSelectAll = false
    private var whatsappQueue = ArrayList<String>()
    private val SMS_BATCH_SIZE = 30
private var whatsappIndex = 0
    private var smsQueue = ArrayList<String>()
private var smsIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(24, 30, 24, 25)
    setBackgroundColor(android.graphics.Color.rgb(238, 243, 255))
        }

       val themeButton = Button(this).apply {
    text = "🌙 Dark Mode"
    textSize = 14f
    isAllCaps = false
    setOnClickListener {
        isDarkMode = !isDarkMode

        if (isDarkMode) {
            layout.setBackgroundColor(android.graphics.Color.rgb(18, 24, 40))
            text = "☀️ Light Mode"
        } else {
            layout.setBackgroundColor(android.graphics.Color.rgb(238, 243, 255))
            text = "🌙 Dark Mode"
        }
    }
}

layout.addView(themeButton)
        layout.addView(TextView(this).apply {
    text = "BULK MESSAGE PRO"
    textSize = 27f
    setTextColor(android.graphics.Color.rgb(35, 55, 110))
    typeface = android.graphics.Typeface.DEFAULT_BOLD
    gravity = Gravity.CENTER
    setPadding(0, 25, 0, 12)
})

        layout.addView(TextView(this).apply {
    text = "SMART MULTI CONTACT CAMPAIGN"
    textSize = 13f
    setTextColor(android.graphics.Color.rgb(95, 110, 145))
    gravity = Gravity.CENTER
    letterSpacing = 0.15f
    setPadding(0, 0, 0, 28)
})

        addButton(layout, "Select Multiple Contacts") {
            loadContacts(false)
        }

        addButton(layout, "Select All Contacts") {
            loadContacts(true)
        }

        addButton(layout, "Clear Selection") {
            selectedNumbers.clear()
            whatsappQueue.clear()
            whatsappIndex = 0
            updateStatus()
        }

        phoneInput = EditText(this).apply {
    hint = "Enter mobile number with country code"
    inputType = InputType.TYPE_CLASS_PHONE
    textSize = 16f
    setPadding(20, 22, 20, 22)
    setHintTextColor(android.graphics.Color.GRAY)
    setBackgroundTintList(
        android.content.res.ColorStateList.valueOf(
            android.graphics.Color.rgb(75, 100, 190)
        )
    )
}
        layout.addView(phoneInput)

        messageInput = EditText(this).apply {
    hint = "Type your campaign message..."
    minLines = 4
    gravity = Gravity.TOP
    textSize = 16f
    setPadding(20, 20, 20, 20)
    setHintTextColor(android.graphics.Color.GRAY)
    setBackgroundTintList(
        android.content.res.ColorStateList.valueOf(
            android.graphics.Color.rgb(75, 100, 190)
        )
    )
}
        layout.addView(messageInput)

        layout.addView(TextView(this).apply {
    text = "✉  SMS CAMPAIGN"
    textSize = 18f
    setTextColor(android.graphics.Color.rgb(35, 55, 110))
    typeface = android.graphics.Typeface.DEFAULT_BOLD
    setPadding(18, 20, 18, 20)
    setBackgroundColor(android.graphics.Color.rgb(210, 222, 250))
})
        addButton(layout, "Prepare Bulk SMS") {
    prepareBulkSms()
}
        addButton(layout, "Next SMS Batch") {
    openNextSmsBatch()
}

        layout.addView(TextView(this).apply {
    text = "●  WHATSAPP BUSINESS CAMPAIGN"
    textSize = 18f
    setTextColor(android.graphics.Color.rgb(35, 55, 110))
    typeface = android.graphics.Typeface.DEFAULT_BOLD
    setPadding(18, 20, 18, 20)
    setBackgroundColor(android.graphics.Color.rgb(210, 222, 250))
})
        addButton(layout, "Start WhatsApp Business Campaign") {
            startWhatsAppCampaign()
        }

        addButton(layout, "Open Next Contact") {
            openNextWhatsAppContact()
        }

        statusText = TextView(this).apply {
    text = "Selected contacts: 0"
    textSize = 16f
    setTextColor(android.graphics.Color.rgb(35, 55, 110))
    typeface = android.graphics.Typeface.DEFAULT_BOLD
    setPadding(18, 25, 18, 25)
    setBackgroundColor(android.graphics.Color.rgb(220, 230, 250))
}
        layout.addView(statusText)

        val scroll = ScrollView(this)
        scroll.addView(layout)

        setContentView(
            scroll,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }

    private fun addButton(
        layout: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
    text = label
    textSize = 15f
    isAllCaps = false
    setTextColor(android.graphics.Color.WHITE)
    setBackgroundTintList(
        android.content.res.ColorStateList.valueOf(
            android.graphics.Color.rgb(55, 85, 190)
        )
    )
    setPadding(18, 18, 18, 18)
    setOnClickListener { action() }
}

        layout.addView(
            button,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 10
            }
        )
    }

    private fun loadContacts(selectAll: Boolean = false) {

        if (checkSelfPermission(android.Manifest.permission.READ_CONTACTS)
            != PackageManager.PERMISSION_GRANTED) {

            pendingSelectAll = selectAll

            requestPermissions(
                arrayOf(android.Manifest.permission.READ_CONTACTS),
                101
            )
            return
        }

        contacts.clear()

        val cursor = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            ),
            null,
            null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        )

        cursor?.use {
            val nameIndex = it.getColumnIndex(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
            )
            val numberIndex = it.getColumnIndex(
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )

            while (it.moveToNext()) {
                val name = it.getString(nameIndex) ?: "Unknown"
                val number = it.getString(numberIndex) ?: ""

                if (number.isNotBlank()) {
                    contacts.add(Pair(name, number))
                }
            }
        }

        if (contacts.isEmpty()) {
            statusText.text = "No phone contacts found."
            return
        }

        if (selectAll) {
            selectedNumbers.clear()
            contacts.forEach {
                selectedNumbers.add(it.second)
            }
            updateStatus()
            statusText.text =
                "All ${selectedNumbers.size} contacts selected."
        } else {
            showContactPicker()
        }
    }

    private fun showContactPicker() {

        val labels = contacts.map {
            "${it.first} - ${it.second}"
        }.toTypedArray()

        val checked = BooleanArray(contacts.size) {
            selectedNumbers.contains(contacts[it].second)
        }

        AlertDialog.Builder(this)
            .setTitle("Select Multiple Contacts")
            .setMultiChoiceItems(labels, checked) { _, which, isChecked ->

                val number = contacts[which].second

                if (isChecked) {
                    selectedNumbers.add(number)
                } else {
                    selectedNumbers.remove(number)
                }
            }
            .setPositiveButton("Done") { _, _ ->
                updateStatus()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateStatus() {
        statusText.text =
            "Selected contacts: ${selectedNumbers.size}"
    }

    

private fun prepareBulkSms() {
    val message = messageInput.text.toString().trim()

    if (message.isBlank()) {
        statusText.text = "Please enter a message."
        return
    }

    if (contacts.isEmpty()) {
        statusText.text = "First tap Select All Contacts."
        return
    }

    val numbers = LinkedHashSet<String>()

    contacts.forEach {
        val number = it.second.trim()
        if (number.isNotBlank()) numbers.add(number)
    }

    val manualNumber = phoneInput.text.toString().trim()
    if (manualNumber.isNotBlank()) numbers.add(manualNumber)

    smsQueue = ArrayList(numbers)
    smsIndex = 0

    if (smsQueue.isEmpty()) {
        statusText.text = "No valid contacts found."
        return
    }

    openNextSmsBatch()
}

private fun openNextSmsBatch() {
    if (smsQueue.isEmpty()) {
        statusText.text = "Please prepare SMS first."
        return
    }

    if (smsIndex >= smsQueue.size) {
        statusText.text = "All SMS batches completed."
        return
    }

    val startIndex = smsIndex
    val endIndex = minOf(startIndex + SMS_BATCH_SIZE, smsQueue.size)
    val batch = smsQueue.subList(startIndex, endIndex).toList()
    val message = messageInput.text.toString().trim()

    try {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:${batch.joinToString(",")}")
            putExtra("sms_body", message)
        }

        startActivity(intent)

        smsIndex = endIndex

        val batchNumber = (startIndex / SMS_BATCH_SIZE) + 1

        statusText.text =
            "Batch $batchNumber opened: ${batch.size} contacts. Remaining: ${smsQueue.size - smsIndex}"

    } catch (e: Exception) {
        statusText.text = "Could not open SMS app."
    }
}

    private fun startWhatsAppCampaign() {

        val message = messageInput.text.toString().trim()

        if (message.isBlank()) {
            statusText.text = "Please enter a message."
            return
        }

        val numbers = LinkedHashSet(selectedNumbers)

        val manualNumber = phoneInput.text.toString().trim()
        if (manualNumber.isNotBlank()) {
            numbers.add(manualNumber)
        }

        if (numbers.isEmpty()) {
            statusText.text = "Please select contacts or enter a number."
            return
        }

        whatsappQueue = ArrayList(numbers)
        whatsappIndex = 0

        statusText.text =
            "WhatsApp campaign ready: ${whatsappQueue.size} contacts."

        openNextWhatsAppContact()
    }

    private fun openNextWhatsAppContact() {

        if (whatsappQueue.isEmpty()) {
            statusText.text = "Start a WhatsApp campaign first."
            return
        }

        if (whatsappIndex >= whatsappQueue.size) {
            statusText.text = "Campaign contact list completed."
            return
        }

        val number = whatsappQueue[whatsappIndex]
        val cleanNumber = number.filter { it.isDigit() }
        val message = messageInput.text.toString().trim()

        if (cleanNumber.isBlank() || message.isBlank()) {
            statusText.text = "Invalid number or empty message."
            return
        }

        try {
            val url =
                "https://wa.me/$cleanNumber?text=${Uri.encode(message)}"

            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse(url)
            ).apply {
                setPackage("com.whatsapp.w4b")
            }

            startActivity(intent)

            whatsappIndex++

            statusText.text =
                "Opened contact ${whatsappIndex} of ${whatsappQueue.size}. Send manually, then return and tap Open Next Contact."

        } catch (e: Exception) {
            statusText.text =
                "WhatsApp Business could not be opened. Check that it is installed."
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        )

        if (requestCode == 101 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            val selectAll = pendingSelectAll
            pendingSelectAll = false
            loadContacts(selectAll)
        } else {
            statusText.text = "Contact permission denied."
        }
    }
}
