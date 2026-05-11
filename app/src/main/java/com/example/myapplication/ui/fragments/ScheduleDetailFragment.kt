package com.example.myapplication.ui.fragments

import android.os.Bundle
import android.view.*
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.R
import com.example.myapplication.data.models.Lesson
import com.example.myapplication.databinding.FragmentScheduleDetailBinding
import com.example.myapplication.ui.adapters.ScheduleAdapter

class ScheduleDetailFragment : Fragment() {

    private var _binding: FragmentScheduleDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val name = requireArguments().getString("name") ?: ""
        val date = requireArguments().getString("date") ?: ""
        val weekday = requireArguments().getString("weekday") ?: ""
        val lessons: List<Lesson> = requireArguments().getParcelableArrayList("lessons") ?: arrayListOf()

        val toolbar = binding.toolbar
        (activity as AppCompatActivity).setSupportActionBar(toolbar)
        (activity as AppCompatActivity).supportActionBar?.setDisplayHomeAsUpEnabled(true)
        (activity as AppCompatActivity).supportActionBar?.title = ""

        toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        binding.tvTitle.text = name
        binding.tvDate.text = "$date ($weekday)"
        binding.tvPairsCount.text = "Пар: ${lessons.size}"

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = ScheduleAdapter(lessons)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}