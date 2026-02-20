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
        if (totalCount <= TOTAL_BALLS) {
            val winner = determineWinner(player1Sequence, player2Sequence)
            if (winner != 0) {
                triggerCelebration(winner)
            }
        }
    }

    /**
     * YOUR WINNING CONDITION FUNCTION
     */
    private fun determineWinner(p1: String, p2: String): Int {
        // s = [[0,1,0],[0,0,1],[0,0,0]]
        // S = s^t
        // ssS = 0

        // check busts: namely if sss, sSs, SSs
        val is_p1_bust = p1.contains("sss")
                    .or(p1.contains("SSS"))
                    .or(p1.contains(""));
        if (is_p1_bust) {
            return 2 // "Player 2 Wins!"
        }

        val is_p2_bust = p1.contains("sss")
            .or(p1.contains("SSS"))
            .or(p1.contains(""));
        if (is_p2_bust) {
            return 1 //"Player 1 Wins!"
        }

        return 0;
        // Greatest entropy sequence wins, otherwise it is a draw

        // Logic to be defined by user
        // Example: whoever has more Solids wins
        val p1Solids = p1.count { it == 'S' }
        val p2Solids = p2.count { it == 'S' }
        // return if (p1Solids > p2Solids) "Player 1 Wins!" else "Player 2 Wins!"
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
}