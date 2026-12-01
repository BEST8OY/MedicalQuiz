package com.medqb.app.shared.viewmodel.state

import com.medqb.app.shared.model.SubmissionMode

data class QuizLaunchArgs(
    val sessionId: String = "",
    val databaseName: String = "",
    val entryName: String = "",
    val initialQuestionIndex: Int = 0,
    val initialQuestionId: Long? = null,
    val isLoggingEnabled: Boolean? = null,
    val submissionMode: SubmissionMode? = null,
)
