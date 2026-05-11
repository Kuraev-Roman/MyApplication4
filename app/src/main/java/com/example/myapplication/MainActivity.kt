package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.ActivityMainBinding
import com.example.myapplication.data.models.Lesson
import com.example.myapplication.data.network.ScheduleApiService
import com.example.myapplication.ui.adapters.ScheduleAdapter
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: ScheduleAdapter
    private val apiService = ScheduleApiService()
    private var selectedGroup: String? = null
    private var selectedDate: Date = Date()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinner()
        setupDatePicker()
        setupSearchButton()
        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        adapter = ScheduleAdapter(emptyList())
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun setupSpinner() {
        val groups = apiService.getGroupsList()
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, groups)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerGroup.adapter = spinnerAdapter

        binding.spinnerGroup.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedGroup = parent.getItemAtPosition(position) as String
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>) {}
        }
    }

    private fun setupDatePicker() {
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale("ru"))
        binding.tvDate.text = dateFormat.format(selectedDate)

        binding.btnDate.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Выберите дату")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
                selectedDate = Date(selection)
                binding.tvDate.text = dateFormat.format(selectedDate)
            }

            datePicker.show(supportFragmentManager, "datePicker")
        }
    }

    private fun setupSearchButton() {
        binding.btnSearch.setOnClickListener {
            val group = selectedGroup
            if (group == null) {
                Toast.makeText(this, "Выберите группу", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.progressBar.visibility = View.VISIBLE
            binding.btnSearch.isEnabled = false
            binding.recyclerView.visibility = View.GONE
            binding.tvResult.visibility = View.GONE

            lifecycleScope.launch {
                try {
                    val schedule = apiService.fetchGroupSchedule(group, selectedDate)

                    // Отладка
                    println("=== РАСПИСАНИЕ ДЛЯ ГРУППЫ $group ===")
                    println("Найдено пар: ${schedule.size}")
                    schedule.forEach { lesson ->
                        println("${lesson.time} | ${lesson.subject} | ${lesson.teacher} | ${lesson.room}")
                    }

                    binding.progressBar.visibility = View.GONE
                    binding.btnSearch.isEnabled = true

                    if (schedule.isEmpty()) {
                        binding.tvResult.text = "Расписание не найдено"
                        binding.tvResult.visibility = View.VISIBLE
                        Toast.makeText(this@MainActivity, "Расписание не найдено", Toast.LENGTH_SHORT).show()
                    } else {
                        adapter = ScheduleAdapter(schedule)
                        binding.recyclerView.adapter = adapter
                        binding.recyclerView.visibility = View.VISIBLE
                        binding.tvResult.visibility = View.GONE
                        Toast.makeText(this@MainActivity, "Найдено ${schedule.size} пар", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSearch.isEnabled = true
                    binding.tvResult.text = "Ошибка: ${e.message}"
                    binding.tvResult.visibility = View.VISIBLE
                    e.printStackTrace()
                }
            }
        }
    }
}