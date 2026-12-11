// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

/** This device's offset from UTC, in milliseconds, at [epochMillis]. Each platform asks its own clock. */
expect fun localZoneOffsetMillis(epochMillis: Long): Int
