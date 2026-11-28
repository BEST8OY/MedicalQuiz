package com.medqb.app.shared.model

data class Answer(
    val answerId: Long,
    val answerText: String,
    val correctPercentage: Int?,
    val qId: Long
)
