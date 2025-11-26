package com.example.dataprocessingmvvm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.dataprocessingmvvm.repository.DataRepository
import com.example.dataprocessingmvvm.viewmodel.MainViewModel
import com.example.dataprocessingmvvm.viewmodel.MainViewModelFactory
import com.example.dataprocessingmvvm.ui.theme.DataProcessingMVVMTheme
import kotlin.collections.emptyList

class MainActivity : ComponentActivity() {

    private val CHANNEL_ID = "data_channel"

    // ViewModel pakai LiveData → tetap sama
    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory(DataRepository(this))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        createNotificationChannel()

        setContent {
            DataProcessingMVVMTheme {
                MainScreen(viewModel)
            }
        }
    }

    private fun showNotification() {
        // Untuk Android 13+ → cek permission notifikasi
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
                return
            }
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Proses Selesai")
            .setContentText("Data berhasil diproses dari background")
            .setPriority(NotificationCompat.PRIORITY_HIGH)


        NotificationManagerCompat.from(this).notify(1001, builder.build())
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Data Channel",
                NotificationManager.IMPORTANCE_HIGH
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    @Composable
    fun MainScreen(viewModel: MainViewModel) {
        // LiveData → menggunakan observeAsState()
        val isLoading by viewModel.isLoading.observeAsState(false)
        val dataList by viewModel.dataList.observeAsState(emptyList())

        // Trigger notifikasi hanya sekali ketika data selesai
        var notified by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Button(onClick = {
                notified = false
                viewModel.loadData()
            }) {
                Text("Load Data")
            }

            Text(
                text = if (isLoading) "Memproses data..." else "Selesai!",
                modifier = Modifier.padding(top = 16.dp)
            )

            Column(modifier = Modifier.padding(top = 16.dp)) {
                dataList.forEach {
                    Text("${it.id}. ${it.title} - ${it.category}")
                }
            }

            // Jika data sudah selesai diproses → tampilkan notifikasi
            if (!isLoading && dataList.isNotEmpty() && !notified) {
                notified = true
                LaunchedEffect(Unit) {
                    showNotification()
                }
            }
        }
    }
}
