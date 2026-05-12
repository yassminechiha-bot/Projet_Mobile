package com.example.projet_mobile.Jeux

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.projet_mobile.R
import kotlin.math.roundToInt
import kotlin.random.Random


class SequenceActivity : AppCompatActivity(){
    private lateinit var niveauSequence: TextView
    private lateinit var scoreSequence: TextView
    private lateinit var timerSequence: TextView
    private lateinit var progressTimer: ProgressBar
    private lateinit var instructionSequence: TextView
    private lateinit var btnRougeSequence: Button
    private lateinit var btnBleuSequence: Button
    private lateinit var btnVertSequence: Button
    private lateinit var btnJauneSequence: Button
    private lateinit var btnValider:Button
    private val handler = Handler(Looper.getMainLooper())
    private var timer: CountDownTimer? = null
    private var modeEntrainement=false



    private val sequence=mutableListOf<Int>()
    private val reponseSequence=mutableListOf<Int>()
    private var currentIndex=0
    private var currentScore=0
    private var currentLongSequence=0
    private val nbr_Niveaux=5
    private var tempsDepart=0L
    private val TEMPS_PAR_NIVEAU = 10000L


    companion object{
        const val ROUGE=1
        const val BLUE=2
        const val VERT=3
        const val JAUNE=4
    }

    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sequence)
        modeEntrainement = intent.getBooleanExtra("modeEntrainement", false)


        niveauSequence=findViewById<TextView>(R.id.niveauSequence)
        scoreSequence=findViewById<TextView>(R.id.scoreSequence)
        timerSequence=findViewById<TextView>(R.id.timerSequence)
        progressTimer=findViewById<ProgressBar>(R.id.progressTimerSequence)
        instructionSequence=findViewById<TextView>(R.id.instructionSequence)
        btnRougeSequence=findViewById<Button>(R.id.btnRougeSequence)
        btnBleuSequence=findViewById<Button>(R.id.btnBleuSequence)
        btnVertSequence=findViewById<Button>(R.id.btnVertSequence)
        btnJauneSequence=findViewById<Button>(R.id.btnJauneSequence)
        btnValider=findViewById<Button>(R.id.btnValiderSequence)


        afficherNiveau()
        btnJauneSequence.setOnClickListener { ajouterReponse(JAUNE) }
        btnRougeSequence.setOnClickListener { ajouterReponse(ROUGE) }
        btnBleuSequence.setOnClickListener { ajouterReponse(BLUE) }
        btnVertSequence.setOnClickListener { ajouterReponse(VERT) }
        btnValider.setOnClickListener { verifierReponse()}

    }



    private fun generateSequence(){
        sequence.clear()
        val longeur= currentLongSequence + 2
        var index=0
        do {
            val couleur= Random.nextInt(1,5)
            sequence.add(couleur)
            index++
        }while(index<longeur)

    }

    private fun getBouton(couleur:Int): Button{
        return when(couleur){
            ROUGE -> btnRougeSequence
            BLUE -> btnBleuSequence
            JAUNE-> btnJauneSequence
            VERT -> btnVertSequence
            else -> btnJauneSequence
        }
    }
    private fun flashButton(couleur: Int){
        resetButtons()
        val  btn=getBouton(couleur)
        btn.alpha=1.0f
    }
    private fun resetButtons(){
        btnJauneSequence.alpha=0.3f
        btnBleuSequence.alpha=0.3f
        btnVertSequence.alpha=0.3f
        btnRougeSequence.alpha=0.3f
    }
    private fun changeButtonState(test:Boolean){
        if(test){
            btnVertSequence.isEnabled=true
            btnBleuSequence.isEnabled=true
            btnRougeSequence.isEnabled=true
            btnJauneSequence.isEnabled=true
        }else{

            btnVertSequence.isEnabled=false
            btnBleuSequence.isEnabled=false
            btnRougeSequence.isEnabled=false
            btnJauneSequence.isEnabled=false
        }
    }
    private fun afficherSequence(){
        changeButtonState(false)
        instructionSequence.text="Regarde la séquence ! "
        var tmps=500L
        for (c in sequence){
            handler.postDelayed({flashButton(c)},tmps)
            tmps+=600L
            handler.postDelayed({resetButtons()},tmps)
            tmps+=400L
        }
        handler.postDelayed({
            reponseSequence.clear()
            changeButtonState(true)
            instructionSequence.text="A ton tour!"
            tempsDepart= System.currentTimeMillis()
            lancerTimer()
         },tmps)
        currentLongSequence++
    }
    private fun afficherNiveau(){
        reponseSequence.clear()
        if(currentIndex<nbr_Niveaux){
            niveauSequence.text="niveau : ${currentIndex+1}/$nbr_Niveaux"
            currentLongSequence=currentIndex
            generateSequence()
            afficherSequence()
            currentIndex++
        }else{
            endGame()
        }

    }
    private fun ajouterReponse(couleur:Int ){
        reponseSequence.add(couleur)

    }
    private fun verifierReponse(){
        timer?.cancel()
        tempsDepart=0L
        changeButtonState(false)
        if(reponseSequence==sequence){
            val tempsEcoule= System.currentTimeMillis()-tempsDepart
            val ScoreMax=sequence.size*10
            val ratio=1.0-(tempsEcoule.toDouble()/TEMPS_PAR_NIVEAU)
            val points=(ScoreMax*ratio).roundToInt().coerceAtLeast(5)
            currentScore+=points
            scoreSequence.text="Score : ${currentScore}"
            instructionSequence.text="Correct"
            instructionSequence.setTextColor(getColor(android.R.color.holo_green_dark))
        }else{
            scoreSequence.text="Score : ${currentScore}"
            instructionSequence.text="faux"
            instructionSequence.setTextColor(getColor(android.R.color.holo_red_dark))
        }
        handler.postDelayed({afficherNiveau()},1000)
    }

    private fun lancerTimer(){
        timer?.cancel()
        progressTimer.progress=100
        timer=object: CountDownTimer(TEMPS_PAR_NIVEAU,100){
            override fun onFinish() {
                verifierReponse()
            }

            override fun onTick(p0: Long) {
                val sec=p0/1000
                timerSequence.text="Temps: ${sec}"
                progressTimer.progress=(p0*100/TEMPS_PAR_NIVEAU).toInt()
                val couleur= when{
                    sec <=3 -> getColor(android.R.color.holo_red_dark)
                    sec <=6 -> getColor(android.R.color.holo_orange_dark)
                    else -> getColor(android.R.color.holo_green_dark)
                }
                timerSequence.setTextColor(couleur)
                progressTimer.progressTintList=ColorStateList.valueOf(couleur)
            }

        }.start()
    }

    private fun endGame(){
        timer?.cancel()
        scoreSequence.text=""
        instructionSequence.text="Jeu Terminé!"
        timerSequence.text="Score : $currentScore"
        progressTimer.progress=0
        btnValider.isEnabled=false

        if(!modeEntrainement){
            val resultIntent = Intent()
            resultIntent.putExtra("gameId","SEQUENCE")
            resultIntent.putExtra("score",currentScore)
            setResult(RESULT_OK,resultIntent)
        }
        handler.postDelayed({ finish() }, 2000)


    }
    override fun onPause() {
        super.onPause()
        timer?.cancel()
        handler.removeCallbacksAndMessages(null)
        changeButtonState(false)
    }
}
