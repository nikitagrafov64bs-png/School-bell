package com.school.bells

import android.content.Context
import java.time.LocalDate

object VacationStore {
    private const val PREFS = "vacations_prefs"
    private const val KEY = "periods"

    fun load(ctx: Context): List<Pair<LocalDate, LocalDate>> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { part ->
            val p = part.split(":")
            if (p.size != 2) null
            else try { LocalDate.parse(p[0]) to LocalDate.parse(p[1]) } catch (e: Exception) { null }
        }
    }

    fun save(ctx: Context, list: List<Pair<LocalDate, LocalDate>>) {
        val raw = list.joinToString(";") { "${it.first}:${it.second}" }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, raw).apply()
    }
}
