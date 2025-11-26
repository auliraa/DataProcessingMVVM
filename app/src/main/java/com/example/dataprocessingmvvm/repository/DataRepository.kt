package com.example.dataprocessingmvvm.repository

import android.content.Context
import com.example.dataprocessingmvvm.model.DataItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DataRepository(private val context: Context) {

    // mengambil data JSON di background
    suspend fun loadData(): List<DataItem> = withContext(Dispatchers.IO) {
        val json = context.assets.open("data.json")
            .bufferedReader()
            .use { it.readText() }

        val type = object : TypeToken<List<DataItem>>() {}.type
        Gson().fromJson(json, type)
    }
}
