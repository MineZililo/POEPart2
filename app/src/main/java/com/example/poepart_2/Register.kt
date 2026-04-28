package com.example.poepart_2

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class Register : AppCompatActivity() {

    private lateinit var name: EditText
    private lateinit var surname: EditText
    private lateinit var username: EditText
    private lateinit var email: EditText
    private lateinit var password: EditText
    private lateinit var confirmPassword: EditText
    private lateinit var phoneNumber: EditText
    private lateinit var btnRegister: Button
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        dbHelper = DatabaseHelper(this)

        name = findViewById(R.id.name)
        surname = findViewById(R.id.surname)
        username = findViewById(R.id.username)
        email = findViewById(R.id.email)
        password = findViewById(R.id.password)
        confirmPassword = findViewById(R.id.confirm_password)
        phoneNumber = findViewById(R.id.phone_number)
        btnRegister = findViewById(R.id.register)

        btnRegister.setOnClickListener {
            if (validateInputs()) {
                registerUser()
            }
        }
    }

    private fun validateInputs(): Boolean {
        val nameInput = name.text.toString().trim()
        val surnameInput = surname.text.toString().trim()
        val usernameInput = username.text.toString().trim()
        val emailInput = email.text.toString().trim()
        val passwordInput = password.text.toString().trim()
        val confirmPasswordInput = confirmPassword.text.toString().trim()
        val phoneInput = phoneNumber.text.toString().trim()

        // 1. EMPTY FIELD CHECK
        if (nameInput.isEmpty()) {
            name.error = "Name is required"
            name.requestFocus()
            return false
        }

        if (surnameInput.isEmpty()) {
            surname.error = "Surname is required"
            surname.requestFocus()
            return false
        }

        if (usernameInput.isEmpty()) {
            username.error = "Username is required"
            username.requestFocus()
            return false
        }

        if (emailInput.isEmpty()) {
            email.error = "Email is required"
            email.requestFocus()
            return false
        }

        if (passwordInput.isEmpty()) {
            password.error = "Password is required"
            password.requestFocus()
            return false
        }

        if (confirmPasswordInput.isEmpty()) {
            confirmPassword.error = "Confirm your password"
            confirmPassword.requestFocus()
            return false
        }

        if (phoneInput.isEmpty()) {
            phoneNumber.error = "Phone number is required"
            phoneNumber.requestFocus()
            return false
        }

        // 2. EMAIL VALIDATION
        if (!Patterns.EMAIL_ADDRESS.matcher(emailInput).matches()) {
            email.error = "Enter a valid email address"
            email.requestFocus()
            return false
        }

        // 3. PHONE NUMBER VALIDATION
        if (!phoneInput.matches(Regex("^(\\+27|0)[6-8][0-9]{8}$"))) {
            phoneNumber.error = "Enter valid SA number: 0821234567"
            phoneNumber.requestFocus()
            return false
        }

        // 4. PASSWORD STRENGTH - YOUR BETTER VERSION
        val (isValidPass, passMessage) = isValidPassword(passwordInput)
        if (!isValidPass) {
            password.error = passMessage
            password.requestFocus()
            return false
        }

        // 5. PASSWORD MATCH CHECK
        if (passwordInput != confirmPasswordInput) {
            confirmPassword.error = "Passwords do not match"
            confirmPassword.requestFocus()
            return false
        }

        // 6. CHECK DUPLICATES
        if (dbHelper.isUsernameTaken(usernameInput)) {
            username.error = "Username already taken"
            username.requestFocus()
            return false
        }

        if (dbHelper.isEmailTaken(emailInput)) {
            email.error = "Email already registered"
            email.requestFocus()
            return false
        }

        return true
    }

    // Your password function - moved to class level
    private fun isValidPassword(password: String): Pair<Boolean, String> {
        if (password.length < 12) {
            return false to "Password must be at least 12 characters"
        }

        val hasUpper = password.any { it.isUpperCase() }
        val hasLower = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSpecial = password.any { !it.isLetterOrDigit() }

        return when {
            !hasUpper -> false to "Add at least one uppercase letter (A-Z)"
            !hasLower -> false to "Add at least one lowercase letter (a-z)"
            !hasDigit -> false to "Add at least one number (0-9)"
            !hasSpecial -> false to "Add at least one symbol: !@#$%^&*"
            else -> true to "Strong password"
        }
    }

    private fun registerUser() {
        val nameInput = name.text.toString().trim()
        val surnameInput = surname.text.toString().trim()
        val usernameInput = username.text.toString().trim()
        val emailInput = email.text.toString().trim()
        val passwordInput = password.text.toString().trim()
        val phoneInput = phoneNumber.text.toString().trim() // <- YOU FORGOT THIS IN VERSION 2

        val result = dbHelper.insertUser(
            usernameInput,
            nameInput,
            surnameInput,
            emailInput,
            passwordInput,
            phoneInput // <- PASS IT HERE
        )

        if (result > 0) {
            Toast.makeText(this, "Registration successful", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, Login::class.java))
            finish()
        } else {
            Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show()
        }
    }
}