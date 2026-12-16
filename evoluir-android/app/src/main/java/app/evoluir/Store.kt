package app.evoluir

import android.content.Context
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class Store(context: Context) {
    private val prefs = context.getSharedPreferences("evoluir", Context.MODE_PRIVATE)

    fun load(): List<Habit> {
        val raw = prefs.getString("habits", null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            List(array.length()) { i ->
                val o = array.getJSONObject(i)
                val log = o.getJSONObject("log")
                Habit(o.getLong("id"), o.getString("name"), o.getInt("area").coerceIn(AREAS.indices),
                    o.getString("min"), o.getBoolean("paused"),
                    log.keys().asSequence().associateWith { log.getBoolean(it) })
            }
        } catch (e: JSONException) {
            prefs.edit().putString("backup", raw).apply()
            emptyList()
        }
    }

    fun save(habits: List<Habit>) {
        val items = habits.map {
            JSONObject().put("id", it.id).put("name", it.name).put("area", it.area)
                .put("min", it.minimum).put("paused", it.paused).put("log", JSONObject(it.log))
        }
        prefs.edit().putString("habits", JSONArray(items).toString()).apply()
    }
}
