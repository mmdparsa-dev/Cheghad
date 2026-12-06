package com.mmdparsadev.cheghad.data.models

import com.mmdparsadev.cheghad.R

enum class TimeRange(val stringRes: Int, val id: String) {
    HOUR(R.string.range_hour, "HOUR"),
    DAY(R.string.range_day, "DAY"),
    WEEK(R.string.range_week, "WEEK"),
    MONTH(R.string.range_month, "MONTH"),
    YEAR(R.string.range_year, "YEAR")
}
