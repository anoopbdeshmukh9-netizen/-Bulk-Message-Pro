
package com.bulkmessagepro

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.content.pm.PackageManager
import android.provider.ContactsContract
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    private lateinit var phoneInput: EditText
    private lateinit var messageInput: EditText
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 35, 28, 20)
        }

        val title = TextView(this).apply {
            text = "Bulk Message Pro"
            textSize = 26f
            setPadding(0, 0, 0, 24)
        }
        layout.addView(title)

        phoneInput = EditText(this).apply {
            hint = "Enter mobile number with country code"
            inputType = 3
        }
        layout.addView(phoneInput)

        messageInput = EditText(this).apply {
            hint = "Type your message here"
            minLines = 4
            gravity = 48
        }
        layout.addView(messageInput)

        addButton(layout, "Open WhatsApp") {
            val number = phoneInput.text.toString().filter { it.isDigit() }
            val message = messageInput.text.toString()

            if (number.isBlank() || message.isBlank()) {
                statusText.text = "Enter number and message first."
            } else {
                val url = "https://wa.me/$number?text=${Uri.encode(message)}"
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        }

        addButton(layout, "Open SMS") {
            val number = phoneInput.text.toString()
            val message = messageInput.text.toString()

            if (number.isBlank() || message.isBlank()) {
                statusText.text = "Enter number and message first."
            } else {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("smsto:$number")
                    putExtra("sms_body", message)
                }
                startActivity(intent)
            }
        }

        addButton(layout, "Read Phone Contacts") {
            if (checkSelfPermission(android.Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED) {
                showContactCount()
            } else {
                requestPermissions(
                    arrayOf(android.Manifest.permission.READ_CONTACTS), 101
                )
            }
        }

        statusText = TextView(this).apply {
            text = "Ready"
            textSize = 16f
            setPadding(0, 20, 0, 0)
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
        layout.addView(button)
    }

    private fun showContactCount() {
        val cursor = contentResolver.query(
            ContactsContract.Contacts.CONTENT_URI,
            arrayOf(ContactsContract.Contacts._ID),
            null, null, null
        )

        val count = cursor?.count ?: 0
        cursor?.close()
        statusText.text = "Contacts found: $count"
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 101 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            showContactCount()
        } else {
            statusText.text = "Contact permission not granted."
        }
    }
}
