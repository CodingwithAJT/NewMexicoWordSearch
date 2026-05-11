package com.tofuturemedia.game

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.MotionEvent
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlinx.android.synthetic.main.beginning.*
import kotlinx.android.synthetic.main.wordsearch.*
import kotlin.math.abs
import kotlin.random.Random
import androidx.appcompat.app.AlertDialog
import kotlinx.android.synthetic.main.activity_main.*

class MainActivity : AppCompatActivity() {

    private var gridSize = 10 // Default size, can be changed dynamically
    private lateinit var gridLayout: GridLayout
    private lateinit var scoreText: TextView
    private lateinit var wordListText: TextView
    private lateinit var cellViews: Array<Array<TextView>>
    val endangeredAnimals = listOf(
            "BLACKFOOTEDFERRE", "RIOGRANDECUTTHROA", "JAVANMINK", "NEWMEXICOBLACKBEA", "PEREGRINEFALCON",
            "SOUTHWESTERNWILD", "LACELESSSKINK", "RIOGRANDESILVER", "ZEBRABACKSNAKE", "SANDIAHAWKMOTH",
            "CHIRICAHUAGRAYWO", "AMERICANBURROWIN", "BIGHORN", "MEXICOWOLF", "RIOGRANDEHOPPER",
            "YELLOWBILLEDCUCK", "PRONGHORNANTLOPE", "MOUNTAINLOMA", "WESTERNRATTLESN", "ROCKYMTNPINECONE",
            "NEWXMEXICOBAT", "SILVERBELLYBAT", "SWIFTFOX", "RIOGRANDETOAD", "NEWMEXICOCOTTON",
            "MOUNTAINLION", "WOLVERINE", "RINGTAIL", "TEXASPARKER", "LEASTTERN",
            "NEWXMEXICORAT", "CHIHUAHUAWOLF", "DESERTTORTOISE", "GRANDEMYSID", "BOBCAT",
            "SANDHILLCRANE", "PARKERBEE", "LOVELYBUNTING", "BROADTAILEDHUM", "GILAFORESTRAT",
            "RIOGRANDECHUB", "MEXICOWOLFSUB", "SWIFTS", "CLARKSSPIDER", "WOODRAT",
            "HERRINGGULL", "CHUCKWALLA", "GIANTRIVEROT", "TARANTULA", "SPOTTEDOWL"
    ).map { it.replace(" ", "") }
    val endangeredPlants = listOf(
            "GILAWOODWRENCH", "PUEBLOBALM", "SANDHILLMILKWEED", "NEWMEXICOCATCLAW", "CLUBHAIRSAGE",
            "SOUTHWESTERNRAGW", "WESTERNPRICKLY", "LOBELIA", "PINKSANDVERBENA", "RIOGRANDEBELLFLW",
            "PLANTAGO", "SANDCOCKLE", "DESERTMARIGOLD", "THREESTAMMER", "CHIHUAHUACHAPARR",
            "NEWXMEXICOBLU", "WILDONION", "SPLENDIDMILKWEED", "MEXICOCATCHFLY", "RIOGRANDEFOXG",
            "SILVERBELLFLOWE", "WESTERNWILLOW", "BRUSHGENISTA", "NEWXMEXICOFERN", "DESERTPRICKLE",
            "MOUNTAINPENST", "SANDDUNEGRASS", "TEXASBLUEBONNET", "WHITEWILLOW", "DUNEGRASS",
            "SOUTHWESTERNWIL", "ALBUQUERQUEMINT", "RIOGRANDEIRIS", "NEWXMEXICOCRESS", "DESERTLILAC",
            "GIANTSESSLERIA", "SANDDUNESAGE", "SILVERLEAF", "THORNBUSH", "DUNEVINE",
            "RIOGRANDEPEARL", "REDBARK", "BLUEBELLS", "SANDVERBENA", "SAGEBRUSH",
            "CHIHUAHUASAGE", "RIOGRANDEROSE", "TARPLANT", "MOUNTAINMAHOG", "COTTONWOOD"
    ).map { it.replace(" ", "") }
    val citiesNewMexico = listOf(
            "ALBUQUERQUE", "SANTAFE", "LASCRUCES", "RIORANCHO", "SANDIAPARK", "ESPANOLA", "TAOS",
            "LOSLUNAS", "HOBBS", "CARLSBAD", "CLAYTON", "DEVERAUX", "FARMINGTON", "GRANTS",
            "HATCH", "LASVEGASNM", "LOSALAMOS", "PORTALES", "ROSWELL", "RUIDOSO", "SILVERCITY",
            "SOCORRO", "TUCUMCARI", "VALENCIA", "ZUNI", "ARTESIA", "BAYARD", "CLOVIS", "DEMING",
            "EUNICE", "FLORENCE", "GALLUP", "HURLEY", "JEMEZSPRINGS", "CARRIZOZO", "CHAMA",
            "CUBA", "DULCE", "ESTANCIA", "GRANDE", "LORDSBURG", "MORIARTY", "PECOS", "RATON",
            "RODEO", "SANDIA", "SILVER", "TATUM", "TEXICO", "VADO", "WAGONMOUND"
    ).map { it.replace(" ", "") }
    private var score = 0
    private val foundWords = mutableSetOf<String>()
    private val foundCells = mutableSetOf<Pair<Int, Int>>()
    private val selectedPath = mutableListOf<Pair<Int, Int>>()
    private val occupiedPositions = mutableSetOf<Pair<Int, Int>>()

