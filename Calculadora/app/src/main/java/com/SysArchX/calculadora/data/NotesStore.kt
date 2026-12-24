package com.SysArchX.calculadora.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Nota do modo "Notas de Cálculo". */
data class Nota(
    val id: String,
    val title: String,
    val text: String,
    val timestamp: Long,
)

/** Persiste as notas em SharedPreferences (JSON). */
class NotesStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): MutableList<Nota> {
        val out = mutableListOf<Nota>()
        val raw = prefs.getString(KEY_ENTRIES, null) ?: return out
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                out.add(
                    Nota(
                        id = obj.optString("id", ""),
                        title = obj.optString("title", ""),
                        text = obj.optString("text", ""),
                        timestamp = obj.optLong("timestamp", 0L),
                    ),
                )
            }
        } catch (_: Exception) {
        }
        return out.sortedByDescending { it.timestamp }.toMutableList()
    }

    fun add(title: String, text: String) {
        val entries = load()
        val id = "n_${System.currentTimeMillis()}_${entries.size}"
        entries.add(Nota(id, title, text, System.currentTimeMillis()))
        persist(entries)
    }

    fun remove(id: String) {
        persist(load().filter { it.id != id })
    }

    fun clear() {
        persist(emptyList())
    }

    private fun persist(entries: List<Nota>) {
        val array = JSONArray()
        for (n in entries) {
            val obj = JSONObject()
            obj.put("id", n.id)
            obj.put("title", n.title)
            obj.put("text", n.text)
            obj.put("timestamp", n.timestamp)
            array.put(obj)
        }
        prefs.edit().putString(KEY_ENTRIES, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "calculadora_prefs"
        private const val KEY_ENTRIES = "notas"
    }
}
