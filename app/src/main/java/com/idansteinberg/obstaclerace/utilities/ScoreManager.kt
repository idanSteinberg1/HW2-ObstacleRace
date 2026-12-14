package com.idansteinberg.obstaclerace.utilities

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.idansteinberg.obstaclerace.model.Score

/** Keeps the top 10 scores since the app was installed - JSON (Gson) in SharedPreferences. */
class ScoreManager private constructor() {

    private val gson = Gson()

    companion object {
        @Volatile
        private var instance: ScoreManager? = null

        fun init(): ScoreManager {
            return instance ?: synchronized(this) {
                instance ?: ScoreManager().also { instance = it }
            }
        }

        fun getInstance(): ScoreManager {
            return instance ?: throw IllegalStateException(
                "ScoreManager must be initialized by calling init() before use."
            )
        }
    }

    fun getTopScores(): List<Score> {
        val json = SharedPreferencesManager.getInstance()
            .getString(Constants.SP_KEYS.HIGH_SCORES, "")
        if (json.isEmpty())
            return emptyList()
        return try {
            gson.fromJson(json, Array<Score>::class.java)
                ?.toList()
                ?.sortedByDescending { it.score }
                ?: emptyList()
        } catch (e: JsonSyntaxException) {
            emptyList()
        }
    }

    /** Saves the score if it is in the top 10. Returns its place (1-10), or -1 if it didn't make it. */
    fun addScore(score: Score): Int {
        val topScores = (getTopScores() + score)
            .sortedByDescending { it.score }
            .take(Constants.HighScores.MAX_RECORDS)

        SharedPreferencesManager.getInstance()
            .putString(Constants.SP_KEYS.HIGH_SCORES, gson.toJson(topScores))

        val index = topScores.indexOf(score)
        return if (index >= 0) index + 1 else -1
    }
}