    // A large list of valid words (you can add more)
    private var validWords: List<String> = listOf()

    private var startRow: Int? = null
    private var startCol: Int? = null
    private var direction = Direction.NONE

    enum class Direction {
        NONE,
        HORIZONTAL, HORIZONTAL_BACKWARD,
        VERTICAL, VERTICAL_BACKWARD,
        DIAGONAL, DIAGONAL_BACKWARD,
        DIAGONAL_UP_RIGHT, DIAGONAL_DOWN_LEFT
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.beginning)

        wordSearchButton.setOnClickListener {
            setContentView(R.layout.wordsearch)
            BackButton.setOnClickListener {
                val intent = Intent(this, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                finish()
            }
            animalsEasyButton.setOnClickListener { setContentView(R.layout.activity_main);gridSize=12;validWords = endangeredAnimals;word();  }
            animalsMediumButton.setOnClickListener { setContentView(R.layout.activity_main);gridSize=15;validWords = endangeredAnimals;word(); }
            animalsHardButton.setOnClickListener { setContentView(R.layout.activity_main);gridSize=18;validWords = endangeredAnimals;word();  }
            plantsEasyButton.setOnClickListener { setContentView(R.layout.activity_main);gridSize=12;validWords = endangeredPlants;word();   }
            plantsMediumButton.setOnClickListener { setContentView(R.layout.activity_main);gridSize=15;validWords = endangeredPlants;word();   }
            placesEasyButton.setOnClickListener { setContentView(R.layout.activity_main);gridSize=12;validWords = citiesNewMexico;word(); }
            placesMediumButton.setOnClickListener { setContentView(R.layout.activity_main);gridSize=15;validWords = citiesNewMexico;word();   }
        }
        }

