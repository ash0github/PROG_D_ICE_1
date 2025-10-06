package com.bread.ice_1_snakegame

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.random.Random

class GameView : AppCompatActivity() {

    private lateinit var grid: GridLayout
    private lateinit var tvScore: TextView
    private lateinit var btnUp: Button
    private lateinit var btnDown: Button
    private lateinit var btnLeft: Button
    private lateinit var btnRight: Button

    private val numRows = 15
    private val numCols = 15
    private val handler = Handler(Looper.getMainLooper())
    private val snake = mutableListOf<Pair<Int, Int>>()
    private var direction = "RIGHT"
    private var food = Pair(5, 5)
    private var score = 0
    private var running = false
    private lateinit var cells: Array<Array<View>>
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        grid = findViewById(R.id.grid)
        tvScore = findViewById(R.id.tvScore)
        btnUp = findViewById(R.id.btnUp)
        btnDown = findViewById(R.id.btnDown)
        btnLeft = findViewById(R.id.btnLeft)
        btnRight = findViewById(R.id.btnRight)
        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        setupGrid()
        resetGame()

        btnUp.setOnClickListener { if (direction != "DOWN") direction = "UP" }
        btnDown.setOnClickListener { if (direction != "UP") direction = "DOWN" }
        btnLeft.setOnClickListener { if (direction != "RIGHT") direction = "LEFT" }
        btnRight.setOnClickListener { if (direction != "LEFT") direction = "RIGHT" }

        startGame()
    }

    private fun setupGrid() {
        grid.rowCount = numRows
        grid.columnCount = numCols
        cells = Array(numRows) { row ->
            Array(numCols) { col ->
                val view = View(this)
                view.setBackgroundColor(0xFF222222.toInt())
                val params = GridLayout.LayoutParams()
                params.width = 50
                params.height = 50
                grid.addView(view, params)
                view
            }
        }
    }

    private fun resetGame() {
        snake.clear()
        snake.add(Pair(7, 7))
        snake.add(Pair(6, 7))
        snake.add(Pair(5, 7))
        score = 0
        tvScore.text = "Score: $score"
        running = true
        placeFood()
    }

    private fun startGame() {
        handler.post(object : Runnable {
            override fun run() {
                if (running) {
                    moveSnake()
                    drawGrid()
                    handler.postDelayed(this, 200)
                }
            }
        })
    }

    private fun drawGrid() {
        for (r in 0 until numRows) {
            for (c in 0 until numCols) {
                cells[r][c].setBackgroundColor(0xFF222222.toInt())
            }
        }
        for ((r, c) in snake) {
            cells[r][c].setBackgroundColor(0xFF9C27B0.toInt())
        }
        val (fr, fc) = food
        cells[fr][fc].setBackgroundColor(0xFFFF5722.toInt())
    }

    private fun moveSnake() {
        val head = snake.first()
        var newHead = when (direction) {
            "UP" -> Pair(head.first - 1, head.second)
            "DOWN" -> Pair(head.first + 1, head.second)
            "LEFT" -> Pair(head.first, head.second - 1)
            else -> Pair(head.first, head.second + 1)
        }

        if (newHead.first !in 0 until numRows || newHead.second !in 0 until numCols || snake.contains(newHead)) {
            running = false
            showGameOver()
            return
        }

        snake.add(0, newHead)
        if (newHead == food) {
            score += 10
            tvScore.text = "Score: $score"
            placeFood()
        } else {
            snake.removeAt(snake.lastIndex)
        }
    }

    private fun placeFood() {
        do {
            food = Pair(Random.nextInt(numRows), Random.nextInt(numCols))
        } while (snake.contains(food))
    }

    private fun showGameOver() {
        val user = auth.currentUser
        user?.let {
            val uid = it.uid
            val scoreMap = hashMapOf(
                "score" to score,
                "email" to it.email
            )
            db.collection("scores").add(scoreMap)
        }

        AlertDialog.Builder(this)
            .setTitle("Game Over")
            .setMessage("Your Score: $score")
            .setPositiveButton("OK") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }
}
