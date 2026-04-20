package com.example.zd2_1_nabrodov

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.google.android.material.snackbar.Snackbar

const val PREFS = "LoginPrefs"
const val KEY_EMAIL = "Email"
const val KEY_PASSWORD = "Password"

class LoginActivity : AppCompatActivity() {
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val button = findViewById<Button>(R.id.buttonEnter)
        val emailText = findViewById<EditText>(R.id.emailText)
        val passwordText = findViewById<EditText>(R.id.passwordText)

        sharedPreferences = getSharedPreferences(PREFS, MODE_PRIVATE)

        emailText.setText(sharedPreferences.getString(KEY_EMAIL, ""))
        passwordText.setText(sharedPreferences.getString(KEY_PASSWORD, ""))

        button.setOnClickListener {
            val email = emailText.text.toString().trim()
            val password = passwordText.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                sharedPreferences.edit {
                    putString(KEY_EMAIL, email)
                    putString(KEY_PASSWORD, password)
                }

                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                finish()
            } else {
                Snackbar.make(button, R.string.fill_all_fields, Snackbar.LENGTH_SHORT).show()
            }
        }
    }
}
