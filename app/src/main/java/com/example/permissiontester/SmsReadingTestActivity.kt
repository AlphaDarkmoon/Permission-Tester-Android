package com.example.permissiontester

import android.Manifest
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.permissiontester.databinding.ActivitySmsReadingTestBinding

class SmsReadingTestActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySmsReadingTestBinding
    private lateinit var smsAdapter: SmsAdapter
    private val smsList = mutableListOf<SmsMessage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySmsReadingTestBinding.inflate(layoutInflater)
        setContentView(binding.root)

        title = "SMS Reading Test"

        setupRecyclerView()

        if (checkSmsPermission()) {
            loadSmsMessages()
        } else {
            requestSmsPermission()
        }
    }

    private fun setupRecyclerView() {
        smsAdapter = SmsAdapter(smsList)
        binding.recyclerViewSms.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewSms.adapter = smsAdapter
    }

    private fun checkSmsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestSmsPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.READ_SMS),
            SMS_PERMISSION_REQUEST_CODE
        )
    }

    private fun loadSmsMessages() {
        if (!checkSmsPermission()) {
            Toast.makeText(this, "SMS permission required to read messages", Toast.LENGTH_SHORT).show()
            return
        }

        smsList.clear()

        val uri = Uri.parse("content://sms/inbox")
        val cursor: Cursor? = contentResolver.query(uri, null, null, null, "date DESC LIMIT 20")

        cursor?.use {
            val addressIndex = it.getColumnIndex("address")
            val bodyIndex = it.getColumnIndex("body")
            val dateIndex = it.getColumnIndex("date")

            while (it.moveToNext()) {
                val address = it.getString(addressIndex) ?: "Unknown"
                val body = it.getString(bodyIndex) ?: ""
                val date = it.getLong(dateIndex)

                smsList.add(SmsMessage(address, body, date))
            }
        }

        smsAdapter.notifyDataSetChanged()

        if (smsList.isEmpty()) {
            Toast.makeText(this, "No SMS messages found", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == SMS_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadSmsMessages()
            } else {
                Toast.makeText(this, "SMS permission denied", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    companion object {
        private const val SMS_PERMISSION_REQUEST_CODE = 100
    }
}

data class SmsMessage(
    val address: String,
    val body: String,
    val date: Long
)