// Copyright (c) 2026 shyakdas

package com.moneytrack.locale

import android.content.Context
import android.telephony.TelephonyManager
import androidx.core.os.ConfigurationCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Currency
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceCountryProvider @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : CountryProvider {

    override fun getCountryCode(): String {
        return resolveCountryCode(
            timeZoneCountry = timeZoneCountryCode(),
            configCountry = configurationCountryCode(),
            localeCountry = Locale.getDefault().country.orEmpty().uppercase(Locale.US),
            networkCountry = telephonyCountryCode { it.networkCountryIso },
            simCountry = telephonyCountryCode { it.simCountryIso },
        )
    }

    override fun getCurrencySymbol(): String {
        val countryCode = getCountryCode()
        val locale = Locale.Builder()
            .setLanguage("en")
            .setRegion(countryCode)
            .build()
        return runCatching {
            Currency.getInstance(locale).getSymbol(locale)
        }.getOrDefault(DEFAULT_CURRENCY_SYMBOL)
    }

    private fun telephonyCountryCode(
        selector: (TelephonyManager) -> String?,
    ): String {
        val telephonyManager = context.getSystemService(TelephonyManager::class.java) ?: return ""
        val raw = runCatching { selector(telephonyManager).orEmpty() }.getOrDefault("")
        return raw.uppercase(Locale.US)
    }

    /**
     * Country of the phone's time zone (Asia/Kolkata gives IN, Europe/Berlin gives DE).
     * It follows where the person actually lives far more reliably than the network,
     * which reports "US" on emulators and changes when roaming.
     */
    private fun timeZoneCountryCode(): String = runCatching {
        android.icu.util.TimeZone.getRegion(java.util.TimeZone.getDefault().id)
    }.getOrNull().orEmpty().uppercase(Locale.US)

    private fun configurationCountryCode(): String {
        val locale = ConfigurationCompat.getLocales(context.resources.configuration)[0] ?: return ""
        return locale.country.orEmpty().uppercase(Locale.US)
    }

    private companion object {
        const val DEFAULT_CURRENCY_SYMBOL = "$"
    }
}

internal fun resolveCountryCode(
    configCountry: String,
    localeCountry: String,
    networkCountry: String,
    simCountry: String,
    timeZoneCountry: String = "",
): String {
    return listOf(
        timeZoneCountry,
        simCountry,
        networkCountry,
        configCountry,
        localeCountry,
    ).map(::validCountryCodeOrEmpty)
        .firstOrNull(String::isNotEmpty)
        ?: DEFAULT_COUNTRY_CODE
}

private fun validCountryCodeOrEmpty(rawCountryCode: String): String {
    return rawCountryCode.takeIf { countryCode ->
        countryCode.length == COUNTRY_CODE_LENGTH &&
            countryCode.all { char -> char.isLetter() }
    }.orEmpty()
}

internal const val DEFAULT_COUNTRY_CODE = "US"
private const val COUNTRY_CODE_LENGTH = 2
