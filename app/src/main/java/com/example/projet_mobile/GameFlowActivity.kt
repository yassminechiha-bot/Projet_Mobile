package com.example.projet_mobile

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.projet_mobile.Jeux.AnagramActivity
import com.example.projet_mobile.Jeux.AngleMasterActivity
import com.example.projet_mobile.Jeux.DevineImageActivity
import com.example.projet_mobile.Jeux.SequenceActivity
import com.example.projet_mobile.Jeux.microphoneActivity
import com.example.projet_mobile.bluetooth.BluetoothConnectionHolder

class GameFlowActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private var mediaPlayer: MediaPlayer? = null

    private var mode: String = "SOLO"
    private var estServeur: Boolean = false

    private var scoreAngleMoi = 0
    private var scoreDessinMoi = 0
    private var scoreAnagrammeMoi = 0
    private var scoreDevineMoi = 0
    private var scoreAnnagrammeMoi=0
    private var scoreMicrophoneMoi=0
    private var scoreSequenceMoi = 0
    private var scoreTotalMoi = 0

    private var scoreTotalAdverse = -1

    private var moiTermine = false
    private var autreTermine = false
    private var jeuLance = false

    private val tousLesJeux = listOf(
        "ANGLE",
        "ANAGRAMME",
        "MICROPHONE",
        "SEQUENCE",
        "DESSIN",
        "DEVINE_IMAGE"
    )

    private var jeuxChoisis = listOf<String>()
    private var indexJeu = 0

    private val gameLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {

                val gameId = result.data?.getStringExtra("gameId") ?: ""
                val score = result.data?.getIntExtra("score", 0) ?: 0

                scoreTotalMoi += score
                tvStatus.text = "$gameId terminé : $score pts\nTotal : $scoreTotalMoi"

                indexJeu++

                Handler(Looper.getMainLooper()).postDelayed({
                    lancerJeuActuel()
                }, 1000)

            } else {
                tvStatus.text = "Jeu annulé"
            }
        }

    private val bluetoothReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != "BLUETOOTH_MESSAGE") return

            val message = intent.getStringExtra("message") ?: return

            when {
                message.startsWith("START_MATCH:") -> {
                    if (!jeuLance) {
                        val liste = message.substringAfter(":")
                        jeuxChoisis = liste.split(",")
                        indexJeu = 0
                        jeuLance = true
                        tvStatus.text = "Match lancé !"
                        lancerJeuActuel()
                    }
                }

                message.startsWith("SCORE_TOTAL:") -> {
                    scoreTotalAdverse = message.substringAfter(":").toIntOrNull() ?: -1
                    verifierFinMatch()
                }

                message == "FIN_MATCH" -> {
                    autreTermine = true
                    verifierFinMatch()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_flow)

        tvStatus = findViewById(R.id.tvStatus)

        mode = intent.getStringExtra("mode") ?: "SOLO"
        estServeur = intent.getBooleanExtra("estServeur", false)

        registerReceiver(
            bluetoothReceiver,
            IntentFilter("BLUETOOTH_MESSAGE"),
            Context.RECEIVER_NOT_EXPORTED
        )

        if (mode == "SOLO") {
            tvStatus.text = "Mode solo"
            preparerJeuxAleatoires()
            jeuLance = true
            lancerJeuActuel()
        } else {
            tvStatus.text = "Mode multijoueur"

            if (estServeur) {
                tvStatus.text = "Préparation du match..."

                preparerJeuxAleatoires()

                Handler(Looper.getMainLooper()).postDelayed({
                    val message = "START_MATCH:${jeuxChoisis.joinToString(",")}"
                    BluetoothConnectionHolder.envoyerMessage(message)

                    jeuLance = true
                    lancerJeuActuel()
                }, 1500)

            } else {
                tvStatus.text = "En attente du serveur..."
            }
        }
    }

    private fun preparerJeuxAleatoires() {
        jeuxChoisis = tousLesJeux.shuffled().take(3)
        indexJeu = 0
        scoreTotalMoi = 0
    }

    private fun lancerJeuActuel() {
        if (indexJeu >= jeuxChoisis.size) {
            finDeMesJeux()
            return
        }

        val jeu = jeuxChoisis[indexJeu]
        tvStatus.text = "Défi ${indexJeu + 1}/3 : $jeu"

        val intent = when (jeu) {
            "ANGLE" -> Intent(this, AngleMasterActivity::class.java)
            "ANAGRAMME" -> Intent(this, AnagramActivity::class.java)
            "MICROPHONE" -> Intent(this, microphoneActivity::class.java)
            "SEQUENCE" -> Intent(this, SequenceActivity::class.java)
            "DESSIN" -> Intent(this, DessinPrecisionActivity::class.java)
            "DEVINE_IMAGE" -> Intent(this, DevineImageActivity::class.java)
            else -> null
        }

        if (intent != null) {
            gameLauncher.launch(intent)
        }
    }

    private fun finDeMesJeux() {
        moiTermine = true

        if (mode == "SOLO") {
            tvStatus.text =
                "Partie terminée\n" +
                        "Défis joués : ${jeuxChoisis.joinToString(", ")}\n" +
                        "Score total : $scoreTotalMoi"

            Toast.makeText(this, "Score total : $scoreTotalMoi", Toast.LENGTH_LONG).show()
            playMusique(true)
            return
        }

        tvStatus.text =
            "Tes 3 défis sont terminés\n" +
                    "Score total : $scoreTotalMoi\n" +
                    "En attente de l'autre joueur..."

        BluetoothConnectionHolder.envoyerMessage("SCORE_TOTAL:$scoreTotalMoi")
        BluetoothConnectionHolder.envoyerMessage("FIN_MATCH")

        verifierFinMatch()
    }

    private fun verifierFinMatch() {
        if (mode != "MULTI") return

        if (moiTermine && autreTermine && scoreTotalAdverse >= 0) {

            val victoire = scoreTotalMoi > scoreTotalAdverse
            val defaite = scoreTotalMoi < scoreTotalAdverse

            val resultat = when {
                victoire -> "Winner ! $scoreTotalMoi vs $scoreTotalAdverse"
                defaite -> "Loser ! $scoreTotalMoi vs $scoreTotalAdverse"
                else -> "Égalité ! $scoreTotalMoi vs $scoreTotalAdverse"
            }

            tvStatus.text = resultat
            Toast.makeText(this, resultat, Toast.LENGTH_LONG).show()

            if (victoire) {
                playMusique(true)
            } else if (defaite) {
                playMusique(false)
            }
        }
    }

    private fun playMusique(victoire: Boolean) {
        mediaPlayer?.release()

        mediaPlayer = if (victoire) {
            MediaPlayer.create(this, R.raw.win)
        } else {
            MediaPlayer.create(this, R.raw.loss)
        }

        mediaPlayer?.start()

        mediaPlayer?.setOnCompletionListener {
            it.release()
            mediaPlayer = null
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
        unregisterReceiver(bluetoothReceiver)
    }
}