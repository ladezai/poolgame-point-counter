package com.example.weird8poolgame

import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.tabs.TabLayout

class MainActivity : AppCompatActivity() {

    // UI Components
    private lateinit var tabLayout: TabLayout
    private lateinit var tvSolidsCount: TextView
    private lateinit var tvStripesCount: TextView
    private lateinit var tvSequence: TextView
    private lateinit var btnAddSolid: Button
    private lateinit var btnAddStripe: Button
    private lateinit var btnReset: Button
    private lateinit var btnUndo: Button
    private lateinit var celebrationOverlay: View

    // Game State
    private var player1Sequence = ""
    private var player2Sequence = ""
    private var currentPlayerIndex = 0 // 0 for Player 1, 1 for Player 2

    // Shared Pool Constants
    private val MAX_SOLIDS = 8
    private val MAX_STRIPES = 7
    private val TOTAL_BALLS = MAX_SOLIDS + MAX_STRIPES

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        setupListeners()
        updateUI()
    }

    private fun initializeViews() {
        tabLayout = findViewById(R.id.tabLayout)
        tvSolidsCount = findViewById(R.id.tvSolidsCount)
        tvStripesCount = findViewById(R.id.tvStripesCount)
        tvSequence = findViewById(R.id.tvSequence)
        btnAddSolid = findViewById(R.id.btnAddSolid)
        btnAddStripe = findViewById(R.id.btnAddStripe)
        btnReset = findViewById(R.id.btnReset)
        btnUndo = findViewById(R.id.btnUndo)

        // Assuming you add a view for animation in your XML or use the root
        celebrationOverlay = findViewById(android.R.id.content)
    }

    private fun setupListeners() {
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentPlayerIndex = tab?.position ?: 0
                updateUI()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        btnAddSolid.setOnClickListener { addBall('S') }
        btnAddStripe.setOnClickListener { addBall('s') }
        btnUndo.setOnClickListener { undoLast() }
        btnReset.setOnClickListener { resetGame() }
    }

    private fun addBall(type: Char) {
        val totalSolids = (player1Sequence + player2Sequence).count { it == 'S' }
        val totalStripes = (player1Sequence + player2Sequence).count { it == 's' }

        if (type == 'S' && totalSolids >= MAX_SOLIDS) return
        if (type == 's' && totalStripes >= MAX_STRIPES) return

        if (currentPlayerIndex == 0) {
            player1Sequence += type
        } else {
            player2Sequence += type
        }

        updateUI()
        checkGameEnd()
    }

    private fun undoLast() {
        if (currentPlayerIndex == 0 && player1Sequence.isNotEmpty()) {
            player1Sequence = player1Sequence.dropLast(1)
        } else if (currentPlayerIndex == 1 && player2Sequence.isNotEmpty()) {
            player2Sequence = player2Sequence.dropLast(1)
        }
        updateUI()
    }

    private fun resetGame() {
        player1Sequence = ""
        player2Sequence = ""
        updateUI()
    }

    private fun updateUI() {
        val combined = player1Sequence + player2Sequence
        val remainingSolids = MAX_SOLIDS - combined.count { it == 'S' }
        val remainingStripes = MAX_STRIPES - combined.count { it == 's' }

        tvSolidsCount.text = "$remainingSolids Left"
        tvStripesCount.text = "$remainingStripes Left"

        tvSequence.text = if (currentPlayerIndex == 0) {
            if (player1Sequence.isEmpty()) "Start P1" else player1Sequence
        } else {
            if (player2Sequence.isEmpty()) "Start P2" else player2Sequence
        }

        btnAddSolid.isEnabled = remainingSolids > 0
        btnAddStripe.isEnabled = remainingStripes > 0
    }

    private fun checkGameEnd() {
        val totalCount = (player1Sequence + player2Sequence).length
        // Checks only in case the game is still on.
        if (totalCount < TOTAL_BALLS) {
            val winner = determineWinner(player1Sequence, player2Sequence)
            if (winner != 0) {
                triggerCelebration(winner)
            }
        }
        else if (totalCount == TOTAL_BALLS) {
            val winner = determineWinner(player1Sequence, player2Sequence)
            if (winner == 0) {
                triggerDrawCelebration()
            } else {
                triggerCelebration(winner)
            }
        }
    }

    /**
     * YOUR WINNING CONDITION FUNCTION
     */
    private fun determineWinner(p1: String, p2: String): Int {
        // check busts: namely if sss, sSs, SSs
        val new_p1 = p1.replace("SsS", "S")
            .replace("sSs", "s")
        val is_p1_bust = new_p1.contains("sss")
                    .or(new_p1.contains("SSS"))
        if (is_p1_bust) {
            return 2 // "Player 2 Wins!"
        }

        // check busts: namely if sss, sSs, SSs
        val new_p2 = p2.replace("SsS", "S")
            .replace("sSs", "s")
        val is_p2_bust = new_p2.contains("sss")
            .or(new_p2.contains("SSS"))
        if (is_p2_bust) {
            return 1 // "Player 2 Wins!"
        }

        // In case we have completed the game, check what is the most alternating sequence.
        if (p1.length + p2.length >= 15) {
            var p1_score = 0
            var prev_char: Char = ' '
            for (c in p1) {
                if (c == prev_char) {
                    p1_score -= 1
                }
                else {
                    p1_score += 1
                }
                prev_char = c
            }

            var p2_score = 0
            prev_char = ' '
            for (c in p2) {
                if (c == prev_char) {
                    p2_score -= 1
                }
                else {
                    p2_score += 1
                }
                prev_char = c
            }

            if (p1_score > p2_score) {
                return 1
            }
            else if (p1_score < p2_score) {
                return 2
            }
            else {
                return 0
            }
        } else {
            return 0
        }
    }

    private fun triggerCelebration(player_id: Int) {
        tvSequence.text = "Player ${player_id} Wins!"

        // Simple scale and alpha animation for the sequence text as a celebration
        tvSequence.animate()
            .scaleX(1.5f)
            .scaleY(1.5f)
            .alpha(0.5f)
            .setDuration(500)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                tvSequence.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .alpha(1.0f)
                    .setDuration(500)
                    .start()
            }.start()
    }

    private fun triggerDrawCelebration() {
        tvSequence.text = "It's a Draw!"

        // Simple scale and alpha animation for the sequence text as a celebration
        tvSequence.animate()
            .scaleX(1.5f)
            .scaleY(1.5f)
            .alpha(0.5f)
            .setDuration(500)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                tvSequence.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .alpha(1.0f)
                    .setDuration(500)
                    .start()
            }.start()
    }
}