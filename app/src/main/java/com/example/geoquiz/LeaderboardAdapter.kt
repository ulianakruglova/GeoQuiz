package com.example.geoquiz

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LeaderboardAdapter(private val users: List<List<String>>) : RecyclerView.Adapter<LeaderboardAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvRank: TextView = view.findViewById(R.id.tvRank)
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvScore: TextView = view.findViewById(R.id.tvScore)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_leaderboard, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = users[position]
        holder.tvRank.text = "${position + 1}."
        holder.tvName.text = user[0] // Ник
        holder.tvScore.text = user[1] // Очки

        // Выделяем топ-3 (нужно было для отображения игроков в рейтинге и проверки работы )
        if (position == 0) holder.tvRank.setTextColor(Color.parseColor("#FFD700")) // Золото
        else if (position == 1) holder.tvRank.setTextColor(Color.parseColor("#C0C0C0")) // Серебро
        else if (position == 2) holder.tvRank.setTextColor(Color.parseColor("#CD7F32")) // Бронза
        else holder.tvRank.setTextColor(Color.parseColor("#FFFFFF"))
    }

    override fun getItemCount() = users.size
}