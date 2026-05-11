package com.example.myapplication.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.models.Lesson
import com.example.myapplication.databinding.ItemLessonBinding

class ScheduleAdapter(
    private val lessons: List<Lesson>
) : RecyclerView.Adapter<ScheduleAdapter.LessonViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LessonViewHolder {
        val binding = ItemLessonBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LessonViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LessonViewHolder, position: Int) {
        holder.bind(lessons[position])
    }

    override fun getItemCount(): Int = lessons.size

    class LessonViewHolder(
        private val binding: ItemLessonBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(lesson: Lesson) {
            binding.tvTime.text = lesson.time
            binding.tvSubject.text = lesson.subject
            binding.tvTeacher.text = lesson.teacher
            binding.tvRoom.text = lesson.room
            binding.tvType.text = lesson.type
        }
    }
}