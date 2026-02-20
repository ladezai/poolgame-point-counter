package com.example.weird8poolgame

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.tabs.TabLayout

// Logic class to hold player data
data class PlayerState(
    val name: String,
    val sequence: String = ""
) {
    val solidCount: Int get() = sequence.count { it == 'S' }
    val stripeCount: Int get() = sequence.count { it == 's' }
    val totalCount: Int get() = sequence.length
}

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

    // Game State
    private var player1 = PlayerState("Player 1")
    private var player2 = PlayerState("Player 2")
    private var currentPlayerIndex = 0 // 0 for Player 1, 1 for Player 2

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
    }

    private fun setupListeners() {
        // Tab Switching
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentPlayerIndex = tab?.position ?: 0
                updateUI()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        // Add Solid
        btnAddSolid.setOnClickListener {
            addBall('S')
        }

        // Add Stripe
        btnAddStripe.setOnClickListener {
            addBall('s')
        }

        // Undo
        btnUndo.setOnClickListener {
            undoLast()
        }

        // Reset
        btnReset.setOnClickListener {
            clearScore()
        }
    }

    private fun addBall(type: Char) {
        val currentPlayer = if (currentPlayerIndex == 0) player1 else player2

        // Game Rules Validation
        if (currentPlayer.totalCount >= 15) return
        if (type == 'S' && currentPlayer.solidCount >= 8) return
        if (type == 's' && currentPlayer.stripeCount >= 7) return

        val newSequence = currentPlayer.sequence + type
        updatePlayerState(newSequence)
    }

    private fun undoLast() {
        val currentPlayer = if (currentPlayerIndex == 0) player1 else player2
        if (currentPlayer.sequence.isNotEmpty()) {
            val newSequence = currentPlayer.sequence.dropLast(1)
            updatePlayerState(newSequence)
        }
    }

    private fun clearScore() {
        updatePlayerState("")
    }

    private fun updatePlayerState(newSequence: String) {
        if (currentPlayerIndex == 0) {
            player1 = player1.copy(sequence = newSequence)
        } else {
            player2 = player2.copy(sequence = newSequence)
        }
        updateUI()
    }

    private fun updateUI() {
        val activePlayer = if (currentPlayerIndex == 0) player1 else player2

        // Update Text
        tvSolidsCount.text = "${activePlayer.solidCount}/8"
        tvStripesCount.text = "${activePlayer.stripeCount}/7"
        tvSequence.text = if (activePlayer.sequence.isEmpty()) "Start Game" else activePlayer.sequence

        // Update Button Logic (Enable/Disable based on rules)
        val isFull = activePlayer.totalCount >= 15
        btnAddSolid.isEnabled = !isFull && activePlayer.solidCount < 8
        btnAddStripe.isEnabled = !isFull && activePlayer.stripeCount < 7

        // Visual feedback for disabled state
        btnAddSolid.alpha = if (btnAddSolid.isEnabled) 1.0f else 0.5f
        btnAddStripe.alpha = if (btnAddStripe.isEnabled) 1.0f else 0.5f
    }
}