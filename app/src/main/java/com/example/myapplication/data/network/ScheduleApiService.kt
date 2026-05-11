package com.example.myapplication.data.network

import com.example.myapplication.data.models.Lesson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import java.text.SimpleDateFormat
import java.util.*

class ScheduleApiService {

    companion object {
        private const val BASE_URL = "https://rea.perm.ru/?page_id=1036&id=Timetable/"

        val GROUPS = mapOf(
            "ИПо-11" to "${BASE_URL}rs_IPo-11",
            "ИПо-12" to "${BASE_URL}rs_IPo-12",
            "ИПо-13" to "${BASE_URL}rs_IPo-13",
            "ИПо-21" to "${BASE_URL}rs_IPo-21",
            "ИПо-22" to "${BASE_URL}rs_IPo-22",
            "ИПо-23" to "${BASE_URL}rs_IPo-23",
            "ИПо-31" to "${BASE_URL}rs_IPo-31",
            "ИПо-32" to "${BASE_URL}rs_IPo-32",
            "ИПо-41" to "${BASE_URL}rs_IPo-41",
            "ИПо-42" to "${BASE_URL}rs_IPo-42",
            "БДо-11" to "${BASE_URL}rs_BDo-11",
            "БДо-21" to "${BASE_URL}rs_BDo-21",
            "БДо-31" to "${BASE_URL}rs_BDo-31",
            "БДс-11" to "${BASE_URL}rs_BDs-11",
            "БДс-21" to "${BASE_URL}rs_BDs-21",
            "Бо-11" to "${BASE_URL}rs_Bo-11",
            "Бо-21" to "${BASE_URL}rs_Bo-21",
            "Бо-22" to "${BASE_URL}rs_Bo-22",
            "Бо-31" to "${BASE_URL}rs_Bo-31",
            "Бс-11" to "${BASE_URL}rs_Bs-11",
            "Бс-21" to "${BASE_URL}rs_Bs-21",
            "ЭК-11" to "${BASE_URL}rs_EK-11",
            "ЭК-21" to "${BASE_URL}rs_EK-21",
        )
    }

    fun getGroupsList(): List<String> = GROUPS.keys.sorted()

    suspend fun fetchGroupSchedule(groupName: String, date: Date): List<Lesson> {
        val url = GROUPS[groupName] ?: return emptyList()
        return fetchSchedule(url, date)
    }

    // ИСПРАВЛЕНО: убран private, исправлен парсинг даты
    suspend fun fetchSchedule(url: String, targetDate: Date): List<Lesson> {
        return withContext(Dispatchers.IO) {
            try {
                // Формат даты как на сайте
                val dateFormat = SimpleDateFormat("dd.MM.yy", Locale("ru"))
                val dateStr = dateFormat.format(targetDate)

                // Получаем день недели правильно
                val calendar = Calendar.getInstance()
                calendar.time = targetDate
                val dayOfWeek = when (calendar.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.MONDAY -> "ПН"
                    Calendar.TUESDAY -> "ВТ"
                    Calendar.WEDNESDAY -> "СР"
                    Calendar.THURSDAY -> "ЧТ"
                    Calendar.FRIDAY -> "ПТ"
                    Calendar.SATURDAY -> "СБ"
                    Calendar.SUNDAY -> "ВС"
                    else -> "ПН"
                }

                val searchStr = "$dayOfWeek $dateStr"
                println("Поиск: $searchStr")

                val doc = Jsoup.connect(url).timeout(10000).get()
                val rows = doc.select("tr")

                var hdrIdx = -1
                var colIdx = -1

                for (i in rows.indices) {
                    val cells = rows[i].select("td")
                    for (j in cells.indices) {
                        if (cells[j].text().contains(searchStr)) {
                            hdrIdx = i
                            colIdx = j - 1
                            break
                        }
                    }
                    if (hdrIdx != -1) break
                }

                if (hdrIdx == -1) {
                    println("Дата не найдена: $searchStr")
                    return@withContext emptyList()
                }

                val lessons = mutableListOf<Lesson>()

                for (i in hdrIdx + 1 until rows.size) {
                    val cells = rows[i].select("td")
                    if (cells.isEmpty()) continue

                    val timeText = cells[0].text()
                    if (timeText.contains("номер") && timeText.contains("пара")) break
                    if (cells.size == 1) break
                    if (!timeText.contains("пара") && !timeText.contains(":")) continue

                    val ti = 1 + colIdx
                    if (ti >= cells.size) continue

                    val content = cells[ti].text()
                    if (content.isBlank() || content == "\u00a0") continue

                    val lines = content.split("\n").map { it.trim() }.filter { it.isNotEmpty() && it != "\u00a0" }
                    if (lines.isEmpty()) continue

                    val subject = lines[0]
                    var teacher = ""
                    var room = ""
                    var type = ""

                    for (line in lines.drop(1)) {
                        when {
                            line.contains("ауд", ignoreCase = true) -> {
                                room = line.replace(Regex("ауд\\.?\\s*"), "").trim().trimEnd(',')
                            }
                            line.contains("преподаватель", ignoreCase = true) -> {
                                teacher = line.replace(Regex("преподаватель\\s*(спо)?,?\\s*"), "").trim()
                            }
                            line.contains("лекция", ignoreCase = true) ||
                                    line.contains("практика", ignoreCase = true) ||
                                    line.contains("лабораторная", ignoreCase = true) -> {
                                type = line.trim()
                            }
                            teacher.isEmpty() && !line.contains("ауд", ignoreCase = true) -> {
                                teacher = line.trim()
                            }
                        }
                    }

                    lessons.add(
                        Lesson(
                            time = timeText,
                            subject = subject,
                            teacher = teacher,
                            room = room,
                            type = type
                        )
                    )
                }

                println("Найдено уроков: ${lessons.size}")
                lessons
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }
    }
}