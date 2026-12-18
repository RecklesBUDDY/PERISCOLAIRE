package fr.chavignon.ateliers

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class HistoryStore(context: Context) {
    private val prefs = context.getSharedPreferences("atelier_history", Context.MODE_PRIVATE)

    fun load(): List<SavedActivity> {
        val array = runCatching { JSONArray(prefs.getString("items", "[]")) }.getOrElse { JSONArray() }
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                add(SavedActivity(
                    id = obj.optLong("id"),
                    type = obj.optString("type"),
                    title = obj.optString("title"),
                    body = obj.optString("body"),
                    date = obj.optString("date"),
                    answer = obj.optString("answer")
                ))
            }
        }
    }

    fun add(item: SavedActivity) {
        val items = (listOf(item) + load()).distinctBy { it.id }.take(200)
        val array = JSONArray()
        items.forEach {
            array.put(JSONObject().apply {
                put("id", it.id); put("type", it.type); put("title", it.title)
                put("body", it.body); put("date", it.date); put("answer", it.answer)
            })
        }
        prefs.edit().putString("items", array.toString()).apply()
    }
}
