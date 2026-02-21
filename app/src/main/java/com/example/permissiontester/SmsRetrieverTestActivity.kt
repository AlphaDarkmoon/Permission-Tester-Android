package com.example.permissiontester

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.permissiontester.databinding.ActivitySmsRetrieverTestBinding
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status
import com.google.android.gms.tasks.Task

class SmsRetrieverTestActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySmsRetrieverTestBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySmsRetrieverTestBinding.inflate(layoutInflater)
        setContentView(binding.root)

        title = "SMS Retriever API Test"

        binding.btnStartRetriever.setOnClickListener {
            startSmsRetriever()
        }

        binding.btnStopRetriever.setOnClickListener {
            stopSmsRetriever()
        }

        updateStatus("Ready to test SMS Retriever API")
    }

    private fun startSmsRetriever() {
        updateStatus("Starting SMS Retriever...")

        val task: Task<Void> = SmsRetriever.getClient(this).startSmsRetriever()

        task.addOnSuccessListener {
            updateStatus("SMS Retriever started successfully!\n\nWaiting for SMS with app hash...\n\nSend a test SMS containing your app hash to test this feature.")
            binding.btnStartRetriever.isEnabled = false
            binding.btnStopRetriever.isEnabled = true
        }

        task.addOnFailureListener { e ->
            updateStatus("Failed to start SMS Retriever: ${e.message}")
            Toast.makeText(this, "Failed to start SMS Retriever", Toast.LENGTH_SHORT).show()
        }
    }

    private fun stopSmsRetriever() {
        // Note: SMS Retriever doesn't have a direct stop method
        // It automatically times out after 5 minutes
        updateStatus("SMS Retriever will timeout automatically after 5 minutes.\n\nTo test again, use the Start button.")
        binding.btnStartRetriever.isEnabled = true
        binding.btnStopRetriever.isEnabled = false
    }

    private fun updateStatus(message: String) {
        binding.tvStatus.text = message
    }

    override fun onResume() {
        super.onResume()
        // Check if we received any SMS while the app was in background
        val smsRetrieverIntent = intent
        if (smsRetrieverIntent != null && smsRetrieverIntent.hasExtra(SmsRetriever.EXTRA_SMS_MESSAGE)) {
            val message = smsRetrieverIntent.getStringExtra(SmsRetriever.EXTRA_SMS_MESSAGE)
            updateStatus("SMS Received via Retriever:\n\n$message")
        }
    }
}