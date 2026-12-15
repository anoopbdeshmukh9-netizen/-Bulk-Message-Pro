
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
import android.widget.*

class MainActivity : Activity() {

    private lateinit var messageInput: EditText
    private lateinit var statusText: TextView

    private val contacts = ArrayList<Pair<String, String>>()
    private val selected = LinkedHashSet<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 35, 28, 25)
        }

        val title = TextView(this).apply {
            text = "Bulk Message Pro"
            textSize = 26f
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 25)
        }
        layout.addView(title)

        val subtitle = TextView(this).apply {
            text = "BULK SMS CAMPAIGN"
            textSize = 16f
            setPadding(0, 0, 0, 15)
        }
        layout.addView(subtitle)

        addButton(layout, "Select Multiple Contacts") {
            loadContacts()
        }

        addButton(layout, "Clear Selection") {
            selected.clear()
            updateStatus("Selection cleared.")
        }

        messageInput = EditText(this).apply {
            hint = "Type your campaign message..."
            minLines = 4
            gravity = Gravity.TOP
        }
        layout.addView(messageInput)

        addButton(layout, "Prepare Bulk SMS") {
            prepareBulkSms()
        }

        statusText = TextView(this).apply {
            text = "Selected contacts: 0"
            textSize = 16f
            setPadding(0, 22, 0, 0)
        }
        layout.addView(statusText)

        setContentView(
            layout,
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
                bottomMargin = 12
            }
        )
    }

    private fun loadContacts() {
        if (checkSelfPermission(android.Manifest.permission.READ_CONTACTS)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(android.Manifest.permission.READ_CONTACTS), 101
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
            updateStatus("No phone contacts found.")
            return
        }

        showContactPicker()
    }

    private fun showContactPicker() {
        val labels = contacts.map {
            "${it.first} - ${it.second}"
        }.toTypedArray()

        val checked = BooleanArray(contacts.size) {
            selected.contains(it)
        }

        AlertDialog.Builder(this)
            .setTitle("Select Contacts")
            .setMultiChoiceItems(labels, checked) { _, which, isChecked ->
                if (isChecked) selected.add(which)
                else selected.remove(which)
            }
            .setPositiveButton("Done") { _, _ ->
                updateStatus("Selected contacts: ${selected.size}")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun prepareBulkSms() {
        val message = messageInput.text.toString().trim()

        if (selected.isEmpty()) {
            updateStatus("Please select contacts first.")
            return
        }

        if (message.isBlank()) {
            updateStatus("Please enter a message.")
            return
        }

        val numbers = selected.mapNotNull {
            contacts.getOrNull(it)?.second
        }.distinct()

        if (numbers.isEmpty()) {
            updateStatus("No valid phone numbers selected.")
            return
        }

        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:${numbers.joinToString(";")}")
            putExtra("sms_body", message)
        }

        try {
            startActivity(intent)
            updateStatus("SMS composer opened for ${numbers.size} numbers.")
        } catch (e: Exception) {
            updateStatus("No SMS application found.")
        }
    }

    private fun updateStatus(message: String) {
        statusText.text = message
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
            updateStatus("Contact permission denied.")
        }
    }
}
