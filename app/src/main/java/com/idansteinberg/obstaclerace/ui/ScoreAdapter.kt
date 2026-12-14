package com.idansteinberg.obstaclerace.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textview.MaterialTextView
import com.idansteinberg.obstaclerace.R
import com.idansteinberg.obstaclerace.model.Score
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScoreAdapter(
    private val scores: List<Score>,
    private val onScoreClicked: (Score) -> Unit
) : RecyclerView.Adapter<ScoreAdapter.ScoreViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScoreViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_score, parent, false)
        return ScoreViewHolder(view)
    }

    override fun onBindViewHolder(holder: ScoreViewHolder, position: Int) {
        val score = scores[position]
        val context = holder.itemView.context

        holder.score_LBL_rank.text = context.getString(R.string.rank, position + 1)
        holder.score_LBL_score.text = score.score.toString()
        holder.score_LBL_details.text = context.getString(
            R.string.score_details,
            score.distance,
            score.coins,
            dateFormat.format(Date(score.timestamp))
        )
        holder.score_LBL_location.visibility =
            if (score.hasLocation) View.VISIBLE else View.INVISIBLE

        holder.itemView.setOnClickListener { onScoreClicked(score) }
    }

    override fun getItemCount(): Int = scores.size

    class ScoreViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val score_LBL_rank: MaterialTextView = itemView.findViewById(R.id.score_LBL_rank)
        val score_LBL_score: MaterialTextView = itemView.findViewById(R.id.score_LBL_score)
        val score_LBL_details: MaterialTextView = itemView.findViewById(R.id.score_LBL_details)
        val score_LBL_location: MaterialTextView = itemView.findViewById(R.id.score_LBL_location)
    }
}