    private fun word(){

        gridLayout = findViewById(R.id.wordSearchGrid)
        scoreText = findViewById(R.id.scoreText)
        wordListText = findViewById(R.id.wordListText)

        val titleText = findViewById<TextView>(R.id.titleText)
        titleText.text = "Custom Word Search Game"

        gridLayout.rowCount = gridSize
        gridLayout.columnCount = gridSize
// Get screen width (in pixels)
        val screenWidth = resources.displayMetrics.widthPixels

// Get screen height (in pixels)
        val screenHeight = resources.displayMetrics.heightPixels

// Get the padding of the grid layout (to avoid the cells being too large)
        val padding = gridLayout.paddingLeft + gridLayout.paddingRight

// Calculate the available width and height for the grid (screen width/height minus padding)
        val availableWidth = screenWidth - padding
        val availableHeight = screenHeight - gridLayout.paddingTop - gridLayout.paddingBottom

// Calculate the maximum possible cell size, now subtracting a margin factor
        val cellSize = ((availableWidth.coerceAtMost(availableHeight)) / gridSize) * 0.85 // Scale by 85% to add some margin

// Create grid cells dynamically
        cellViews = Array(gridSize) { row ->
            Array(gridSize) { col ->
                val cell = TextView(this)

                // Set the text for each cell to a random letter
                cell.text = ('A'..'Z').random().toString()

                // Set text size for each cell (adjusted for better fit)
                cell.textSize = 15f // Slightly smaller text size to fit better
                cell.setTextColor(Color.BLACK)
                cell.setBackgroundColor(Color.parseColor("#D7CCC8"))
                cell.gravity = android.view.Gravity.CENTER

                // Create layout parameters for each cell
                val params = GridLayout.LayoutParams()
                params.width = cellSize.toInt()
                params.height = cellSize.toInt()

                // Set cell layout parameters
                cell.layoutParams = params

                // Add cell to the grid layout
                gridLayout.addView(cell)
                cell
            }
    }

        // Choose a random number of words from the valid words
        val numberOfWords = 8 // You can modify this to change the number of words
        val wordsToPlace = validWords.shuffled().take(numberOfWords)

        // Place words randomly in the grid
        placeWordsInGrid(wordsToPlace)


        gridLayout.setOnTouchListener { view, event ->
            val location = IntArray(2)
            view.getLocationOnScreen(location)

            // Adjust the touch position to be relative to the grid
            val gridX = event.rawX.toInt() - location[0] - gridLayout.paddingLeft
            val gridY = event.rawY.toInt() - location[1] - gridLayout.paddingTop

            // Calculate the available width and height for the grid
            val availableWidth = view.width - gridLayout.paddingLeft - gridLayout.paddingRight
            val availableHeight = view.height - gridLayout.paddingTop - gridLayout.paddingBottom

            // Calculate the cell size (assuming a square grid for simplicity)
            val cellSize = (availableWidth.coerceAtMost(availableHeight)) / gridSize

            // Adjust the gridX and gridY positions to the grid's cell size (also adding a slight offset for accuracy)
            val col = ((gridX + cellSize / 2) / cellSize).coerceIn(0, gridSize - 1)  // Half-cell offset
            val row = ((gridY + cellSize / 2) / cellSize).coerceIn(0, gridSize - 1)  // Half-cell offset

            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    resetSelection()  // Reset any previous selection when a new touch starts
                    if (row in 0 until gridSize && col in 0 until gridSize) {
                        startRow = row
                        startCol = col
                        direction = Direction.NONE
                        selectCell(row, col) // Select the first cell
                    }
                }

                MotionEvent.ACTION_MOVE -> {
                    if (startRow != null && startCol != null && row in 0 until gridSize && col in 0 until gridSize) {
                        val lastPos = selectedPath.lastOrNull()
                        val currentPos = Pair(row, col)

                        // Prevent reprocessing the same cell
                        if (currentPos != lastPos) {
                            val dr = row - startRow!!
                            val dc = col - startCol!!

                            // Set direction only once after first move
                            if (direction == Direction.NONE && selectedPath.size == 1) {
                                direction = when {
                                    dr == dc && dr > 0 -> Direction.DIAGONAL
                                    dr == dc && dr < 0 -> Direction.DIAGONAL_BACKWARD
                                    dr == -dc && dr < 0 -> Direction.DIAGONAL_UP_RIGHT
                                    dr == -dc && dr > 0 -> Direction.DIAGONAL_DOWN_LEFT
                                    dr == 0 && dc > 0 -> Direction.HORIZONTAL
                                    dr == 0 && dc < 0 -> Direction.HORIZONTAL_BACKWARD
                                    dc == 0 && dr > 0 -> Direction.VERTICAL
                                    dc == 0 && dr < 0 -> Direction.VERTICAL_BACKWARD
                                    else -> Direction.NONE
                                }
                            }

                            // If direction is valid, continue selection strictly in that direction
                            if (direction != Direction.NONE && lastPos != null) {
                                val expectedNext = nextPosition(lastPos, direction)

                                if (expectedNext == currentPos) {
                                    selectCell(row, col)
                                }
                            }
                        }
                    }
                }

                MotionEvent.ACTION_UP -> {
                    val word = buildWordFromPath()
                    val reversedWord = word.reversed()

                    val matchedWord = when {
                        word in validWords -> word
                        reversedWord in validWords -> reversedWord
                        else -> null
                    }

                    if (matchedWord != null && matchedWord !in foundWords) {
                        foundWords.add(matchedWord)
                        score += matchedWord.length * 10
                        scoreText.text = "Score: $score"
                        highlightWordAsFound(matchedWord)
                        if (foundWords.size == wordListText.text.lines().count { it.isNotBlank() }) {
                            showEndGameDialog()
                        }
                    } else {
                        resetSelection()
                    }

                    startRow = null
                    startCol = null
                    direction = Direction.NONE
                }
            }

