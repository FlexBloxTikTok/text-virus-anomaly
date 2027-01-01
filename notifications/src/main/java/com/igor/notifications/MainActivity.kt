package com.igor.notifications

import android.Manifest
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.PorterDuff
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private val channelSoundId = "igor_custom_notifications_sound"
    private val channelSilentId = "igor_custom_notifications_silent"
    private val requestNotifications = 701
    private val pickImage = 702
    private lateinit var titleInput: EditText
    private lateinit var messageInput: EditText
    private lateinit var soundCheck: CheckBox
    private lateinit var speakCheck: CheckBox
    private lateinit var imageStatus: TextView
    private var imageUri: Uri? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var startupTone: ToneGenerator? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        createChannel()
        playCorruptedStartupSound()
        buildCodeGate()
    }

    private fun playCorruptedStartupSound() {
        try {
            startupTone = ToneGenerator(AudioManager.STREAM_MUSIC, 25)
            startupTone?.startTone(ToneGenerator.TONE_DTMF_1, 100)
            mainHandler.postDelayed({ startupTone?.startTone(ToneGenerator.TONE_DTMF_9, 90) }, 125)
            mainHandler.postDelayed({ startupTone?.startTone(ToneGenerator.TONE_DTMF_3, 130) }, 250)
            mainHandler.postDelayed({ startupTone?.release(); startupTone = null }, 430)
        } catch (_: Exception) {
            startupTone?.release()
            startupTone = null
        }
    }

    private fun buildCodeGate() {
        val root = FrameLayout(this).apply {
            setBackgroundColor(0xFFEFECE5.toInt())
        }
        // Inverted cow artwork with offset red/cyan ghost layers for a glitch look.
        val ghostCyan = ImageView(this).apply {
            setImageResource(R.drawable.pebble_icon)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setColorFilter(0xFF00AEBB.toInt(), PorterDuff.Mode.SRC_ATOP)
            alpha = 0.20f
            translationX = dp(7).toFloat()
        }
        val ghostRed = ImageView(this).apply {
            setImageResource(R.drawable.pebble_icon)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setColorFilter(0xFFE34255.toInt(), PorterDuff.Mode.SRC_ATOP)
            alpha = 0.18f
            translationX = -dp(7).toFloat()
        }
        val cow = ImageView(this).apply {
            setImageResource(R.drawable.pebble_icon)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            alpha = 0.62f
            colorFilter = ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
                -1f, 0f, 0f, 0f, 255f,
                0f, -1f, 0f, 0f, 255f,
                0f, 0f, -1f, 0f, 255f,
                0f, 0f, 0f, 1f, 0f
            )))
        }
        root.addView(ghostCyan, FrameLayout.LayoutParams(-1, -1))
        root.addView(ghostRed, FrameLayout.LayoutParams(-1, -1))
        root.addView(cow, FrameLayout.LayoutParams(-1, -1))
        // Gentle horizontal RGB-channel drift creates a glitch effect without strobing.
        ghostCyan.animate().translationX(-dp(7).toFloat()).setDuration(850).withEndAction {
            ghostCyan.animate().translationX(dp(7).toFloat()).setDuration(850).start()
        }.start()
        ghostRed.animate().translationX(dp(7).toFloat()).setDuration(950).withEndAction {
            ghostRed.animate().translationX(-dp(7).toFloat()).setDuration(950).start()
        }.start()

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(28), dp(28), dp(28), dp(28))
        }
        val heading = TextView(this).apply {
            text = "// ACCESS CORRUPTED //"
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(0xFF171717.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        val subtitle = TextView(this).apply {
            text = "ENTER ACCESS CODE TO CONTINUE"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(0xFF343434.toInt())
            setPadding(0, dp(16), 0, dp(18))
        }
        val codeInput = EditText(this).apply {
            hint = "4-digit code"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
            setSingleLine(true)
            gravity = Gravity.CENTER
            textSize = 22f
            setTextColor(0xFF171717.toInt())
            setHintTextColor(0xFF555555.toInt())
            setPadding(dp(14), dp(14), dp(14), dp(14))
            setBackgroundColor(0xFFF8F8F8.toInt())
        }
        val unlock = Button(this).apply {
            text = "UNLOCK"
            isAllCaps = false
            textSize = 16f
            setOnClickListener {
                if (codeInput.text.toString() == "0987") {
                    buildScreen()
                } else {
                    codeInput.error = "Incorrect code"
                    codeInput.text.clear()
                }
            }
        }
        content.addView(heading, LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT))
        content.addView(subtitle, LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT))
        content.addView(codeInput, LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT))
        content.addView(unlock, LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(14) })
        root.addView(content, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(18))
            setBackgroundColor(0xFF080D18.toInt())
        }
        val scroll = android.widget.ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(18))
        }

        val topLine = TextView(this).apply {
            text = "IGOR SYSTEMS  /  NOTIFICATION ENGINE                         v4.8.1"
            textSize = 10f
            setTextColor(0xFF48D9D0.toInt())
            typeface = android.graphics.Typeface.MONOSPACE
        }
        content.addView(topLine)
        val heading = TextView(this).apply {
            text = "NOTIFICATION\\nCONTROL CENTRE"
            textSize = 28f
            setTextColor(0xFFF3F6FF.toInt())
            setTypeface(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
            setPadding(0, dp(10), 0, dp(4))
        }
        content.addView(heading)
        val status = TextView(this).apply {
            text = "● ENGINE ONLINE     /     ANDROID BRIDGE ACTIVE     /     ACCESS LEVEL: 04"
            textSize = 10f
            setTextColor(0xFF65D69B.toInt())
            typeface = android.graphics.Typeface.MONOSPACE
            setPadding(0, 0, 0, dp(14))
        }
        content.addView(status)

        content.addView(sectionHeader("01  /  PAYLOAD CONFIGURATION"))
        titleInput = EditText(this).apply {
            hint = "Notification title"
            setSingleLine(true)
            textSize = 15f
            setTextColor(0xFFEAF0FF.toInt())
            setHintTextColor(0xFF71809B.toInt())
            typeface = android.graphics.Typeface.MONOSPACE
            setPadding(dp(13), dp(12), dp(13), dp(12))
            setBackgroundColor(0xFF182338.toInt())
        }
        content.addView(titleInput, fieldParams())
        messageInput = EditText(this).apply {
            hint = "Enter message payload..."
            minLines = 4
            maxLines = 6
            textSize = 14f
            gravity = Gravity.TOP
            setTextColor(0xFFEAF0FF.toInt())
            setHintTextColor(0xFF71809B.toInt())
            typeface = android.graphics.Typeface.MONOSPACE
            setPadding(dp(13), dp(12), dp(13), dp(12))
            setBackgroundColor(0xFF182338.toInt())
        }
        content.addView(messageInput, fieldParams())
        content.addView(microLabel("STRING / UTF-8     •     TITLE LIMIT: ANDROID CONTROLLED"))
        content.addView(microLabel("BODY DATA / MULTI-LINE     •     EMPTY PAYLOADS REJECTED"))

        content.addView(sectionHeader("02  /  DELIVERY PARAMETERS"))
        val deliveryPanel = panel()
        soundCheck = CheckBox(this).apply {
            text = "AUDIO OUTPUT / notification sound"
            isChecked = true
            textSize = 13f
            setTextColor(0xFFEAF0FF.toInt())
            buttonTintList = android.content.res.ColorStateList.valueOf(0xFF48D9D0.toInt())
        }
        speakCheck = CheckBox(this).apply {
            text = "TTS SUBSYSTEM / read message aloud"
            isChecked = false
            textSize = 13f
            setTextColor(0xFFEAF0FF.toInt())
            buttonTintList = android.content.res.ColorStateList.valueOf(0xFF48D9D0.toInt())
        }
        deliveryPanel.addView(soundCheck)
        deliveryPanel.addView(speakCheck)
        deliveryPanel.addView(microLabel("CHANNEL ROUTING: SOUND or SILENT"))
        content.addView(deliveryPanel, fieldParams())

        content.addView(sectionHeader("03  /  MEDIA ATTACHMENT"))
        val mediaPanel = panel()
        val imageButton = Button(this).apply {
            text = "SELECT IMAGE / GIF  >"
            isAllCaps = false
            setTextColor(0xFF48D9D0.toInt())
            setBackgroundColor(0xFF22334D.toInt())
            typeface = android.graphics.Typeface.MONOSPACE
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "image/*"
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                }
                startActivityForResult(intent, pickImage)
            }
        }
        mediaPanel.addView(imageButton, LinearLayout.LayoutParams(-1, dp(48)))
        imageStatus = TextView(this).apply {
            text = "ATTACHMENT: NONE"
            textSize = 11f
            setTextColor(0xFF9BAAC3.toInt())
            typeface = android.graphics.Typeface.MONOSPACE
            setPadding(0, dp(8), 0, dp(4))
        }
        mediaPanel.addView(imageStatus)
        mediaPanel.addView(microLabel("SUPPORTED INPUT: IMAGE/*     /     GIF PREVIEW: STATIC"))
        content.addView(mediaPanel, fieldParams())

        content.addView(sectionHeader("04  /  DIAGNOSTICS"))
        val diagnostics = panel()
        diagnostics.addView(microLabel("ENGINE       [ READY ]"))
        diagnostics.addView(microLabel("PERMISSION   [ REQUESTED WHEN REQUIRED ]"))
        diagnostics.addView(microLabel("TRANSPORT    [ ANDROID NOTIFICATION MANAGER ]"))
        diagnostics.addView(microLabel("ENCRYPTION   [ NOT APPLICABLE / LOCAL DEMO ]"))
        content.addView(diagnostics, fieldParams())

        val send = Button(this).apply {
            text = "EXECUTE  /  SEND NOTIFICATION"
            textSize = 14f
            isAllCaps = false
            typeface = android.graphics.Typeface.MONOSPACE
            setTextColor(0xFF07121B.toInt())
            setBackgroundColor(0xFF48D9D0.toInt())
            setPadding(dp(12), dp(15), dp(12), dp(15))
            setOnClickListener { sendNotification() }
        }
        content.addView(send, fieldParams())
        content.addView(microLabel("END OF CONFIGURATION  //  CHECK PAYLOAD BEFORE EXECUTION"))
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun sectionHeader(value: String): TextView = TextView(this).apply {
        text = value
        textSize = 12f
        setTextColor(0xFF48D9D0.toInt())
        typeface = android.graphics.Typeface.MONOSPACE or android.graphics.Typeface.BOLD
        setPadding(0, dp(18), 0, dp(7))
    }

    private fun microLabel(value: String): TextView = TextView(this).apply {
        text = value
        textSize = 10f
        setTextColor(0xFF91A2BD.toInt())
        typeface = android.graphics.Typeface.MONOSPACE
        setPadding(0, dp(4), 0, dp(4))
    }

    private fun panel(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), dp(10), dp(12), dp(10))
        setBackgroundColor(0xFF111C2D.toInt())
    }

    private fun label(value: String): TextView = TextView(this).apply {
        text = value
        textSize = 14f
        setTextColor(0xFF536078.toInt())
        setPadding(0, dp(10), 0, dp(10))
    }

    private fun fieldParams() = LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(10)
        bottomMargin = dp(8)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val soundChannel = NotificationChannel(channelSoundId, "Custom notifications (sound)", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Custom notifications with sound"
                enableVibration(true)
                setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI, null)
            }
            val silentChannel = NotificationChannel(channelSilentId, "Custom notifications (silent)", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Custom notifications without sound"
                setSound(null, null)
                enableVibration(false)
            }
            manager.createNotificationChannel(soundChannel)
            manager.createNotificationChannel(silentChannel)
        }
    }

    private fun sendNotification() {
        val title = titleInput.text.toString().trim().ifEmpty { "Igor Notifications" }
        val message = messageInput.text.toString().trim()
        if (message.isEmpty()) {
            messageInput.error = "Write a message first"
            return
        }
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), requestNotifications)
            return
        }
        postNotification(title, message)
    }

    private fun postNotification(title: String, message: String) {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, if (soundCheck.isChecked) channelSoundId else channelSilentId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        builder.setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(Notification.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_MESSAGE)
            .setPriority(Notification.PRIORITY_HIGH)
        if (!soundCheck.isChecked && Build.VERSION.SDK_INT < Build.VERSION_CODES.O) builder.setSound(null)
        imageUri?.let { uri ->
            try {
                contentResolver.openInputStream(uri)?.use { stream ->
                    val bitmap = BitmapFactory.decodeStream(stream)
                    if (bitmap != null) builder.setLargeIcon(bitmap).setStyle(
                        Notification.BigPictureStyle().bigPicture(bitmap).setBigContentTitle(title).setSummaryText(message)
                    )
                }
            } catch (_: Exception) { }
        }
        manager.notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), builder.build())
        if (speakCheck.isChecked) {
            val engine = tts
            if (ttsReady && engine != null) engine.speak("$title. $message", TextToSpeech.QUEUE_FLUSH, null, "igor-notification")
            else Toast.makeText(this, "Speech engine is still starting. Try again in a moment.", Toast.LENGTH_SHORT).show()
        }
        Toast.makeText(this, "Notification sent!", Toast.LENGTH_SHORT).show()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            tts?.language = Locale.getDefault()
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickImage && resultCode == RESULT_OK) {
            imageUri = data?.data
            imageStatus.text = if (imageUri == null) "No image selected" else "Picture/GIF selected ✓"
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        startupTone?.release()
        startupTone = null
        super.onDestroy()
    }
}
