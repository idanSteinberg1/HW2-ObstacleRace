package com.idansteinberg.obstaclerace.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textview.MaterialTextView
import com.idansteinberg.obstaclerace.R
import com.idansteinberg.obstaclerace.interfaces.Callback_HighScoreClicked
import com.idansteinberg.obstaclerace.model.Score
import com.idansteinberg.obstaclerace.utilities.ScoreManager
import com.idansteinberg.obstaclerace.utilities.SignalManager

class HighScoreFragment : Fragment() {

    private lateinit var highScore_RV_scores: RecyclerView

    private lateinit var highScore_LBL_empty: MaterialTextView

    var callbackHighScoreClicked: Callback_HighScoreClicked? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val v: View = inflater.inflate(R.layout.fragment_high_score, container, false)
        findViews(v)
        initViews()
        return v
    }

    private fun findViews(view: View) {
        highScore_RV_scores = view.findViewById(R.id.highScore_RV_scores)
        highScore_LBL_empty = view.findViewById(R.id.highScore_LBL_empty)
    }

    private fun initViews() {
        val scores = ScoreManager.getInstance().getTopScores()

        highScore_LBL_empty.visibility = if (scores.isEmpty()) View.VISIBLE else View.GONE
        highScore_RV_scores.layoutManager = LinearLayoutManager(requireContext())
        highScore_RV_scores.adapter = ScoreAdapter(scores) { score -> scoreClicked(score) }
    }

    private fun scoreClicked(score: Score) {
        val lat = score.lat
        val lon = score.lon
        if (lat == null || lon == null) {
            SignalManager.getInstance().toast(getString(R.string.no_location_for_score))
            return
        }
        callbackHighScoreClicked?.highScoreItemClicked(lat, lon)
    }
}
