package com.santhoshveer.gotntfy.model

import androidx.compose.runtime.Immutable

@Immutable
data class NotificationRecord(
    val id: Long,
    val provider: String,
    val title: String,
    val message: String,
    val receivedAt: Long
)

@Immutable
data class HistoryPage(
    val items: List<NotificationRecord> = emptyList(),
    val totalCount: Int = 0,
    val page: Int = 1,
    val totalPages: Int = 1
)
