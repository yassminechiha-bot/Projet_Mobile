package com.example.projet_mobile.Jeux

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.media.MediaRecorder
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.Guideline
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.projet_mobile.R
import android.view.View
import kotlin.math.roundToInt
import androidx.constraintlayout.widget.ConstraintLayout


class microphoneActivity : AppCompatActivity() {
    private lateinit var niveauMicrophone: TextView
    private lateinit var scoreMicrophone: TextView
    private lateinit var timerMicrophone: TextView
    private lateinit var progressTimerBar: ProgressBar
    private lateinit var instructionMicrophone: TextView
    private lateinit var volumeBarMicrophone: ProgressBar
    private lateinit var volumeFeedback: TextView
    private lateinit var btnDemarerMicro: Button
    private lateinit var guidelineDebut: Guideline
    private lateinit var zoneCibleView: View
    private val CODE_PERMISSION_MICRO = 100
    private var mediaRecorder: MediaRecorder? = null
    private var lectureEnCours = false
    private val AMPLITUDE_MAX = 32767.0
    private val handler = Handler(Looper.getMainLooper())
    private var tempsEnZone = 0L
    private val DUREE_MAINTIEN = 1000L
    private var timer: CountDownTimer? = null
    private var niveauEnCours=false

    private var modeEntrainement=false

