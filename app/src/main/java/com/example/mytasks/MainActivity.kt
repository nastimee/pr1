package com.example.mytasks

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private data class Task(val title: String, val description: String, val time: String,
                            val priority: String, val progress: Int, val color: Int, var done: Boolean = false)

    private val tasks = mutableListOf(
        Task("Провести дизайн-ревью", "Разобрать макеты обновления", "10:00", "Высокий", 65, Color.rgb(226, 75, 110)),
        Task("Написать unit-тесты", "Покрыть код-модуль", "12:30", "Средний", 25, Color.rgb(225, 180, 53)),
        Task("Встреча с клиентом", "Презентация результатов", "15:00", "Высокий", 0, Color.rgb(226, 75, 110)),
        Task("Подготовить отчёт", "Собрать итоги недели", "17:00", "Низкий", 0, Color.rgb(75, 174, 121)),
        Task("Проверить почту", "Ответить на важные письма", "18:00", "Низкий", 0, Color.rgb(75, 174, 121), true)
    )
    private var selectedStatus = "Сегодня"
    private var selectedPriority = "Все"
    private lateinit var taskList: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        taskList = findViewById(R.id.taskList)
        setupTabs()
        findViewById<TextView>(R.id.btnAdd).setOnClickListener { showAddDialog() }
        renderTasks()
    }

    private fun setupTabs() {
        val status = mapOf("Сегодня" to R.id.tabToday, "Планы" to R.id.tabPlans, "Готово" to R.id.tabDone)
        status.forEach { (name, id) -> findViewById<TextView>(id).setOnClickListener { selectedStatus = name; updateTabs(status); renderTasks() } }
        updateTabs(status)
        val filters = mapOf("Все" to R.id.filterAll, "Высокий" to R.id.filterHigh, "Средний" to R.id.filterMedium, "Низкий" to R.id.filterLow)
        filters.forEach { (name, id) -> findViewById<TextView>(id).setOnClickListener { selectedPriority = name; updateFilters(filters); renderTasks() } }
        updateFilters(filters)
    }

    private fun updateTabs(items: Map<String, Int>) = items.forEach { (name, id) ->
        val view = findViewById<TextView>(id)
        val active = name == selectedStatus
        view.setBackgroundResource(if (active) R.drawable.bg_pill_selected else android.R.color.transparent)
        view.setTextColor(if (active) Color.WHITE else getColor(R.color.muted))
    }

    private fun updateFilters(items: Map<String, Int>) = items.forEach { (name, id) ->
        val view = findViewById<TextView>(id)
        val active = name == selectedPriority
        view.setBackgroundResource(if (active) R.drawable.bg_pill_selected else android.R.color.transparent)
        view.setTextColor(if (active) Color.WHITE else getColor(R.color.muted))
    }

    private fun renderTasks() {
        taskList.removeAllViews()
        val visible = tasks.filter { task ->
            val statusMatch = when (selectedStatus) { "Готово" -> task.done; "Планы" -> !task.done; else -> !task.done }
            statusMatch && (selectedPriority == "Все" || task.priority == selectedPriority)
        }
        visible.forEach { task -> taskList.addView(createTaskCard(task)) }
        if (visible.isEmpty()) {
            val empty = TextView(this).apply { text = "Нет задач в этой категории"; setTextColor(getColor(R.color.muted)); gravity = Gravity.CENTER; setPadding(12, 30, 12, 30) }
            taskList.addView(empty)
        }
        val completed = tasks.count { it.done }
        findViewById<TextView>(R.id.tvProgress).text = "${completed * 100 / tasks.size}%"
        findViewById<ProgressBar>(R.id.dayProgress).progress = completed * 100 / tasks.size
    }

    private fun createTaskCard(task: Task): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = rounded(Color.WHITE, dp(18), getColor(R.color.line))
            elevation = dp(1).toFloat()
        }
        val params = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) }
        val check = CheckBox(this).apply {
            buttonTintList = android.content.res.ColorStateList.valueOf(if (task.done) getColor(R.color.purple) else getColor(R.color.muted))
            isChecked = task.done
            setOnCheckedChangeListener { _, checked -> task.done = checked; renderTasks() }
        }
        card.addView(check, LinearLayout.LayoutParams(dp(28), dp(34)))
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val dot = TextView(this).apply { text = "●"; textSize = 10f; setTextColor(task.color) }
        val priority = TextView(this).apply { text = task.priority; textSize = 11f; setTextColor(getColor(R.color.purple)); setPadding(dp(5), 0, 0, 0) }
        val time = TextView(this).apply { text = task.time; textSize = 10f; setTextColor(getColor(R.color.muted)); gravity = Gravity.END }
        top.addView(dot); top.addView(priority, LinearLayout.LayoutParams(0, -2, 1f)); top.addView(time)
        body.addView(top)
        val title = TextView(this).apply { text = task.title; textSize = 14f; typeface = Typeface.DEFAULT_BOLD; setTextColor(getColor(R.color.ink)); setPadding(0, dp(5), 0, dp(2)); if (task.done) paintFlags = paintFlags or 16 }
        body.addView(title)
        body.addView(TextView(this).apply { text = task.description; textSize = 11f; setTextColor(getColor(R.color.muted)) })
        if (!task.done) {
            val progressRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(8), 0, 0) }
            progressRow.addView(TextView(this).apply { text = "Прогресс"; textSize = 10f; setTextColor(getColor(R.color.muted)) }, LinearLayout.LayoutParams(0, -2, 1f))
            progressRow.addView(TextView(this).apply { text = "${task.progress}%"; textSize = 10f; setTextColor(getColor(R.color.purple)); typeface = Typeface.DEFAULT_BOLD })
            body.addView(progressRow)
            val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply { max = 100; progress = task.progress; progressTintList = android.content.res.ColorStateList.valueOf(getColor(R.color.purple)); progressBackgroundTintList = android.content.res.ColorStateList.valueOf(getColor(R.color.purple_light)) }
            body.addView(bar, LinearLayout.LayoutParams(-1, dp(4)))
        }
        card.addView(body, LinearLayout.LayoutParams(0, -2, 1f))
        card.setOnClickListener { task.done = !task.done; renderTasks() }
        return card.also { it.layoutParams = params }
    }

    private fun showAddDialog() {
        val input = EditText(this).apply { hint = "Название задачи" }
        AlertDialog.Builder(this).setTitle("Новая задача").setView(input)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Добавить") { _, _ ->
                val title = input.text.toString().trim()
                if (title.isNotEmpty()) { tasks.add(0, Task(title, "Новая задача", "Сегодня", "Средний", 0, getColor(R.color.yellow))); selectedStatus = "Сегодня"; selectedPriority = "Все"; setupTabs(); renderTasks() }
            }.show()
    }

    private fun rounded(color: Int, radius: Int, stroke: Int) = GradientDrawable().apply { setColor(color); cornerRadius = radius.toFloat(); setStroke(dp(1), stroke) }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
