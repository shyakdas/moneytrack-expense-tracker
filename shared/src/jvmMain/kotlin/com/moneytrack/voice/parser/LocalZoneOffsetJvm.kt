// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

import java.util.TimeZone

actual fun localZoneOffsetMillis(epochMillis: Long): Int = TimeZone.getDefault().getOffset(epochMillis)
