package com.example.snakeice

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class LeaderboardActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var recyclerView: RecyclerView
    private lateinit var leaderboardList: ArrayList<PlayerScore>
    private lateinit var adapter: LeaderboardAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)

        db = FirebaseFirestore.getInstance()
        recyclerView = findViewById(R.id.recyclerLeaderboard)
        recyclerView.layoutManager = LinearLayoutManager(this)
        leaderboardList = ArrayList()
        adapter = LeaderboardAdapter(leaderboardList)
        recyclerView.adapter = adapter

        loadLeaderboard()
    }

    private fun loadLeaderboard() {
        db.collection("leaderboard")
            .orderBy("score", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(10)
            .get()
            .addOnSuccessListener { documents ->
                leaderboardList.clear()
                for (doc in documents) {
                    val username = doc.getString("username") ?: "Unknown"
                    val score = doc.getLong("score")?.toInt() ?: 0
                    leaderboardList.add(PlayerScore(username, score))
                }
                adapter.notifyDataSetChanged()
            }
    }
}
