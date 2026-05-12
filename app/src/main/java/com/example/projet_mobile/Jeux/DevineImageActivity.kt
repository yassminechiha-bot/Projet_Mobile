package com.example.projet_mobile.Jeux

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.projet_mobile.R
import kotlin.math.roundToInt

class DevineImageActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private lateinit var tvScore: TextView
    private lateinit var tvTemps: TextView
    private lateinit var tvInstruction: TextView
    private lateinit var tvDefi: TextView
    private lateinit var btnDemarrer: Button
    private lateinit var btnReponse1: Button
    private lateinit var btnReponse2: Button
    private lateinit var btnReponse3: Button
    private lateinit var btnReponse4: Button
    private var modeEntrainement=false

    private var score = 0
    private var numeroDefi = 0
    private var bonneReponse = ""
    private var dejaRepondu = false
    private var imageActuelle = 0
    private var tempsDepart = 0L
    private var timer: CountDownTimer? = null

    private val nombreDefis = 3
    private val tempsParDefi = 15000L

    data class Defi(
        val image: Int,
        val bonne: String,
        val fausses: List<String>
    )

    private val defis = listOf(
        Defi(R.drawable.img_chat, "Chat", listOf("Chien", "Lapin", "Renard")),
        Defi(R.drawable.img_chien, "Chien", listOf("Chat", "Loup", "Renard")),
        Defi(R.drawable.img_voiture, "Voiture", listOf("Camion", "Moto", "Bus")),
        Defi(R.drawable.img_avion, "Avion", listOf("Hélicoptère", "Fusée", "Drone")),
        Defi(R.drawable.img_maison, "Maison", listOf("Château", "Appartement", "Cabane"))
    )

    private fun boutons(): List<Button> {
        return listOf(btnReponse1, btnReponse2, btnReponse3, btnReponse4)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_devine)
        modeEntrainement = intent.getBooleanExtra("modeEntrainement", false)


        imageView = findViewById(R.id.imageView)
        tvScore = findViewById(R.id.tvScore)
        tvTemps = findViewById(R.id.tvTemps)
        tvInstruction = findViewById(R.id.tvInstruction)
        tvDefi = findViewById(R.id.tvDefi)
        btnDemarrer = findViewById(R.id.btnDemarrer)
        btnReponse1 = findViewById(R.id.btnReponse1)
        btnReponse2 = findViewById(R.id.btnReponse2)
        btnReponse3 = findViewById(R.id.btnReponse3)
        btnReponse4 = findViewById(R.id.btnReponse4)

        btnDemarrer.setOnClickListener {
            demarrerJeu()
        }

        for (bouton in boutons()) {
            bouton.setOnClickListener {
                verifierReponse(bouton)
            }
        }

        activerBoutons(false)
    }

    private fun demarrerJeu() {
        score = 0
        numeroDefi = 0

        tvScore.text = "Score : 0"
        tvTemps.text = ""
        tvInstruction.text = "Le jeu commence"
        btnDemarrer.isEnabled = false
        btnDemarrer.text = "En cours..."

        nouveauDefi()
    }

    private fun nouveauDefi() {
        dejaRepondu = false

        val defi = defis.random()
        imageActuelle = defi.image
        bonneReponse = defi.bonne

        tvDefi.text = "Défi ${numeroDefi + 1}/$nombreDefis"
        tvInstruction.text = "Qu'est-ce que c'est ?"

        val reponses = (defi.fausses + defi.bonne).shuffled()

        for (i in boutons().indices) {
            boutons()[i].text = reponses[i]
            boutons()[i].setBackgroundColor(Color.parseColor("#3d3d5c"))
        }

        val bitmap = BitmapFactory.decodeResource(resources, defi.image)
        val imagePetite = redimensionner(bitmap)
        imageView.setImageBitmap(flouter(imagePetite, 20f))

        activerBoutons(true)
        tempsDepart = System.currentTimeMillis()

        lancerTimer(imagePetite)
    }

    private fun lancerTimer(imageClaire: Bitmap) {
        timer?.cancel()

        timer = object : CountDownTimer(tempsParDefi, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondes = millisUntilFinished / 1000
                tvTemps.text = "Temps : ${secondes}s"

                val progression = 1f - millisUntilFinished.toFloat() / tempsParDefi
                val flou = 20f - 20f * progression

                if (flou > 1f) {
                    imageView.setImageBitmap(flouter(imageClaire, flou))
                } else {
                    imageView.setImageBitmap(imageClaire)
                }
            }

            override fun onFinish() {
                if (!dejaRepondu) {
                    imageView.setImageBitmap(imageClaire)
                    tvInstruction.text = "Temps écoulé ! C'était : $bonneReponse"
                    activerBoutons(false)

                    numeroDefi++
                    attendrePuisContinuer()
                }
            }
        }.start()
    }

    private fun verifierReponse(bouton: Button) {
        if (dejaRepondu) return

        dejaRepondu = true
        timer?.cancel()
        activerBoutons(false)

        val reponse = bouton.text.toString()
        val tempsEcoule = System.currentTimeMillis() - tempsDepart
        val ratio = 1.0 - tempsEcoule.toDouble() / tempsParDefi

        if (reponse == bonneReponse) {
            val points = (100 * ratio).roundToInt().coerceAtLeast(10)
            score += points
            tvScore.text = "Score : $score"
            tvInstruction.text = "Bravo ! +$points pts"
            bouton.setBackgroundColor(Color.parseColor("#2ecc71"))
        } else {
            tvInstruction.text = "Raté ! C'était : $bonneReponse"
            bouton.setBackgroundColor(Color.parseColor("#e74c3c"))

            for (b in boutons()) {
                if (b.text.toString() == bonneReponse) {
                    b.setBackgroundColor(Color.parseColor("#2ecc71"))
                }
            }
        }

        val bitmap = BitmapFactory.decodeResource(resources, imageActuelle)
        imageView.setImageBitmap(redimensionner(bitmap))

        numeroDefi++
        attendrePuisContinuer()
    }

    private fun attendrePuisContinuer() {
        Handler(Looper.getMainLooper()).postDelayed({
            if (numeroDefi < nombreDefis) {
                nouveauDefi()
            } else {
                finJeu()
            }
        }, 1500)
    }

    private fun finJeu() {
        val scoreMax = nombreDefis * 100
        val pourcentage = (score.toDouble() / scoreMax * 100).roundToInt()

        tvTemps.text = ""
        tvDefi.text = ""
        imageView.setImageDrawable(null)

        tvInstruction.text = when {
            pourcentage >= 80 -> "Excellent ! $score/$scoreMax pts"
            pourcentage >= 50 -> "Bien joué ! $score/$scoreMax pts"
            else -> "Peut mieux faire ! $score/$scoreMax pts"
        }

        btnDemarrer.isEnabled = true
        btnDemarrer.text = "Rejouer"

        if(!modeEntrainement){
            val resultIntent = Intent()
            resultIntent.putExtra("gameId", "DEVINE_IMAGE")
            resultIntent.putExtra("score", score)
            setResult(RESULT_OK, resultIntent)
        }

        Handler(Looper.getMainLooper()).postDelayed({
            finish()
        }, 1500)
    }

    private fun activerBoutons(actif: Boolean) {
        for (bouton in boutons()) {
            bouton.isEnabled = actif
        }
    }

    private fun redimensionner(bitmap: Bitmap): Bitmap {
        val tailleMax = 700
        val ratio = bitmap.width.toFloat() / bitmap.height.toFloat()

        return if (bitmap.width > bitmap.height) {
            Bitmap.createScaledBitmap(bitmap, tailleMax, (tailleMax / ratio).toInt(), true)
        } else {
            Bitmap.createScaledBitmap(bitmap, (tailleMax * ratio).toInt(), tailleMax, true)
        }
    }

    private fun flouter(bitmap: Bitmap, rayon: Float): Bitmap {
        val facteur = (rayon / 25f * 12 + 1).toInt().coerceAtLeast(2)

        val petiteImage = Bitmap.createScaledBitmap(
            bitmap,
            bitmap.width / facteur,
            bitmap.height / facteur,
            true
        )

        return Bitmap.createScaledBitmap(
            petiteImage,
            bitmap.width,
            bitmap.height,
            true
        )
    }

    override fun onPause() {
        super.onPause()
        timer?.cancel()
    }
}