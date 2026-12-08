package com.example.lumora.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class DateStampFormat(val pattern: String, val example: String) {
    YY_MM_DD("'yy MM dd", "'98 05 24"),
    YYYY_MM_DD("yyyy/MM/dd", "1998/05/24"),
    YYYY_DOT_MM_DOT_DD("yyyy.MM.dd", "1998.05.24"),
    DD_DOT_MM_DOT_YYYY("dd.MM.yyyy", "24.05.1998"),
    MMM_DD_YY("MMM dd 'yy", "MAY 24 '98"),
    CUSTOM("Custom Text", "LUMORA '98")
}
