package com.example.poepart_2

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Login : AppCompatActivity() {

    private lateinit var username: EditText
    private lateinit var password: EditText
    private lateinit var loginButton: Button
    private lateinit var registerButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Connect to XML views - IDs match your activity_login.xml
        username = findViewById(R.id.username)
        password = findViewById(R.id.password)
        loginButton = findViewById(R.id.login)
        registerButton = findViewById(R.id.register)

        loginButton.setOnClickListener {
            val usernameInput = username.text.toString().trim()
            val passwordInput = password.text.toString()

            // 1. Empty check
            if (usernameInput.isEmpty()) {
                username.error = "Username is required"
                username.requestFocus()
                return@setOnClickListener
            }

            // 2. Email format check - since your hint says "Username" but you used Patterns.EMAIL_ADDRESS before
            if (!isValidEmail(usernameInput)) {
                username.error = "Enter a valid email"
                username.requestFocus()
                return@setOnClickListener
            }

            // 3. Empty password check
            if (passwordInput.isEmpty()) {
                password.error = "Password is required"
                password.requestFocus()
                return@setOnClickListener
            }

            // 4. Password strength check - uncomment if you want this on LOGIN too
            // Normally you DON'T do this on login, only on register
            /*
            val (isValid, message) = isValidPassword(passwordInput)
            if (!isValid) {
                password.error = message
                password.requestFocus()
                return@setOnClickListener
            }
            */

            // 5. Clear errors if everything passed
            username.error = null
            password.error = null

            Log.i("Test", "Username: $usernameInput Password: $passwordInput")
            Toast.makeText(this, "Logging in...", Toast.LENGTH_SHORT).show()

            // TODO: Add your Firebase / backend login logic here
            // val intent = Intent(this, HomeActivity::class.java)
            // startActivity(intent)
            // finish()
        }

        registerButton.setOnClickListener {
            val intent = Intent(this@Login, Register::class.java)
            startActivity(intent)
        }
    }

    // Helper function: checks if string is valid email format
    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}