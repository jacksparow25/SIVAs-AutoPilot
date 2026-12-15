package com.siva.autopilot

import android.Manifest
import android.app.TimePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : android.app.Activity() {
    private lateinit var list: LinearLayout
    private lateinit var nameInput: EditText
    private lateinit var payloadInput: EditText
    private lateinit var actionSpinner: Spinner
    private lateinit var repeatCheck: CheckBox
    private var hour = 8
    private var minute = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermission()
        buildScreen()
        handleCopyIntent()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 28, 28, 24)
            setBackgroundColor(0xFFF4F6FA.toInt())
        }
        val title = TextView(this).apply {
            text = "SIVA's AutoPilot"
            textSize = 27f; setTextColor(0xFF14213D.toInt()); typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        root.addView(title)
        root.addView(TextView(this).apply {
            text = "Android automation • Schedule • Actions"
            textSize = 13f; setTextColor(0xFF657080.toInt())
            setPadding(0, 4, 0, 20)
        })
        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        nameInput = EditText(this).apply { hint = "Automation name (e.g. Claude continuation)" }
        form.addView(nameInput)
        val timeButton = Button(this).apply { text = "Time: 08:00" }
        timeButton.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                hour = h; minute = m
                timeButton.text = "Time: %02d:%02d".format(h, m)
            }, hour, minute, true).show()
        }
        form.addView(timeButton)
        repeatCheck = CheckBox(this).apply { text = "Repeat every day" }
        form.addView(repeatCheck)
        actionSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Notification", "Open website", "Open app", "Copy prompt"))
        }
        form.addView(actionSpinner)
        payloadInput = EditText(this).apply {
            hint = "Message, URL, app package name or prompt"
            minLines = 2; gravity = android.view.Gravity.TOP
        }
        form.addView(payloadInput)
        val add = Button(this).apply {
            text = "＋  SAVE AUTOMATION"
            setOnClickListener { addTask() }
        }
        form.addView(add)
        root.addView(form)

        root.addView(TextView(this).apply {
            text = "YOUR AUTOMATIONS"; textSize = 13f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setTextColor(0xFF657080.toInt()); setPadding(0, 22, 0, 8)
        })
        val scroll = ScrollView(this)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val history = Button(this).apply {
            text = "VIEW EXECUTION HISTORY"
            setOnClickListener { showHistory() }
        }
        root.addView(history)
        setContentView(root)
        renderTasks()
    }

    private fun addTask() {
        val name = nameInput.text.toString().trim().ifBlank { "My automation" }
        val action = when (actionSpinner.selectedItemPosition) {
            1 -> "OPEN_URL"; 2 -> "OPEN_APP"; 3 -> "COPY_PROMPT"; else -> "NOTIFY"
        }
        val task = AutomationTask(
            name = name, hour = hour, minute = minute, repeatDaily = repeatCheck.isChecked,
            action = action, payload = payloadInput.text.toString()
        )
        val tasks = TaskStore.all(this)
        tasks.add(task)
        TaskStore.save(this, tasks)
        TaskScheduler.schedule(this, task)
        nameInput.setText(""); payloadInput.setText("")
        Toast.makeText(this, "Automation saved", Toast.LENGTH_SHORT).show()
        renderTasks()
    }

    private fun renderTasks() {
        if (!::list.isInitialized) return
        list.removeAllViews()
        TaskStore.all(this).forEach { task ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; setPadding(16, 14, 16, 14)
                setBackgroundColor(0xFFFFFFFF.toInt())
            }
            card.addView(TextView(this).apply {
                text = task.name; textSize = 17f; typeface = android.graphics.Typeface.DEFAULT_BOLD
                setTextColor(0xFF14213D.toInt())
            })
            card.addView(TextView(this).apply {
                text = "%02d:%02d • %s • %s".format(task.hour, task.minute,
                    if (task.repeatDaily) "Daily" else "One time",
                    if (task.enabled) task.action else "Disabled")
                textSize = 12f; setTextColor(0xFF657080.toInt())
            })
            val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            val toggle = Button(this).apply {
                text = if (task.enabled) "Disable" else "Enable"
                setOnClickListener {
                    val updated = TaskStore.all(this@MainActivity).map {
                        if (it.id == task.id) it.copy(enabled = !it.enabled) else it
                    }
                    TaskStore.save(this@MainActivity, updated)
                    updated.firstOrNull { it.id == task.id }?.let { TaskScheduler.schedule(this@MainActivity, it) }
                    renderTasks()
                }
            }
            val delete = Button(this).apply {
                text = "Delete"
                setOnClickListener {
                    TaskScheduler.cancel(this@MainActivity, task.id)
                    TaskStore.save(this@MainActivity, TaskStore.all(this@MainActivity).filterNot { it.id == task.id })
                    renderTasks()
                }
            }
            controls.addView(toggle); controls.addView(delete)
            card.addView(controls)
            val lp = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 12 }
            list.addView(card, lp)
        }
        if (list.childCount == 0) list.addView(TextView(this).apply {
            text = "No automations yet. Create your first scheduled task above."
            setTextColor(0xFF657080.toInt()); setPadding(8, 12, 8, 12)
        })
    }

    private fun handleCopyIntent() {
        val prompt = intent.getStringExtra("copy_prompt") ?: return
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("AutoPilot prompt", prompt))
        Toast.makeText(this, "Prompt copied to clipboard", Toast.LENGTH_LONG).show()
        intent.removeExtra("copy_prompt")
    }

    private fun showHistory() {
        val lines = TaskStore.history(this).lines().filter { it.isNotBlank() }
        val body = if (lines.isEmpty()) "No task history yet." else lines.joinToString("\n") {
            val parts = it.split("|", limit = 2)
            if (parts.size == 2) {
                val time = runCatching { SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date(parts[0].toLong())) }.getOrDefault("")
                "$time  ${parts[1]}"
            } else it
        }
        android.app.AlertDialog.Builder(this).setTitle("Execution history").setMessage(body)
            .setPositiveButton("Close", null).show()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
    }
}
