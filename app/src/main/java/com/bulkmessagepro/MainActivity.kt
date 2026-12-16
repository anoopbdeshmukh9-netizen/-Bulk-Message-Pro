
package com.bulkmessagepro

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.content.pm.PackageManager
import android.provider.ContactsContract
import android.view.Gravity
import android.view.ViewGroup
import android.text.InputType
import android.widget.*

class MainActivity : Activity() {

    private lateinit var phoneInput: EditText
    private lateinit var messageInput: EditText
    private lateinit var statusText: TextView

    private val contacts = ArrayList<Pair<String, String>>()
    private val selectedNumbers = LinkedHashSet<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 30, 28, 25)
        }

        val title = TextView(this).apply {
            text = "Bulk Message Pro"
            textSize = 26f
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 20)
        }
        layout.addView(title)

        val subtitle = TextView(this).apply {
            text = "MULTI CONTACT CAMPAIGN"
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 20)
        }
        layout.addView(subtitle)

        addButton(layout, "Select Multiple Contacts") {
            loadContacts()
        }

        addButton(layout, "Select All Contacts") {
            loadContacts(true)
        }

        addButton(layout, "Clear Selection") {
            selectedNumbers.clear()
            updateStatus()
        }

        phoneInput = EditText(this).apply {
            hint = "Enter mobile number with country code"
            inputType = InputType.TYPE_CLASS_PHONE
        }
        layout.addView(phoneInput)

        messageInput = EditText(this).apply {
            hint = "Type your campaign message..."
            minLines = 4
            gravity = Gravity.TOP
        }
        layout.addView(messageInput)

        addButton(layout, "Prepare Bulk SMS") {
            prepareBulkSms()
        }

        addButton(layout, "Open WhatsApp") {
            openWhatsApp()
        }

        statusText = TextView(this).apply {
            text = "Selected contacts: 0"
            textSize = 16f
            setPadding(0, 20, 0, 0)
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
            contacts.forEach {
                selectedNumbers.add(it.second)
            }
            updateStatus()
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

        val numbers = LinkedHashSet(selectedNumbers)

        val manualNumber = phoneInput.text.toString().trim()
        if (manualNumber.isNotBlank()) {
            numbers.add(manualNumber)
        }

        if (numbers.isEmpty()) {
            statusText.text = "Please select contacts or enter a number."
            return
        }

        if (message.isBlank()) {
            statusText.text = "Please enter a message."
            return
        }

        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse(
                    "smsto:${numbers.joinToString(";")}"
                )
                putExtra("sms_body", message)
            }

            startActivity(intent)
            statusText.text =
                "SMS composer opened for ${numbers.size} numbers."

        } catch (e: Exception) {
            statusText.text = "No SMS application found."
        }
    }

    private fun openWhatsApp() {

        val message = messageInput.text.toString().trim()

        val number = if (selectedNumbers.size == 1) {
            selectedNumbers.first()
        } else if (selectedNumbers.isEmpty()) {
            phoneInput.text.toString().trim()
        } else {
            statusText.text =
                "Select only one contact for WhatsApp."
            return
        }

        val cleanNumber = number.filter { it.isDigit() }

        if (cleanNumber.isBlank() || message.isBlank()) {
            statusText.text = "Enter one number and a message."
            return
        }

        try {
            val url =
                "https://wa.me/$cleanNumber?text=${Uri.encode(message)}"

            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            )

            statusText.text = "Opening WhatsApp..."

        } catch (e: Exception) {
            statusText.text = "Unable to open WhatsApp."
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
            loadContacts()
        } else {
            statusText.text = "Contact permission denied."
        }
    }
}