            true
        }
    }



    private fun placeWordsInGrid(words: List<String>) {
        val successfullyPlaced = mutableListOf<String>()
        val maxAttempts = 30
        var attempt = 0

        // Clear grid cells and occupied positions before placing words
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                cellViews[r][c].text = ('A'..'Z').random().toString()
            }
        }
        occupiedPositions.clear()

        while (successfullyPlaced.size < 5 && attempt < maxAttempts) {
            successfullyPlaced.clear()
            occupiedPositions.clear()

            // Reset grid letters for fresh attempt
            for (r in 0 until gridSize) {
                for (c in 0 until gridSize) {
                    cellViews[r][c].text = ('A'..'Z').random().toString()
                }
            }

            for (word in words) {
                var placed = false

                val allPositions = (0 until gridSize).flatMap { row ->
                    (0 until gridSize).map { col -> Pair(row, col) }
                }.shuffled()

                val allDirections = Direction.values().filter { it != Direction.NONE }.shuffled()

                for ((row, col) in allPositions) {
                    for (direction in allDirections) {
                        if (canPlaceWord(row, col, word, direction)) {
                            placeWord(row, col, word, direction)
                            successfullyPlaced.add(word)
                            placed = true
                            break
                        }
                    }
                    if (placed) break
                }

                if (!placed) {
                    println("Could not place word: $word")
                }
            }

            attempt++
        }

        if (successfullyPlaced.size < 5) {
            println("Warning: Only placed ${successfullyPlaced.size} words after $maxAttempts attempts.")
        }

        wordListText.text = successfullyPlaced.joinToString("\n")
    }

    private fun canPlaceWord(row: Int, col: Int, word: String, direction: Direction): Boolean {
        val finalWord = if (Random.nextBoolean()) word else word.reversed()

        for (i in finalWord.indices) {
            val (r, c) = when (direction) {
                Direction.HORIZONTAL -> row to (col + i)
                Direction.VERTICAL -> (row + i) to col
                Direction.DIAGONAL -> (row + i) to (col + i)
                Direction.HORIZONTAL_BACKWARD -> row to (col - i)
                Direction.VERTICAL_BACKWARD -> (row - i) to col
                Direction.DIAGONAL_BACKWARD -> (row - i) to (col - i)
                Direction.DIAGONAL_UP_RIGHT -> (row - i) to (col + i)
                Direction.DIAGONAL_DOWN_LEFT -> (row + i) to (col - i)
                else -> return false
            }

            if (r !in 0 until gridSize || c !in 0 until gridSize) return false

            val currentChar = cellViews[r][c].text.toString()
            val newChar = finalWord[i].toString()
            if (Pair(r, c) in occupiedPositions && currentChar != newChar) return false
        }
        return true
    }

    private fun placeWord(row: Int, col: Int, word: String, direction: Direction) {
        val finalWord = if (Random.nextBoolean()) word else word.reversed()

        for (i in finalWord.indices) {
            val (r, c) = when (direction) {
                Direction.HORIZONTAL -> row to (col + i)
                Direction.VERTICAL -> (row + i) to col
                Direction.DIAGONAL -> (row + i) to (col + i)
                Direction.HORIZONTAL_BACKWARD -> row to (col - i)
                Direction.VERTICAL_BACKWARD -> (row - i) to col
                Direction.DIAGONAL_BACKWARD -> (row - i) to (col - i)
                Direction.DIAGONAL_UP_RIGHT -> (row - i) to (col + i)
                Direction.DIAGONAL_DOWN_LEFT -> (row + i) to (col - i)
                else -> row to col
            }

            if (r in 0 until gridSize && c in 0 until gridSize) {
                cellViews[r][c].text = finalWord[i].toString()
                occupiedPositions.add(Pair(r, c)) // Mark cell as used
            }
        }
    }
    private fun selectCell(row: Int, col: Int) {
        val cell = cellViews[row][col]
        val pos = Pair(row, col)

        // If already selected, skip
        if (selectedPath.contains(pos)) return

        // Temporarily turn green to yellow during selection
        if (foundCells.contains(pos)) {
            cell.setBackgroundColor(Color.parseColor("#FDD835")) // yellow
        } else {
            cell.setBackgroundColor(Color.parseColor("#FFEB3B")) // yellow
        }

        selectedPath.add(pos)
    }

    private fun resetSelection() {
        for ((r, c) in selectedPath) {
            val pos = Pair(r, c)
            if (foundCells.contains(pos)) {
                cellViews[r][c].setBackgroundColor(Color.parseColor("#A5D6A7")) // revert to green
            } else {
                cellViews[r][c].setBackgroundColor(Color.parseColor("#D7CCC8")) // default color
            }
        }
        selectedPath.clear()
    }

    private fun buildWordFromPath(): String {
        val word = StringBuilder()
        for ((r, c) in selectedPath) {
            word.append(cellViews[r][c].text)
        }
        return word.toString()
    }

    private fun highlightWordAsFound(word: String) {
        for ((r, c) in selectedPath) {
            cellViews[r][c].setBackgroundColor(Color.parseColor("#A5D6A7")) // green
            foundCells.add(Pair(r, c)) // mark as found
        }

        // Mark the word as found in the word list display
        val highlightedWords = wordListText.text.split("\n").map {
            if (it == word || it == "✔ $word") "✔ $word" else it
        }.joinToString("\n")

        wordListText.text = highlightedWords

        selectedPath.clear()
    }

    private fun nextPosition(pos: Pair<Int, Int>, dir: Direction): Pair<Int, Int>? {
        val (r, c) = pos
        return when (dir) {
            Direction.HORIZONTAL -> Pair(r, c + 1) // Move right
            Direction.VERTICAL -> Pair(r + 1, c) // Move down
            Direction.DIAGONAL -> Pair(r + 1, c + 1) // Move down-right diagonally
            Direction.HORIZONTAL_BACKWARD -> Pair(r, c - 1) // Move left
            Direction.VERTICAL_BACKWARD -> Pair(r - 1, c) // Move up
            Direction.DIAGONAL_BACKWARD -> Pair(r - 1, c - 1) // Move up-left diagonally
            Direction.DIAGONAL_UP_RIGHT -> Pair(r - 1, c + 1)
            Direction.DIAGONAL_DOWN_LEFT -> Pair(r + 1, c - 1)
            else -> null
        }
    }
    private fun showEndGameDialog() {
        runOnUiThread {
            AlertDialog.Builder(this)
                    .setTitle("Congratulations!")
                    .setMessage("You found all the words. Play again or go back to menu?")
                    .setPositiveButton("Play Again") { _, _ ->
                        gridLayout.removeAllViews()
                        foundWords.clear()
                        foundCells.clear()
                        occupiedPositions.clear()
                        word()
                    }
                    .setNegativeButton("Back to Menu") { _, _ ->
                        setContentView(R.layout.wordsearch)
                    }
                    .setCancelable(false)
                    .show()
        }
    }

}