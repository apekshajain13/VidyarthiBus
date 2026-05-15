package com.example.vidyarthibus

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val spinnerCollege: Spinner = findViewById(R.id.spinnerCollege)
        val btnGetStarted: Button = findViewById(R.id.btnGetStarted)

        val colleges = listOf(
            "SIT, Mangaluru",
            "Sahyadri College of Engineering and Management, Mangaluru",
            "Canara College, Mangaluru"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, colleges)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCollege.adapter = adapter

        btnGetStarted.setOnClickListener {
            val selectedCollege = spinnerCollege.selectedItem.toString()
            val intent = Intent(this, RouteListActivity::class.java)
            intent.putExtra("COLLEGE_NAME", selectedCollege)
            startActivity(intent)
            finish()
        }
    }
}
