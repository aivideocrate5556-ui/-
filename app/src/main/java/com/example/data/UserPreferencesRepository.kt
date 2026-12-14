package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CustomerProfile
import com.example.model.OrderRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shopDataStore: DataStore<Preferences> by preferencesDataStore(name = "sobuj_shop_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val NAME = stringPreferencesKey("customer_name")
        val MOBILE = stringPreferencesKey("customer_mobile")
        val ADDRESS = stringPreferencesKey("customer_address")
        val ORDER_HISTORY = stringPreferencesKey("order_history_records")
    }

    val customerProfile: Flow<CustomerProfile> = context.shopDataStore.data.map { prefs ->
        CustomerProfile(
            name = prefs[Keys.NAME].orEmpty(),
            mobile = prefs[Keys.MOBILE].orEmpty(),
            address = prefs[Keys.ADDRESS].orEmpty()
        )
    }

    val orderHistory: Flow<List<OrderRecord>> = context.shopDataStore.data.map { prefs ->
        decodeOrders(prefs[Keys.ORDER_HISTORY].orEmpty())
    }

    suspend fun saveProfile(profile: CustomerProfile) {
        context.shopDataStore.edit { prefs ->
            prefs[Keys.NAME] = profile.name.trim()
            prefs[Keys.MOBILE] = profile.mobile.trim()
            prefs[Keys.ADDRESS] = profile.address.trim()
        }
    }

    suspend fun appendOrder(record: OrderRecord) {
        context.shopDataStore.edit { prefs ->
            val current = decodeOrders(prefs[Keys.ORDER_HISTORY].orEmpty())
            val updated = (listOf(record) + current).take(15)
            prefs[Keys.ORDER_HISTORY] = encodeOrders(updated)
        }
    }

    private fun encodeOrders(orders: List<OrderRecord>): String {
        return orders.joinToString(separator = RECORD_SEPARATOR) { r ->
            listOf(
                sanitize(r.orderId),
                sanitize(r.dateText),
                r.itemCount.toString(),
                r.totalBdt.toString(),
                sanitize(r.summaryLine),
                sanitize(r.whatsappMessage)
            ).joinToString(FIELD_SEPARATOR)
        }
    }

    private fun decodeOrders(raw: String): List<OrderRecord> {
        if (raw.isBlank()) return emptyList()
        return raw.split(RECORD_SEPARATOR).mapNotNull { entry ->
            val parts = entry.split(FIELD_SEPARATOR)
            if (parts.size < 6) return@mapNotNull null
            OrderRecord(
                orderId = restore(parts[0]),
                dateText = restore(parts[1]),
                itemCount = parts[2].toIntOrNull() ?: 0,
                totalBdt = parts[3].toIntOrNull() ?: 0,
                summaryLine = restore(parts[4]),
                whatsappMessage = restore(parts[5])
            )
        }
    }

    private fun sanitize(value: String): String =
        value.replace(FIELD_SEPARATOR, " ").replace(RECORD_SEPARATOR, "\n")

    private fun restore(value: String): String = value

    private companion object {
        const val FIELD_SEPARATOR = "§"
        const val RECORD_SEPARATOR = "¶"
    }
}
