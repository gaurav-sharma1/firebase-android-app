package com.gaurav.myapp

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.gaurav.myapp.databinding.ActivityMainBinding
import com.google.firebase.Firebase
import com.google.firebase.messaging.messaging
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MyApp1MainActivity"
        private const val NOTIFICATION_REQUEST_CODE = 1234
    }

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Generate new token
        binding.btnGenerateToken.setOnClickListener {
            // 1️⃣ Delete old token
            FirebaseMessaging.getInstance().deleteToken()
                .addOnCompleteListener { deleteTask ->

                    if (!deleteTask.isSuccessful) {
                        Log.e(TAG, "Token deletion failed", deleteTask.exception)
                        return@addOnCompleteListener
                    }

                    Log.d(TAG, "Old token deleted")

                    // 2️⃣ Now request new token
                    FirebaseMessaging.getInstance().token
                        .addOnSuccessListener { newToken ->
                            Log.d(TAG, "New Token: $newToken")
                            // Show in EditText
                            binding.etToken.setText(newToken)
                            Toast.makeText(this, "New Token Generated!", Toast.LENGTH_SHORT).show()
                        }
                }
        }

        binding.btnCopyToken.setOnClickListener {
            val token = binding.etToken.text.toString()

            if (token.isNotEmpty()) {
                val clipboard =
                    getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("FCM Token", token))
                Toast.makeText(this, "Token copied!", Toast.LENGTH_SHORT).show()
            }
        }

        askNotificationPermission()
        logRegToken()
    }


    fun logRegToken() {
        // [START log_reg_token]
        Firebase.messaging.getToken().addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(TAG, "Fetching FCM registration token failed", task.exception)
                return@addOnCompleteListener
            }

            // Get new FCM registration token
            val token = task.result

            // Log and toast
            val msg = "FCM Registration token: $token"
            Log.d(TAG, msg)
            binding.etToken.setText(token)
            Toast.makeText(baseContext, msg, Toast.LENGTH_SHORT).show()
        }
        // [END log_reg_token]
    }

    // [START ask_post_notifications]
    // Declare the launcher at the top of your Activity/Fragment:
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted: Boolean ->
        if (isGranted) {
            // FCM SDK (and your app) can post notifications.
        } else {
            // TODO: Inform user that that your app will not show notifications.
        }
    }

    private fun askNotificationPermission() {
        // This is only necessary for API level >= 33 (TIRAMISU)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                // FCM SDK (and your app) can post notifications.
            } else {
                // Directly ask for the permission
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}