
package com.bulkmessagepro

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.content.pm.PackageManager
import android.provider.ContactsContract
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    private lateinit var root: LinearLayout
    private lateinit var status: TextView
    private lateinit var phone: EditText
    private lateinit var message: EditText
    private lateinit var contactCount: TextView
    private var dark = true

    private val blue = Color.rgb(91, 105, 245)
    private val green = Color.rgb(27, 175, 120)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showDashboard()
    }

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 22): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun text(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun showDashboard() {
        val bg = if (dark) Color.rgb(17, 20, 38) else Color.rgb(243, 245, 252)
        val card = if (dark) Color.rgb(34, 39, 62) else Color.WHITE
        val fg = if (dark) Color.WHITE else Color.rgb(30, 35, 55)
        val muted = if (dark) Color.rgb(174, 183, 205) else Color.GRAY

        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility =
            if (dark) 0 else View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(25), dp(20), dp(25))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        heading.addView(text("BULK MESSAGE PRO", 12f, blue, true))
        heading.addView(text("Your Smart Workspace", 23f, fg, true))
        header.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))

        val themeButton = Button(this).apply {
            text = if (dark) "☀ Light" else "☾ Dark"
            setTextColor(fg)
            background = rounded(card, 18)
            setOnClickListener {
                dark = !dark
                showDashboard()
            }
        }
        header.addView(themeButton)
        content.addView(header)

        val subtitle = text("Manage your messaging campaigns", 13f, muted)
        subtitle.setPadding(0, dp(8), 0, dp(22))
        content.addView(subtitle)

        val overview = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(
                if (dark) Color.rgb(55, 64, 112)
                else Color.rgb(225, 231, 255), 24
            )
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        overview.addView(text("CAMPAIGN OVERVIEW", 12f,
            if (dark) Color.WHITE else blue, true))

        contactCount = text("Contacts: Not loaded", 21f,
            if (dark) Color.WHITE else Color.rgb(35, 45, 90), true)
        contactCount.setPadding(0, dp(12), 0, dp(5))
        overview.addView(contactCount)
        overview.addView(text("Your messaging activity starts here.",
            12f, if (dark) Color.LTGRAY else Color.DKGRAY))

        content.addView(overview, margin(0, 0, 0, 22))

        content.addView(text("QUICK ACTIONS", 13f, muted, true))
        content.addView(actionCard("✉", "SMS MESSAGING",
            "Create and send an SMS", blue, card, fg, muted) {
            openSms()
        }, margin(0, 12, 0, 10))

        content.addView(actionCard("●", "WHATSAPP",
            "Open WhatsApp message", green, card, fg, muted) {
            openWhatsApp()
        }, margin(0, 0, 0, 10))

        content.addView(actionCard("♙", "CONTACT MANAGER",
            "Check contacts on your phone", Color.rgb(150, 105, 230),
            card, fg, muted) {
            readContacts()
        }, margin(0, 0, 0, 22))

        content.addView(text("COMPOSE MESSAGE", 13f, muted, true))

        phone = EditText(this).apply {
            hint = "Mobile number with country code"
            setSingleLine(true)
            inputType = 3
            setTextColor(fg)
            setHintTextColor(muted)
            background = rounded(card, 16)
            setPadding(dp(15), dp(12), dp(15), dp(12))
        }
        content.addView(phone, margin(0, 12, 0, 10))

        message = EditText(this).apply {
            hint = "Type your message here..."
            minLines = 4
            gravity = Gravity.TOP
            setTextColor(fg)
            setHintTextColor(muted)
            background = rounded(card, 16)
            setPadding(dp(15), dp(15), dp(15), dp(15))
        }
        content.addView(message, margin(0, 0, 0, 12))

        val sendRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val sms = Button(this).apply {
            text = "Open SMS"
            setTextColor(Color.WHITE)
            background = rounded(blue, 16)
            setOnClickListener { openSms() }
        }
        sendRow.addView(sms, LinearLayout.LayoutParams(0, dp(52), 1f))

        val wa = Button(this).apply {
            text = "WhatsApp"
            setTextColor(Color.WHITE)
            background = rounded(green, 16)
            setOnClickListener { openWhatsApp() }
        }
        val waParams = LinearLayout.LayoutParams(0, dp(52), 1f)
        waParams.marginStart = dp(10)
        sendRow.addView(wa, waParams)

        content.addView(sendRow)

        status = text("● Ready to use", 13f, muted)
        status.setPadding(0, dp(20), 0, dp(10))
        content.addView(status)

        content.addView(text(
            "Bulk Message Pro  •  Smart Communication",
            11f, muted
        ).apply { gravity = Gravity.CENTER })

        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun margin(l: Int, t: Int, r: Int, b: Int) =
        LinearLayout.LayoutParams(-1, -2).apply {
            setMargins(dp(l), dp(t), dp(r), dp(b))
        }

    private fun actionCard(
        icon: String,
        title: String,
        description: String,
        accent: Int,
        card: Int,
        fg: Int,
        muted: Int,
        action: () -> Unit
    ): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(card, 20)
            setPadding(dp(16), dp(17), dp(12), dp(17))
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        val symbol = TextView(this).apply {
            text = icon
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(accent)
            background = rounded(
                if (dark) Color.rgb(48, 54, 80)
                else Color.rgb(239, 241, 255), 15
            )
        }
        box.addView(symbol, LinearLayout.LayoutParams(dp(52), dp(52)))

        val labels = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), 0, 0, 0)
        }
        labels.addView(text(title, 14f, fg, true))
        labels.addView(text(description, 11f, muted))
        box.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        box.addView(text("›", 27f, accent, true))

        return box
    }

    private fun openWhatsApp() {
        val number = phone.text.toString().filter { it.isDigit() }
        val msg = message.text.toString()

        if (number.isBlank() || msg.isBlank()) {
            status.text = "Enter mobile number and message first."
            return
        }

        try {
            val url = "https://wa.me/$number?text=${Uri.encode(msg)}"
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            status.text = "WhatsApp could not be opened."
        }
    }

    private fun openSms() {
        val number = phone.text.toString()
        val msg = message.text.toString()

        if (number.isBlank() || msg.isBlank()) {
            status.text = "Enter mobile number and message first."
            return
        }

        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$number")
            putExtra("sms_body", msg)
        }
        startActivity(intent)
    }

    private fun readContacts() {
        if (checkSelfPermission(android.Manifest.permission.READ_CONTACTS)
            == PackageManager.PERMISSION_GRANTED) {
            showContactCount()
        } else {
            requestPermissions(
                arrayOf(android.Manifest.permission.READ_CONTACTS), 101
            )
        }
    }

    private fun showContactCount() {
        val cursor = contentResolver.query(
            ContactsContract.Contacts.CONTENT_URI,
            arrayOf(ContactsContract.Contacts._ID),
            null, null, null
        )
        val count = cursor?.count ?: 0
        cursor?.close()
        contactCount.text = "Contacts: $count"
        status.text = "● Contacts loaded successfully"
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101 && grantResults.isNotEmpty()
            && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            showContactCount()
        } else if (requestCode == 101) {
            status.text = "Contact permission not granted."
        }
    }
}
