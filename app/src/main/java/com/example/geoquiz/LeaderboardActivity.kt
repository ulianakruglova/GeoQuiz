package com.example.geoquiz

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.geoquiz.databinding.ActivityLeaderboardBinding
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class LeaderboardActivity : AppCompatActivity() {
    private var _binding: ActivityLeaderboardBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityLeaderboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        // ЗАГРУЗКА ИЗ FIREBASE
        val db = FirebaseFirestore.getInstance()
        db.collection("leaderboard")
            .orderBy("score", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { result ->
                val usersList = mutableListOf<List<String>>()
                for (document in result) {
                    val nick = document.getString("nickname") ?: "Unknown"
                    val score = document.getDouble("score") ?: 0.0
                    usersList.add(listOf(nick, String.format(java.util.Locale.getDefault(), "%.1f", score)))
                }

                binding.recyclerView.layoutManager = LinearLayoutManager(this)
                binding.recyclerView.adapter = LeaderboardAdapter(usersList)
            }
            .addOnFailureListener { e ->
                println("FIREBASE ERROR: ${e.message}")
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}