    private val niveaux = listOf(
        Pair(10, 70),
        Pair(20, 65),
        Pair(30, 60),
        Pair(35, 55),
        Pair(40, 50)
    )
    private var currenIndex = 0
    private var currentScore = 0
    private var tempsDepart = 0L
    private val TEMPS_PAR_NIVEAU = 10000L


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_microphone)
        modeEntrainement = intent.getBooleanExtra("modeEntrainement", false)


        niveauMicrophone = findViewById<TextView>(R.id.NiveauMicrophone)
        scoreMicrophone = findViewById<TextView>(R.id.ScoreMicrophone)
        timerMicrophone = findViewById<TextView>(R.id.microphoneTimer)
        progressTimerBar = findViewById<ProgressBar>(R.id.progressTimer)
        instructionMicrophone = findViewById<TextView>(R.id.InstructionMicrophone)
        volumeBarMicrophone = findViewById<ProgressBar>(R.id.MicrophoneVolumeBar)
        volumeFeedback = findViewById<TextView>(R.id.FeedbackVolume)
        btnDemarerMicro = findViewById<Button>(R.id.btnDemarerMicro)
        guidelineDebut=findViewById<Guideline>(R.id.guidelineDebut)
        zoneCibleView=findViewById<View>(R.id.zoneCibleView)


        btnDemarerMicro.isEnabled = false
        verifierPermisionsMicro()
        btnDemarerMicro.setOnClickListener {
            afficherNiveau()
            btnDemarerMicro.isEnabled=false
            btnDemarerMicro.visibility = View.INVISIBLE
        }


    }


    private fun verifierPermisionsMicro() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            btnDemarerMicro.isEnabled = true
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                CODE_PERMISSION_MICRO
            )
        }

    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CODE_PERMISSION_MICRO) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                //permission granted
                btnDemarerMicro.isEnabled = true
                volumeFeedback.text = ""
            } else {
                btnDemarerMicro.isEnabled = false
                volumeFeedback.text = "Acces au micro refusé"
                volumeFeedback.setTextColor(getColor(android.R.color.holo_red_dark))
            }
        }
    }

    private val lireMicroRunnable = object : Runnable {
        override fun run() {
            if (!lectureEnCours) return
            val amplitude = mediaRecorder?.maxAmplitude ?: 0
            val pourcentage = ((amplitude / AMPLITUDE_MAX) * 100).toInt().coerceIn(0, 100)
            volumeBarMicrophone.progress = pourcentage
            verifierZone(pourcentage)
            handler.postDelayed(this, 40)
        }

    }

    private fun demarrerMicro() {
        try {
            mediaRecorder = if(android.os.Build.VERSION.SDK_INT>=android.os.Build.VERSION_CODES.S){
                MediaRecorder(this)
            }else{
                MediaRecorder()
            }
                .apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                setOutputFile("${cacheDir.absolutePath}/tmp_audio.3gp")
                prepare()
                start()
            }
            lectureEnCours = true
            handler.post(lireMicroRunnable)
        }catch (e: Exception){
            volumeFeedback.text="ERREUR MICRO"
            volumeFeedback.setTextColor(getColor(android.R.color.holo_red_dark))
        }

    }

    private fun arreterMicro() {
        lectureEnCours = false
        handler.removeCallbacks(lireMicroRunnable)
        try {
            mediaRecorder?.stop()
            mediaRecorder?.release()
        }catch(e: Exception){ }
        mediaRecorder = null
    }

    private fun verifierZone(pourcentage: Int) {
        val (zoneMin, zoneMax) = niveaux[currenIndex]
        when {
            pourcentage < zoneMin -> {
                tempsEnZone = 0L
                volumeFeedback.text = "Trop faible ! Plus fort "
                volumeFeedback.setTextColor(getColor(android.R.color.holo_orange_dark))
            }

            pourcentage > zoneMax -> {
                tempsEnZone = 0L
                volumeFeedback.text = "Trop fort! Baisse la voix"
                volumeFeedback.setTextColor(getColor(android.R.color.holo_red_dark))
            }

            else -> {
                volumeFeedback.text = "Parfait! Maintiens"
                volumeFeedback.setTextColor(getColor(android.R.color.holo_green_dark))
                if (tempsEnZone == 0L) {
                    tempsEnZone = System.currentTimeMillis()
                }
                val maintenu = System.currentTimeMillis() - tempsEnZone
                if (maintenu >= DUREE_MAINTIEN && niveauEnCours) {
                    niveauEnCours=false
                    niveauReussi()

                }
            }
        }
    }
        private fun afficherNiveau() {
            val (zoneMin, zoneMax) = niveaux[currenIndex]
            niveauEnCours=true

            val paramsGuide=guidelineDebut.layoutParams as ConstraintLayout.LayoutParams
            paramsGuide.guidePercent=zoneMin/100f
            guidelineDebut.layoutParams=paramsGuide

            val paramsZone=zoneCibleView.layoutParams as ConstraintLayout.LayoutParams
            paramsZone.matchConstraintPercentWidth=(zoneMax-zoneMin)/100f
            zoneCibleView.layoutParams=paramsZone



            niveauMicrophone.text = "Niveau ${currenIndex+1}/${niveaux.size}"
            instructionMicrophone.text = "Zone cible: ${zoneMin}% -> ${zoneMax}%"
            volumeFeedback.text = ""
            volumeBarMicrophone.progress = 0
            tempsDepart = System.currentTimeMillis()
            demarrerMicro()
            lancerTimer()
        }

        private fun niveauReussi() {
            arreterMicro()
            timer?.cancel()
            tempsEnZone=0L

            val tempsEcoule=System.currentTimeMillis()-tempsDepart
            val ratio=1.0 -(tempsEcoule.toDouble()/TEMPS_PAR_NIVEAU).coerceIn(0.0, 1.0)
            val points=(100*ratio).roundToInt().coerceAtLeast(10)
            currentScore+=points

            scoreMicrophone.text="Score: ${currentScore}"
            volumeFeedback.text="Bravo ! + ${points} pts"
            currenIndex++
            Handler(Looper.getMainLooper()).postDelayed({
                if(currenIndex<niveaux.size){
                    afficherNiveau()
                }else {
                    endGame()
                }
            },1500L)
        }
    private fun niveauRate(){
        arreterMicro()
        niveauEnCours=false
        tempsEnZone=0L
        volumeFeedback.text="Temps écoulé !"
        volumeFeedback.setTextColor(getColor(android.R.color.holo_red_dark))
        currenIndex++
        Handler(Looper.getMainLooper()).postDelayed({
            if(currenIndex<niveaux.size){
                afficherNiveau()
            }else{
                endGame()
            }
        },1500L)
    }
    private fun lancerTimer(){
        timer?.cancel()
        progressTimerBar.progress=100
        timer=object : CountDownTimer(TEMPS_PAR_NIVEAU,100){
            override fun onFinish() {
                niveauRate()
            }

            override fun onTick(timeuntillFinished: Long) {
                val sec=timeuntillFinished/1000
                timerMicrophone.text="Temps: ${sec}s"
                progressTimerBar.progress=(timeuntillFinished*100/TEMPS_PAR_NIVEAU).toInt()
                val couleur= when{
                    sec <=3 -> getColor(android.R.color.holo_red_dark)
                    sec <=6 -> getColor(android.R.color.holo_orange_dark)
                    else -> getColor(android.R.color.holo_green_dark)
                }
                timerMicrophone.setTextColor(couleur)
                progressTimerBar.progressTintList= ColorStateList.valueOf(couleur)
               
            }

        }.start()

    }
    private fun endGame(){
        timer?.cancel()
        arreterMicro()
        instructionMicrophone.text="Jeu terminé !"
        timerMicrophone.text=""
        progressTimerBar.progress=0
        btnDemarerMicro.isEnabled=false
        volumeFeedback.text="Score final: $currentScore"
        volumeFeedback.setTextColor(getColor(android.R.color.holo_green_dark))

        if(!modeEntrainement){
            val resultIntent= Intent()
            resultIntent.putExtra("gameId","MICROPHONE")
            resultIntent.putExtra("score",currentScore)
            setResult(RESULT_OK,resultIntent)
        }

        Handler(Looper.getMainLooper()).postDelayed({
            finish()
        },2000L)

    }



        override fun onPause() {
            super.onPause()
            timer?.cancel()
            arreterMicro()
        }

        override fun onDestroy() {
            super.onDestroy()
            arreterMicro()
        }


    }


