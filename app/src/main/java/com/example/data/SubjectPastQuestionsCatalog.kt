package com.example.data

import android.content.Context
import org.json.JSONArray
import java.util.concurrent.ConcurrentHashMap

data class SubjectPastMeta(
    val subjectId: String,
    val title: String,
    val shortTitle: String,
    val totalCount: Int
)

object SubjectPastQuestionsCatalog {

    val availableYears: List<Int> = listOf(2026, 2025, 2024, 2023, 2022, 2021, 2020, 2019, 2018)

    private val subjectMetaMap: Map<String, SubjectPastMeta> = mapOf(
        "turkce" to SubjectPastMeta("turkce", "TYT Türkçe", "Türkçe", 360),
        "mat" to SubjectPastMeta("mat", "TYT Matematik", "Matematik", 359),
        "tarih" to SubjectPastMeta("tarih", "TYT Tarih", "Tarih", 45),
        "cografya" to SubjectPastMeta("cografya", "TYT Coğrafya", "Coğrafya", 45),
        "felsefe" to SubjectPastMeta("felsefe", "TYT Felsefe", "Felsefe", 90),
        "din" to SubjectPastMeta("din", "TYT Din Kültürü", "Din Kültürü", 42),
        "fizik" to SubjectPastMeta("fizik", "TYT Fizik", "Fizik", 63),
        "kimya" to SubjectPastMeta("kimya", "TYT Kimya", "Kimya", 61),
        "biyoloji" to SubjectPastMeta("biyoloji", "TYT Biyoloji", "Biyoloji", 53)
    )

    private val cache = ConcurrentHashMap<String, List<PastExamQuestion>>()

    fun metaFor(subjectId: String): SubjectPastMeta {
        return subjectMetaMap[subjectId] ?: SubjectPastMeta(subjectId, "TYT Çıkmış Sorular", "TYT", 0)
    }

    fun questionCountFor(subjectId: String): Int = subjectMetaMap[subjectId]?.totalCount ?: 0

    fun loadQuestions(context: Context, subjectId: String): List<PastExamQuestion> {
        if (subjectId == "din") {
            return DinPastQuestionsCatalog.questions
        }
        cache[subjectId]?.let { return it }

        val assetFile = "past_questions/$subjectId.json"
        val loaded = runCatching {
            val raw = context.assets.open(assetFile).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val arr = JSONArray(raw)
            val list = ArrayList<PastExamQuestion>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val optsJson = obj.optJSONArray("options")
                val options = if (optsJson != null && optsJson.length() == 5) {
                    List(5) { idx -> optsJson.optString(idx, "") }
                } else {
                    listOf("A", "B", "C", "D", "E")
                }
                val rawAsset = if (obj.isNull("assetImagePath")) {
                    null
                } else {
                    obj.optString("assetImagePath", "").trim().takeIf { it.isNotEmpty() }
                }
                val resolvedAssetUri = rawAsset?.let { path ->
                    if (path.startsWith("file://")) path else "file:///android_asset/$path"
                }
                val rawDiagram = if (obj.isNull("diagramType")) {
                    null
                } else {
                    obj.optString("diagramType", "").trim().takeIf { it.isNotEmpty() }
                }
                list.add(
                    PastExamQuestion(
                        number = obj.getInt("number"),
                        year = obj.getInt("year"),
                        topic = obj.optString("topic", metaFor(subjectId).shortTitle),
                        stem = obj.optString("stem", ""),
                        options = options,
                        correctIndex = obj.getInt("correctIndex").coerceIn(0, 4),
                        assetImagePath = resolvedAssetUri,
                        tactic = obj.optString("tactic", ""),
                        categoryGroup = obj.optString("categoryGroup", ""),
                        subtopic = obj.optString("subtopic", ""),
                        diagramType = rawDiagram,
                        diagramCaption = obj.optString("diagramCaption", "")
                    )
                )
            }
            list
        }.getOrDefault(emptyList())

        if (loaded.isNotEmpty()) {
            cache[subjectId] = loaded
        }
        return loaded
    }
}
