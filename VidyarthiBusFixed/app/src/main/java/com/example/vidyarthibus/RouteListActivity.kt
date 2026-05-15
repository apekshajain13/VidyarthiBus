package com.example.vidyarthibus

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vidyarthibus.adapter.RouteAdapter
import com.example.vidyarthibus.model.BusRoute
import com.google.firebase.database.*

class RouteListActivity : AppCompatActivity() {

    private lateinit var adapter: RouteAdapter
    private val routesList = mutableListOf<BusRoute>()

    // Keep listener reference so it can be removed in onStop()
    private lateinit var dbRef: DatabaseReference
    private lateinit var routesListener: ValueEventListener

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_route_list)

        findViewById<TextView>(R.id.tvToolbarTitle).text = getString(R.string.title_choose_bus)

        val rvRoutes: RecyclerView = findViewById(R.id.rvRoutes)
        rvRoutes.layoutManager = LinearLayoutManager(this)

        adapter = RouteAdapter(routesList) { route ->
            val intent = Intent(this, CrowdMeterActivity::class.java)
            intent.putExtra("DB_KEY", route.dbKey)
            intent.putExtra("ROUTE_ID", route.routeId)
            intent.putExtra("ROUTE_NAME", route.routeName)
            startActivity(intent)
        }
        rvRoutes.adapter = adapter
    }

    override fun onStart() {
        super.onStart()
        fetchRoutesFromFirebase()
    }

    override fun onStop() {
        super.onStop()
        // Remove listener to prevent memory leaks
        if (::dbRef.isInitialized && ::routesListener.isInitialized) {
            dbRef.removeEventListener(routesListener)
        }
    }

    private fun fetchRoutesFromFirebase() {
        val selectedCollege = intent.getStringExtra("COLLEGE_NAME") ?: ""
        dbRef = FirebaseDatabase.getInstance().reference.child("routes")
        routesListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                routesList.clear()
                for (child in snapshot.children) {
                    val route = child.getValue(BusRoute::class.java)
                    if (route != null && route.college == selectedCollege) {
                        val filteredRoute = route.copy(routeId = child.key ?: "")
                        filteredRoute.dbKey = child.key ?: ""
                        routesList.add(filteredRoute)
                    }
                }
                adapter.updateData(routesList)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@RouteListActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        }
        dbRef.addValueEventListener(routesListener)
    }
}
