package com.SysArchX.calculadora.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Entrada do histórico: expressão e resultado. */
data class HistoryEntry(
    val id: String,
    val expression: String,
    val result: String,
    val timestamp: Long,
)

/** Persiste o histórico em SharedPreferences (JSON). */
class HistoryStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): MutableList<HistoryEntry> {
        val out = mutableListOf<HistoryEntry>()
        val raw = prefs.getString(KEY_ENTRIES, null) ?: return out
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                out.add(
                    HistoryEntry(
                        id = obj.optString("id", ""),
                        expression = obj.optString("expression", ""),
                        result = obj.optString("result", ""),
                        timestamp = obj.optLong("timestamp", 0L),
                    ),
                )
            }
        } catch (_: Exception) {
        }
        return out.sortedByDescending { it.timestamp }.toMutableList()
    }

    fun add(expression: String, result: String) {
        val entries = load()
        val id = "h_${System.currentTimeMillis()}_${entries.size}"
        entries.add(HistoryEntry(id, expression, result, System.currentTimeMillis()))
        persist(entries)
    }

    fun remove(id: String) {
        persist(load().filter { it.id != id })
    }

    fun clear() {
        persist(emptyList())
    }

    fun findByExpression(expression: String): HistoryEntry? {
        return load().find { it.expression == expression }
    }

    private fun persist(entries: List<HistoryEntry>) {
        val array = JSONArray()
        for (e in entries) {
            val obj = JSONObject()
            obj.put("id", e.id)
            obj.put("expression", e.expression)
            obj.put("result", e.result)
            obj.put("timestamp", e.timestamp)
            array.put(obj)
        }
        prefs.edit().putString(KEY_ENTRIES, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "calculadora_prefs"
        private const val KEY_ENTRIES = "history"
    }
}
