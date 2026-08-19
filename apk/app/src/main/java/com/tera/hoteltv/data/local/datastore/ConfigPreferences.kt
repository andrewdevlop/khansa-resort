package com.tera.hoteltv.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tera.hoteltv.domain.model.DeviceConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "hotel_config")

/**
 * DataStore-backed persistence for device/property config captured in the Setup Wizard.
 * Base URL, hotel code and room number are read here and injected as request headers
 * once the backend is live.
 */
@Singleton
class ConfigPreferences @Inject constructor(
    private val context: Context
) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val BASE_URL = stringPreferencesKey("base_url")
        val HOTEL_CODE = stringPreferencesKey("hotel_code")
        val ROOM_NUMBER = stringPreferencesKey("room_number")
        val ROOM_TYPE = stringPreferencesKey("room_type")
        val DEVICE_ID = stringPreferencesKey("device_id")
        val DEVICE_NAME = stringPreferencesKey("device_name")
        val SETUP_COMPLETE = booleanPreferencesKey("setup_complete")
    }

    val config: Flow<DeviceConfig> = context.dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            DeviceConfig(
                language = prefs[Keys.LANGUAGE] ?: "id",
                baseUrl = prefs[Keys.BASE_URL] ?: "",
                hotelCode = prefs[Keys.HOTEL_CODE] ?: "",
                roomNumber = prefs[Keys.ROOM_NUMBER] ?: "",
                roomType = prefs[Keys.ROOM_TYPE] ?: "",
                deviceId = prefs[Keys.DEVICE_ID] ?: "",
                deviceName = prefs[Keys.DEVICE_NAME] ?: "",
                isSetupComplete = prefs[Keys.SETUP_COMPLETE] ?: false
            )
        }

    suspend fun save(c: DeviceConfig) {
        context.dataStore.edit { p ->
            p[Keys.LANGUAGE] = c.language
            p[Keys.BASE_URL] = c.baseUrl
            p[Keys.HOTEL_CODE] = c.hotelCode
            p[Keys.ROOM_NUMBER] = c.roomNumber
            p[Keys.ROOM_TYPE] = c.roomType
            p[Keys.DEVICE_ID] = c.deviceId
            p[Keys.DEVICE_NAME] = c.deviceName
            p[Keys.SETUP_COMPLETE] = c.isSetupComplete
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
