package com.example.projet_mobile

import android.content.Intent
import android.graphics.Path
import android.media.MediaPlayer
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.roundToInt

class DessinPrecisionActivity : AppCompatActivity() {

    private lateinit var dessinView: DessinView
    private lateinit var tvScore: TextView
    private lateinit var tvTemps: TextView
    private lateinit var tvInstruction: TextView
    private lateinit var tvDefi: TextView
    private lateinit var btnDemarrer: Button
    private lateinit var btnEffacer: Button
    private lateinit var btnValider: Button
    private var modeEntrainement=false
    private var score = 0
    private var defisJoues = 0
    private var jeuEnCours = false

    private var timerMemo: CountDownTimer? = null
    private var timerDessin: CountDownTimer? = null
    private var mediaPlayer: MediaPlayer? = null

    private val NOMBRE_DEFIS = 5
    private val SCORE_MAX_PAR_DEFI = 100
    private val TEMPS_MEMORISATION = 3000L
    private val TEMPS_DESSIN = 10000L

    private var indexFormeActuelle = 0

    private val nomsFormes = listOf("Maison", "Étoile", "Flèche", "Escalier", "Zigzag")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dessin)
        modeEntrainement = intent.getBooleanExtra("modeEntrainement", false)

        dessinView = findViewById(R.id.dessinView)
        tvScore = findViewById(R.id.tvScore)
        tvTemps = findViewById(R.id.tvTemps)
        tvInstruction = findViewById(R.id.tvInstruction)
        tvDefi = findViewById(R.id.tvDefi)
        btnDemarrer = findViewById(R.id.btnDemarrer)
        btnEffacer = findViewById(R.id.btnEffacer)
        btnValider = findViewById(R.id.btnValider)

        btnDemarrer.setOnClickListener { demarrerJeu() }
        btnEffacer.setOnClickListener { dessinView.effacer() }
        btnValider.setOnClickListener { validerDessin() }
    }

    private fun demarrerJeu() {
        score = 0
        defisJoues = 0
        jeuEnCours = true

        tvScore.text = "Score : 0"
        tvInstruction.text = ""
        tvTemps.text = ""
        tvDefi.text = ""

        btnDemarrer.isEnabled = false
        btnDemarrer.text = "En cours..."
        btnEffacer.isEnabled = false
        btnValider.isEnabled = false

        nouveauDefi()
    }

    private fun nouveauDefi() {
        dessinView.effacer()
        dessinView.cacherCible()

        indexFormeActuelle = nomsFormes.indices.random()
        val nomForme = nomsFormes[indexFormeActuelle]

        tvDefi.text = "Défi ${defisJoues + 1}/$NOMBRE_DEFIS"
        tvInstruction.text = "Mémorise : $nomForme"
        btnEffacer.isEnabled = false
        btnValider.isEnabled = false

        dessinView.post {
            dessinView.cheminCible = genererForme(indexFormeActuelle)
            dessinView.montrerCible()
        }

        timerMemo?.cancel()
        timerMemo = object : CountDownTimer(TEMPS_MEMORISATION, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                tvTemps.text = "Mémo : ${millisUntilFinished / 1000 + 1}s"
            }

            override fun onFinish() {
                tvTemps.text = ""
                dessinView.cacherCible()
                tvInstruction.text = "Redessine la forme de mémoire"
                btnEffacer.isEnabled = true
                btnValider.isEnabled = true
                lancerTimerDessin()
            }
        }.start()
    }

    private fun lancerTimerDessin() {
        timerDessin?.cancel()

        timerDessin = object : CountDownTimer(TEMPS_DESSIN, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                tvTemps.text = "Temps : ${millisUntilFinished / 1000 + 1}s"
            }

            override fun onFinish() {
                tvTemps.text = "Temps : 0s"
                validerDessin()
            }
        }.start()
    }

    private fun validerDessin() {
        if (!jeuEnCours) return

        timerDessin?.cancel()
        btnEffacer.isEnabled = false
        btnValider.isEnabled = false

        val pourcentage = dessinView.calculerScore()
        val points = (pourcentage / 100.0 * SCORE_MAX_PAR_DEFI).roundToInt()

        score += points
        defisJoues++

        tvScore.text = "Score : $score"
        tvInstruction.text = "Correspondance : $pourcentage%  →  +$points pts"
        tvTemps.text = ""

        dessinView.montrerCible()

        val delai = 1500L

        if (defisJoues < NOMBRE_DEFIS) {
            Handler(Looper.getMainLooper()).postDelayed({
                nouveauDefi()
            }, delai)
        } else {
            Handler(Looper.getMainLooper()).postDelayed({
                finJeu()
            }, delai)
        }
    }

    private fun finJeu() {
        jeuEnCours = false
        timerMemo?.cancel()
        timerDessin?.cancel()

        val scoreMax = NOMBRE_DEFIS * SCORE_MAX_PAR_DEFI
        val pourcentageFinal = (score.toDouble() / scoreMax * 100).roundToInt()

        tvDefi.text = "Jeu terminé !"
        tvTemps.text = ""

        when {
            pourcentageFinal >= 80 -> {
                tvInstruction.text = "Excellent ! $score pts"
            }
            pourcentageFinal >= 50 -> {
                tvInstruction.text = "Bien joué ! $score pts"
            }
            else -> {
                tvInstruction.text = "Peut mieux faire... $score pts"
            }
        }

        tvScore.text = "Score final : $score / $scoreMax"
        btnDemarrer.isEnabled = true
        btnDemarrer.text = "Rejouer"
        btnEffacer.isEnabled = false
        btnValider.isEnabled = false


        if(!modeEntrainement){
            val resultIntent = Intent()
            resultIntent.putExtra("gameId", "DESSIN")
            resultIntent.putExtra("score", score)
            setResult(RESULT_OK, resultIntent)
        }

        Handler(Looper.getMainLooper()).postDelayed({
            finish()
        }, 1500L)
    }



    private fun genererForme(index: Int): Path {
        val w = dessinView.width.toFloat()
        val h = dessinView.height.toFloat()
        val cx = w / 2
        val cy = h / 2

        return when (index) {
            0 -> Path().apply { // Maison
                moveTo(cx - 100f, cy + 80f)
                lineTo(cx - 100f, cy - 20f)
                lineTo(cx, cy - 120f)
                lineTo(cx + 100f, cy - 20f)
                lineTo(cx + 100f, cy + 80f)
                close()
                moveTo(cx - 30f, cy + 80f)
                lineTo(cx - 30f, cy + 10f)
                lineTo(cx + 30f, cy + 10f)
                lineTo(cx + 30f, cy + 80f)
            }

            1 -> Path().apply { // Étoile
                moveTo(cx, cy - 120f)
                lineTo(cx + 35f, cy - 35f)
                lineTo(cx + 120f, cy - 35f)
                lineTo(cx + 50f, cy + 20f)
                lineTo(cx + 80f, cy + 110f)
                lineTo(cx, cy + 50f)
                lineTo(cx - 80f, cy + 110f)
                lineTo(cx - 50f, cy + 20f)
                lineTo(cx - 120f, cy - 35f)
                lineTo(cx - 35f, cy - 35f)
                close()
            }

            2 -> Path().apply { // Flèche
                moveTo(cx - 120f, cy - 30f)
                lineTo(cx + 20f, cy - 30f)
                lineTo(cx + 20f, cy - 80f)
                lineTo(cx + 120f, cy)
                lineTo(cx + 20f, cy + 80f)
                lineTo(cx + 20f, cy + 30f)
                lineTo(cx - 120f, cy + 30f)
                close()
            }

            3 -> Path().apply { // Escalier
                moveTo(cx - 120f, cy + 100f)
                lineTo(cx - 120f, cy + 40f)
                lineTo(cx - 60f, cy + 40f)
                lineTo(cx - 60f, cy - 20f)
                lineTo(cx, cy - 20f)
                lineTo(cx, cy - 80f)
                lineTo(cx + 60f, cy - 80f)
                lineTo(cx + 60f, cy - 140f)
                lineTo(cx + 120f, cy - 140f)
            }

            else -> Path().apply { // Zigzag
                moveTo(cx - 140f, cy)
                lineTo(cx - 70f, cy - 100f)
                lineTo(cx, cy + 100f)
                lineTo(cx + 70f, cy - 100f)
                lineTo(cx + 140f, cy)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        timerMemo?.cancel()
        timerDessin?.cancel()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}