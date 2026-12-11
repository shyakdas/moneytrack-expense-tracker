// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

import platform.Foundation.NSDate
import platform.Foundation.NSTimeZone
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.localTimeZone

private const val MILLIS_PER_SECOND = 1000

actual fun localZoneOffsetMillis(epochMillis: Long): Int {
    val date = NSDate.dateWithTimeIntervalSince1970(epochMillis / MILLIS_PER_SECOND.toDouble())
    return NSTimeZone.localTimeZone.secondsFromGMTForDate(date).toInt() * MILLIS_PER_SECOND
}
