package com.example.data

import androidx.annotation.DrawableRes

data class PastExamQuestion(
    val number: Int,
    val year: Int,
    val topic: String,
    val stem: String = "",
    val options: List<String> = listOf("A", "B", "C", "D", "E"),
    val correctIndex: Int, // 0=A, 1=B, 2=C, 3=D, 4=E
    @DrawableRes val imageRes: Int? = null,
    val assetImagePath: String? = null,
    val tactic: String = "",
    val categoryGroup: String = "",
    val subtopic: String = "",
    val diagramType: String? = null,
    val diagramCaption: String = ""
)
