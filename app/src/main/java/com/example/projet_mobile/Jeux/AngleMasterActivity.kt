package com.example.projet_mobile.Jeux

import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaPlayer
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.projet_mobile.R
import kotlin.math.abs
import kotlin.math.roundToInt

class AngleMasterActivity : AppCompatActivity(), SensorEventListener {

    private val TAG = "ANGLE_MASTER"

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var magnetometer: Sensor? = null

    private lateinit var tvScore: TextView
    private lateinit var tvCible: TextView
    private lateinit var tvAngleActuel: TextView
    private lateinit var tvFeedback: TextView
    private lateinit var tvTemps: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnDemarrer: Button

    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)

    private var angleActuel = 0
    private var angleCible = 0
    private var score = 0
    private var jeuEnCours = false
    private var timer: CountDownTimer? = null
    private var tempsDepart = 0L
    private var mediaPlayer: MediaPlayer? = null
    private var defisJoues = 0

    private val TEMPS_PAR_DEFI = 10000L
    private val SCORE_MAX_PAR_DEFI = 100
    private val NOMBRE_DEFIS = 5
    private val TOLERANCE = 5
    private var modeEntrainement=false

    private val defis = listOf(
        Pair(45, "Penche à droite 45°"),
        Pair(-45, "Penche à gauche 45°"),
        Pair(30, "Penche à droite 30°"),
        Pair(-30, "Penche à gauche 30°"),
        Pair(60, "Penche à droite 60°"),
        Pair(-60, "Penche à gauche 60°"),
        Pair(15, "Légèrement à droite 15°"),
        Pair(-15, "Légèrement à gauche 15°")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_angle)
        modeEntrainement = intent.getBooleanExtra("modeEntrainement", false)

        tvScore = findViewById(R.id.tvScore)
        tvCible = findViewById(R.id.tvCible)
        tvAngleActuel = findViewById(R.id.tvAngleActuel)
        tvFeedback = findViewById(R.id.tvFeedback)
        tvTemps = findViewById(R.id.tvTemps)
        progressBar = findViewById(R.id.progressBar)
        btnDemarrer = findViewById(R.id.btnDemarrer)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (accelerometer == null || magnetometer == null) {
            tvCible.text = "Capteurs non disponibles sur cet appareil"
            btnDemarrer.isEnabled = false
        }

        btnDemarrer.setOnClickListener {
            demarrerJeu()
        }
    }

    private fun demarrerJeu() {
        score = 0
        defisJoues = 0
        tvScore.text = "Score : 0"
        tvFeedback.text = ""
        jeuEnCours = true
        btnDemarrer.isEnabled = false
        btnDemarrer.text = "En cours..."
        nouveauDefi()
    }

    private fun nouveauDefi() {
        val defi = defis.random()
        angleCible = defi.first
        tvCible.text = "Objectif : ${defi.second}"
        tvFeedback.text = "Prêt ?"
        tvFeedback.setTextColor(getColor(android.R.color.white))
        tempsDepart = System.currentTimeMillis()

        timer?.cancel()
        timer = object : CountDownTimer(TEMPS_PAR_DEFI, 100) {

            override fun onTick(millisUntilFinished: Long) {
                val secondes = (millisUntilFinished / 1000) + 1
                tvTemps.text = "Temps : ${secondes}s"
                progressBar.progress = (millisUntilFinished / (TEMPS_PAR_DEFI / 100)).toInt()

                val difference = abs(angleActuel - angleCible)

                when {
                    difference <= TOLERANCE -> {
                        tvFeedback.text = "Parfait ! Ne bouge plus !"
                        tvFeedback.setTextColor(getColor(android.R.color.holo_green_dark))
                    }
                    difference <= 15 -> {
                        val indication = if (angleActuel < angleCible) {
                            "→ Un peu plus à droite ($difference°)"
                        } else {
                            "← Un peu plus à gauche ($difference°)"
                        }
                        tvFeedback.text = indication
                        tvFeedback.setTextColor(getColor(android.R.color.holo_orange_dark))
                    }
                    else -> {
                        val indication = if (angleActuel < angleCible) {
                            "→ Penche à droite ($difference°)"
                        } else {
                            "← Penche à gauche ($difference°)"
                        }
                        tvFeedback.text = indication
                        tvFeedback.setTextColor(getColor(android.R.color.holo_red_dark))
                    }
                }
            }

            override fun onFinish() {
                progressBar.progress = 0
                tvTemps.text = "Temps : 0s"

                val difference = abs(angleActuel - angleCible)

                if (difference <= TOLERANCE) {
                    val tempsEcoule = System.currentTimeMillis() - tempsDepart
                    val tempsRatio = 1.0 - (tempsEcoule.toDouble() / TEMPS_PAR_DEFI)
                    val pointsGagnes = (SCORE_MAX_PAR_DEFI * tempsRatio)
                        .roundToInt()
                        .coerceAtLeast(10)

                    score += pointsGagnes
                    tvScore.text = "Score : $score"
                    tvFeedback.text = "Bravo ! +$pointsGagnes pts"
                    tvFeedback.setTextColor(getColor(android.R.color.holo_green_dark))
                    Log.d(TAG, "+$pointsGagnes pts → Score total : $score")
                } else {
                    tvFeedback.text = "Raté ! Écart : ${difference}°"
                    tvFeedback.setTextColor(getColor(android.R.color.holo_red_dark))
                    Log.d(TAG, "Raté. Actuel=$angleActuel°, Cible=$angleCible°, Écart=$difference°")
                }

                defisJoues++
                val delai = 1500L

                if (defisJoues < NOMBRE_DEFIS) {
                    Handler(Looper.getMainLooper()).postDelayed({ nouveauDefi() }, delai)
                } else {
                    Handler(Looper.getMainLooper()).postDelayed({ finJeu() }, delai)
                }
            }
        }.start()
    }

    private fun finJeu() {
        jeuEnCours = false
        timer?.cancel()

        val scoreMax = NOMBRE_DEFIS * SCORE_MAX_PAR_DEFI
        val pourcentage = (score.toDouble() / scoreMax * 100).roundToInt()

        tvCible.text = "Jeu terminé !"
        tvTemps.text = ""
        tvAngleActuel.text = ""

        when {
            pourcentage >= 80 -> {
                tvFeedback.text = "Excellent ! $score pts"
                tvFeedback.setTextColor(getColor(android.R.color.holo_green_dark))
            }
            pourcentage >= 50 -> {
                tvFeedback.text = "Bien joué ! $score pts"
                tvFeedback.setTextColor(getColor(android.R.color.holo_orange_dark))
            }
            else -> {
                tvFeedback.text = "Peut mieux faire... $score pts"
                tvFeedback.setTextColor(getColor(android.R.color.holo_red_dark))
            }
        }

        tvScore.text = "Score final : $score / $scoreMax"
        btnDemarrer.isEnabled = true
        btnDemarrer.text = "Rejouer"

        if(!modeEntrainement){
            val resultIntent = Intent()
            resultIntent.putExtra("gameId", "ANGLE")
            resultIntent.putExtra("score", score)
            setResult(RESULT_OK, resultIntent)
        }

        Handler(Looper.getMainLooper()).postDelayed({
            finish()
        }, 1500L)
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        magnetometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        Log.d(TAG, "Capteurs démarrés")
    }

    override fun onPause() {
        super.onPause()
        timer?.cancel()
        mediaPlayer?.release()
        mediaPlayer = null
        sensorManager.unregisterListener(this)
        Log.d(TAG, "Capteurs arrêtés")
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                gravity[0] = event.values[0]
                gravity[1] = event.values[1]
                gravity[2] = event.values[2]
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                geomagnetic[0] = event.values[0]
                geomagnetic[1] = event.values[1]
                geomagnetic[2] = event.values[2]
            }
        }

        val rotationMatrix = FloatArray(9)
        val inclinationMatrix = FloatArray(9)
        val success = SensorManager.getRotationMatrix(
            rotationMatrix, inclinationMatrix, gravity, geomagnetic
        )

        if (success) {
            val orientation = FloatArray(3)
            SensorManager.getOrientation(rotationMatrix, orientation)

            val roll = Math.toDegrees(orientation[2].toDouble()).roundToInt()
            angleActuel = roll

            if (jeuEnCours) {
                tvAngleActuel.text = "Ton angle : $roll°  |  Cible : $angleCible°"
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}