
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
    setContentView(createMainScreen())
}

private fun createMainScreen(): android.view.View {
    val bg = if (isDarkMode)
        android.graphics.Color.rgb(10, 14, 28)
    else
        android.graphics.Color.rgb(237, 243, 255)

    val textColor = if (isDarkMode)
        android.graphics.Color.WHITE
    else
        android.graphics.Color.rgb(25, 40, 75)

    val cardColor = if (isDarkMode)
        android.graphics.Color.rgb(25, 38, 65)
    else
        android.graphics.Color.WHITE

    val layout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(20, 24, 20, 30)
        setBackgroundColor(bg)
    }

    val scroll = ScrollView(this)
    scroll.addView(layout)

    val header = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    val brand = TextView(this).apply {
        text = "✦ BULK MESSAGE PRO"
        textSize = 21f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        setTextColor(textColor)
    }

    val brandParams = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    header.addView(brand, brandParams)

    val theme = Button(this).apply {
        text = if (isDarkMode) "☀️" else "🌙"
        textSize = 20f
        isAllCaps = false
        setOnClickListener {
            val oldPhone = phoneInput.text.toString()
            val oldMessage = messageInput.text.toString()

            isDarkMode = !isDarkMode
            setContentView(createMainScreen())

            phoneInput.setText(oldPhone)
            messageInput.setText(oldMessage)
        }
    }

    header.addView(theme)
    layout.addView(header)

    layout.addView(TextView(this).apply {
        text = "NEXT-GEN CAMPAIGN COMMAND CENTER"
        textSize = 11f
        letterSpacing = 0.15f
        setTextColor(android.graphics.Color.rgb(70, 155, 230))
        setPadding(0, 8, 0, 22)
    })

    
val dashboard = TextView(this).apply {
    text = "◈  CAMPAIGN COMMAND CENTER\n\n" +
        "CONTACTS SELECTED\n${selectedNumbers.size}\n\n" +
        "SMS BATCH SIZE\n$SMS_BATCH_SIZE"
    textSize = 18f
    typeface = android.graphics.Typeface.DEFAULT_BOLD
    setTextColor(textColor)
    setPadding(24, 28, 24, 28)

    background = android.graphics.drawable.GradientDrawable(
        android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
        intArrayOf(
            android.graphics.Color.rgb(20, 45, 85),
            android.graphics.Color.rgb(35, 75, 125),
            android.graphics.Color.rgb(35, 35, 95)
        )
    ).apply {
        cornerRadius = 32f
        setStroke(2, android.graphics.Color.rgb(75, 185, 255))
    }

    elevation = 14f
}
layout.addView(dashboard)


    addSectionTitle(layout, "◈ CONTACT CONTROL")

    addButton(layout, "＋ Select Multiple Contacts") {
        loadContacts(false)
    }

    addButton(layout, "◎ Select All Contacts") {
        loadContacts(true)
    }

    addButton(layout, "✕ Clear Selection") {
        selectedNumbers.clear()
        whatsappQueue.clear()
        whatsappIndex = 0
        updateStatus()
    }

    phoneInput = EditText(this).apply {
        hint = "Enter mobile number with country code"
        inputType = InputType.TYPE_CLASS_PHONE
        textSize = 16f
        setSingleLine(true)
        setPadding(18, 18, 18, 18)
        setTextColor(textColor)
        setHintTextColor(android.graphics.Color.GRAY)
    }
    layout.addView(phoneInput)

    messageInput = EditText(this).apply {
        hint = "Type your campaign message..."
        minLines = 4
        gravity = Gravity.TOP
        textSize = 16f
        setPadding(18, 18, 18, 18)
        setTextColor(textColor)
        setHintTextColor(android.graphics.Color.GRAY)
    }
    layout.addView(messageInput)

    addSectionTitle(layout, "✉ SMS CAMPAIGN")

    addButton(layout, "⚡ Prepare Bulk SMS") {
        prepareBulkSms()
    }

    addButton(layout, "→ Next SMS Batch") {
        openNextSmsBatch()
    }

    addSectionTitle(layout, "◉ WHATSAPP BUSINESS")

    addButton(layout, "⚡ Start WhatsApp Campaign") {
        startWhatsAppCampaign()
    }

    addButton(layout, "→ Open Next Contact") {
        openNextWhatsAppContact()
    }

    statusText = TextView(this).apply {
        text = "● Ready | Selected contacts: ${selectedNumbers.size}"
        textSize = 15f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        setTextColor(textColor)
        setPadding(20, 22, 20, 22)
        background = android.graphics.drawable.GradientDrawable().apply {
            cornerRadius = 22f
            setColor(cardColor)
        }
    }
    layout.addView(statusText)

    return scroll
}


private fun addSectionTitle(layout: LinearLayout, title: String) {
    val label = TextView(this).apply {
        text = title
        textSize = 16f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        setTextColor(android.graphics.Color.rgb(75, 190, 255))
        setPadding(18, 16, 18, 16)

        background = android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(
                android.graphics.Color.rgb(22, 40, 75),
                android.graphics.Color.rgb(35, 65, 110)
            )
        ).apply {
            cornerRadius = 22f
            setStroke(1, android.graphics.Color.rgb(65, 155, 230))
        }

        elevation = 5f
    }

    layout.addView(
        label,
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = 18
            bottomMargin = 12
        }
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
        typeface = android.graphics.Typeface.DEFAULT_BOLD

        background = android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(
                android.graphics.Color.rgb(35, 95, 220),
                android.graphics.Color.rgb(0, 190, 220),
                android.graphics.Color.rgb(100, 75, 220)
            )
        ).apply {
            cornerRadius = 28f
            setStroke(2, android.graphics.Color.rgb(100, 190, 255))
        }

        setPadding(18, 18, 18, 18)
        elevation = 10f
        stateListAnimator = null
        setOnClickListener { action() }
    }

    layout.addView(
        button,
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = 14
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
