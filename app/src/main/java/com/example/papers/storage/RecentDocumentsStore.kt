package com.example.papers.storage

import android.content.Context
import android.content.SharedPreferences
import com.example.papers.model.DocumentType
import com.example.papers.model.RecentDoc
import org.json.JSONArray
import org.json.JSONObject

class RecentDocumentsStore private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("recent_docs_prefs", Context.MODE_PRIVATE)

    fun addRecentDocument(doc: RecentDoc) {
        val list = getRecentDocuments().toMutableList()
        val existingPinned = list.firstOrNull { it.uriString == doc.uriString }?.isPinned ?: doc.isPinned
        list.removeAll { it.uriString == doc.uriString }
        list.add(0, doc.copy(isPinned = existingPinned))

        val sorted = list.sortedByDescending { it.isPinned }.take(25)
        saveList(sorted)
    }

    fun togglePin(uriString: String) {
        val list = getRecentDocuments().map { doc ->
            if (doc.uriString == uriString) doc.copy(isPinned = !doc.isPinned) else doc
        }.sortedWith(compareByDescending<RecentDoc> { it.isPinned }.thenByDescending { it.lastOpenedTimestamp })
        saveList(list)
    }

    fun removeRecentDocument(uriString: String) {
        val list = getRecentDocuments().filterNot { it.uriString == uriString }
        saveList(list)
    }

    fun getRecentDocuments(): List<RecentDoc> {
        val jsonString = prefs.getString("key_recent_list", "[]") ?: "[]"
        val result = mutableListOf<RecentDoc>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val typeStr = obj.optString("fileType", "UNKNOWN")
                val docType = try {
                    DocumentType.valueOf(typeStr)
                } catch (_: Exception) {
                    DocumentType.UNKNOWN
                }
                result.add(
                    RecentDoc(
                        uriString = obj.getString("uriString"),
                        fileName = obj.getString("fileName"),
                        fileType = docType,
                        pageCount = obj.optInt("pageCount", 0),
                        lastOpenedTimestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        isPinned = obj.optBoolean("isPinned", false)
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result.sortedWith(
            compareByDescending<RecentDoc> { it.isPinned }.thenByDescending { it.lastOpenedTimestamp }
        )
    }

    fun clearRecentDocuments() {
        prefs.edit().remove("key_recent_list").apply()
    }

    private fun saveList(list: List<RecentDoc>) {
        val jsonArray = JSONArray()
        for (doc in list) {
            val obj = JSONObject().apply {
                put("uriString", doc.uriString)
                put("fileName", doc.fileName)
                put("fileType", doc.fileType.name)
                put("pageCount", doc.pageCount)
                put("timestamp", doc.lastOpenedTimestamp)
                put("isPinned", doc.isPinned)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("key_recent_list", jsonArray.toString()).apply()
    }

    companion object {
        @Volatile
        private var INSTANCE: RecentDocumentsStore? = null

        fun getInstance(context: Context): RecentDocumentsStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: RecentDocumentsStore(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
