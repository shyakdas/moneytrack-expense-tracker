// Copyright (c) 2026 shyakdas

package com.moneytrack.expense.presentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.Laptop
import androidx.compose.material.icons.outlined.LocalBar
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.LocalGroceryStore
import androidx.compose.material.icons.outlined.LocalParking
import androidx.compose.material.icons.outlined.LocalTaxi
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SmokingRooms
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.moneytrack.transaction.presentation.toTransactionIconRes
import java.util.Locale

/**
 * A fitting icon for a category, so categories made by voice ("Bike Repair", "Charger", "Cigarette") don't all
 * share the same generic icon. Names the app has its own drawing for (Food, Shopping, Transport, Subscription)
 * keep it; anything else gets a matching Material icon, or the generic expense icon when nothing fits.
 */
@Composable
fun categoryIcon(name: String): ImageVector =
    keywordIconFor(name) ?: ImageVector.vectorResource(id = name.toTransactionIconRes())

/**
 * Matches the words of [name] against the keywords below. A keyword matches the start of a word, so "Bike Repair"
 * finds "bike" and "Healthcare" finds "health"; a keyword ending in `$` must be the whole word, so "bus$" doesn't
 * match "Business".
 */
internal fun keywordIconFor(name: String): ImageVector? {
    val words = name.lowercase(Locale.ROOT).split(' ', '-', '_', '/', '&', ',').filter(String::isNotBlank)
    if (words.isEmpty()) return null
    return keywordIcons.firstOrNull { (keywords, _) ->
        keywords.any { keyword -> words.any { word -> word.matchesKeyword(keyword) } }
    }?.second
}

private fun String.matchesKeyword(keyword: String): Boolean =
    if (keyword.endsWith('$')) this == keyword.dropLast(1) else startsWith(keyword)

private val keywordIcons: List<Pair<List<String>, ImageVector>> = listOf(
    listOf("cigar", "smok", "tobacco", "beedi", "bidi") to Icons.Outlined.SmokingRooms,
    listOf("repair", "service", "mechanic", "fix$", "maintenance", "plumb") to Icons.Outlined.Build,
    listOf("bike", "scooter", "scooty", "motorbike", "cycle") to Icons.Outlined.TwoWheeler,
    listOf("laptop", "computer", "pc$", "macbook", "tablet", "ipad") to Icons.Outlined.Laptop,
    listOf("charger", "cable", "electronic", "gadget", "headphone", "earphone", "accessor") to Icons.Outlined.Cable,
    listOf("phone", "mobile", "recharge", "iphone") to Icons.Outlined.PhoneAndroid,
    listOf("taxi", "cab", "uber", "ola$", "auto$", "rickshaw") to Icons.Outlined.LocalTaxi,
    listOf("electric", "electricity", "power") to Icons.Outlined.ElectricBolt,
    listOf("bill", "utilit", "water", "tax$") to Icons.AutoMirrored.Outlined.ReceiptLong,
    listOf("rent", "house", "home", "maid", "household") to Icons.Outlined.Home,
    listOf("health", "medic", "doctor", "hospital", "pharma", "clinic", "dental") to Icons.Outlined.MedicalServices,
    listOf("entertain", "movie", "cinema", "netflix", "concert", "game$") to Icons.Outlined.Movie,
    listOf("educat", "school", "college", "course", "tuition", "class$", "fee$") to Icons.Outlined.School,
    listOf("fuel", "petrol", "diesel", "cng$") to Icons.Outlined.LocalGasStation,
    listOf("grocer", "vegetable", "fruit", "milk", "kirana", "sabzi") to Icons.Outlined.LocalGroceryStore,
    listOf("coffee", "tea$", "chai", "cafe", "snack") to Icons.Outlined.LocalCafe,
    listOf("gym", "fitness", "sport", "yoga") to Icons.Outlined.FitnessCenter,
    listOf("pet$", "dog", "cat$", "vet$") to Icons.Outlined.Pets,
    listOf("gift", "present", "birthday", "wedding") to Icons.Outlined.CardGiftcard,
    listOf("flight", "air$", "plane") to Icons.Outlined.Flight,
    listOf("hotel", "stay$", "trip", "holiday", "vacation") to Icons.Outlined.Hotel,
    listOf("internet", "wifi", "broadband") to Icons.Outlined.Wifi,
    listOf("cloth", "dress", "shirt", "shoe", "jeans", "fashion") to Icons.Outlined.Checkroom,
    listOf("salon", "haircut", "hair$", "beauty", "spa$", "parlour", "parlor") to Icons.Outlined.ContentCut,
    listOf("insurance", "policy") to Icons.Outlined.Security,
    listOf("loan", "emi$", "bank", "invest", "sip$") to Icons.Outlined.AccountBalance,
    listOf("kid", "child", "baby", "toy", "diaper") to Icons.Outlined.ChildCare,
    listOf("drink", "alcohol", "beer", "wine", "bar$", "liquor") to Icons.Outlined.LocalBar,
    listOf("donat", "charity", "temple", "church", "mosque") to Icons.Outlined.VolunteerActivism,
    listOf("parking", "toll$") to Icons.Outlined.LocalParking,
    listOf("train", "metro", "railway") to Icons.Outlined.Train,
    listOf("bus$") to Icons.Outlined.DirectionsBus,
    listOf("other", "misc") to Icons.Outlined.Category,
)
