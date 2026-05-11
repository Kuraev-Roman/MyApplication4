package com.example.myapplication.ui.fragments

import android.os.Bundle
import android.view.*
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope

import com.example.myapplication.R
import com.example.myapplication.data.models.Lesson
import com.example.myapplication.data.repository.ScheduleRepository
import com.example.myapplication.databinding.FragmentGroupsBinding
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class GroupsFragment : Fragment() {

    private var _binding: FragmentGroupsBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: ScheduleRepository
    private var selectedGroup: String? = null
    private var selectedDate: Date = Date()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGroupsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ScheduleRepository()

        setupSpinner()
        setupDatePicker()
        setupSearchButton()
    }

    private fun setupSpinner() {
        val groups = repository.getGroupsList()
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, groups)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerGroup.adapter = adapter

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

            datePicker.show(parentFragmentManager, "datePicker")
        }
    }

    private fun setupSearchButton() {
        binding.btnSearch.setOnClickListener {
            val group = selectedGroup
            if (group == null) {
                Toast.makeText(requireContext(), "Выберите группу", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.progressBar.visibility = View.VISIBLE
            binding.btnSearch.isEnabled = false

            lifecycleScope.launch {
                val schedule = repository.getGroupSchedule(group, selectedDate)
                binding.progressBar.visibility = View.GONE
                binding.btnSearch.isEnabled = true

                if (schedule.isEmpty()) {
                    Toast.makeText(requireContext(), "Расписание не найдено", Toast.LENGTH_SHORT).show()
                } else {
                    showSchedule(group, schedule)
                }
            }
        }
    }

    private fun showSchedule(name: String, lessons: List<Lesson>) {
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale("ru"))
        val date = dateFormat.format(selectedDate)
        val weekday = getWeekdayName(selectedDate)

        val bundle = Bundle().apply {
            putString("name", name)
            putString("date", date)
            putString("weekday", weekday)
            putParcelableArrayList("lessons", ArrayList(lessons))
        }


    }

    private fun getWeekdayName(date: Date): String {
        val days = arrayOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
        return days[date.day]
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}