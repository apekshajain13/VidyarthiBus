package com.example.vidyarthibus

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vidyarthibus.adapter.AlternativeAdapter
import com.example.vidyarthibus.model.Alternative
import com.google.firebase.database.*

class AlternativesActivity : AppCompatActivity() {

    private lateinit var adapter: AlternativeAdapter
    private val alternativesList = mutableListOf<Alternative>()

    // Keep listener reference so it can be removed in onStop()
    private lateinit var dbRef: DatabaseReference
    private lateinit var altListener: ValueEventListener

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alternatives)

        supportActionBar?.apply {
            title = "Shared Auto Contacts"
            setDisplayHomeAsUpEnabled(true)
        }

        val rvAlternatives: RecyclerView = findViewById(R.id.rvAlternatives)
        rvAlternatives.layoutManager = LinearLayoutManager(this)
        adapter = AlternativeAdapter(alternativesList)
        rvAlternatives.adapter = adapter
    }

    override fun onStart() {
        super.onStart()
        fetchAlternativesFromFirebase()
    }

    override fun onStop() {
        super.onStop()
        // Remove listener to prevent memory leaks
        if (::dbRef.isInitialized && ::altListener.isInitialized) {
            dbRef.removeEventListener(altListener)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish() // use finish() instead of deprecated onBackPressed()
        return true
    }

    private fun fetchAlternativesFromFirebase() {
        dbRef = FirebaseDatabase.getInstance().reference.child("alternatives")
        altListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                alternativesList.clear()
                for (altSnapshot in snapshot.children) {
                    val alt = altSnapshot.getValue(Alternative::class.java)
                    alt?.let { alternativesList.add(it) }
                }
                adapter.updateData(alternativesList)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@AlternativesActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        }
        dbRef.addValueEventListener(altListener)
    }
}
