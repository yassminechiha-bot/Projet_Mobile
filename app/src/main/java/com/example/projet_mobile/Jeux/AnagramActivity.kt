package com.example.projet_mobile.Jeux

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.text.toLowerCase
import androidx.compose.ui.text.toUpperCase
import androidx.lifecycle.lifecycleScope
import com.example.projet_mobile.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class AnagramActivity : AppCompatActivity() {

    private lateinit var anagramProgress: TextView
    private lateinit var anagramScore: TextView
    private lateinit var wordAnagram: TextView
    private lateinit var answerAnagram: EditText
    private lateinit var btnValiderAnagram: Button
    private lateinit var anagramTimer: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var feedbackAnagram: TextView

    private var modeEntrainement=false

    //countdown
    private var timer: CountDownTimer?=null
    // 3O s/mot
    private val tempsParMot=30000L


    private val words= listOf("TABLE","CHIEN","SOLEIL","POIRE","MAISON",
        "JARDIN","FENETRE","VOITURE","CUISINE",
        "ORDINATEUR","ELEPHANT","CHOCOLAT","PORTABLE").shuffled()
    private var currentIndex=0
    private var currentScore=0
    private var currentWord=""
    private  var tempsDepart=0L



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_anagram)
        modeEntrainement = intent.getBooleanExtra("modeEntrainement", false)


        anagramScore=findViewById<TextView>(R.id.ScoreAnagram)
        wordAnagram=findViewById<TextView>(R.id.WordAnagram)
        answerAnagram=findViewById<EditText>(R.id.AnswerAnagram)
        btnValiderAnagram=findViewById<Button>(R.id.btnValiderAnagram)
        anagramProgress=findViewById<TextView>(R.id.AnagramProgress)
        anagramTimer=findViewById<TextView>(R.id.AnagramTimer)
        progressBar=findViewById<ProgressBar>(R.id.AnagramProgressBar)
        feedbackAnagram=findViewById<TextView>(R.id.AnagramFeedback)

        showNextWord()
        btnValiderAnagram.setOnClickListener {
            checkAnswer()
        }

    }

    private fun shuffleWord(word: String): String{
        var shuffledWord: String
        do{
            shuffledWord=word.toList().shuffled().joinToString("")
        }while (shuffledWord==word)
        return shuffledWord
    }

    private fun showNextWord(){

        feedbackAnagram.text=""
        if(currentIndex<5){
            currentWord=words[currentIndex]
            wordAnagram.text=shuffleWord(currentWord)
            anagramProgress.text="Mot ${currentIndex+1}/5"
            tempsDepart = System.currentTimeMillis()
            answerAnagram.text.clear()
            lancerTimer()
        }else{
            endGame()
        }
    }


    private fun normalizeAnswer(txt:String):String{
        return txt
            .replace("é","e")
            .replace("è","e")
            .replace("ê","e")
            .replace("à","a")
            .replace("â","a")
            .replace("î","i")
            .replace("ï","i")
            .replace("ô","o")
            .replace("ù","u")
            .replace("û","u")
            .replace("ç","c")
            .uppercase()
    }

    private fun checkAnswer(){
        timer?.cancel()
        val userAnswer=normalizeAnswer(answerAnagram.text.toString().trim())
        if(userAnswer==currentWord){
            val tempsEcoule= System.currentTimeMillis() - tempsDepart
            val scoreMax=currentWord.length*10
            val ratio =1.0- (tempsEcoule.toDouble()/tempsParMot)
            val pts=(scoreMax * ratio ).roundToInt().coerceAtLeast(5)
            currentScore+=pts
            feedbackAnagram.text="Bravo ! +${pts}"
            feedbackAnagram.setTextColor(getColor(android.R.color.holo_green_dark))
        }else{
            feedbackAnagram.text=" Raté! C'était ${currentWord}"
            feedbackAnagram.setTextColor(getColor(android.R.color.holo_red_dark))
        }
        anagramScore.text="score = ${currentScore}"
        currentIndex++
        lifecycleScope.launch {
            delay(1500)
            showNextWord()
        }

    }

    private fun endGame(){
        timer?.cancel()
        wordAnagram.text="Jeu terminé"
        anagramProgress.text=""

        answerAnagram.isEnabled=false
        btnValiderAnagram.isEnabled=false
        anagramScore.text="score final = ${currentScore}"

       if(!modeEntrainement){
           val resultIntent= Intent()
           resultIntent.putExtra("gameId","ANAGRAMME")
           resultIntent.putExtra("score",currentScore)
           setResult(RESULT_OK,resultIntent)
       }
        lifecycleScope.launch {
            delay(1500)
            finish()
        }
    }

    override fun onPause() {
        super.onPause()
        timer?.cancel()
    }


    private fun lancerTimer(){
        timer?.cancel()
        progressBar.progress=100
        timer= object : CountDownTimer(tempsParMot,100){
            override fun onFinish() {
                anagramTimer.text="Temps écoulé !"
                anagramTimer.setTextColor(getColor(android.R.color.holo_red_dark))
                progressBar.progress=0
                currentIndex++
                showNextWord()
            }

            override fun onTick(millisUntilFinished: Long) {
                val sec=millisUntilFinished/1000
                anagramTimer.text="temps : ${sec}s"
                progressBar.progress=(millisUntilFinished*100/tempsParMot).toInt()

                val couleur=when{
                    sec <= 5 -> getColor(android.R.color.holo_red_dark)
                    sec <= 10 -> getColor(android.R.color.holo_orange_dark)
                    else -> getColor(android.R.color.holo_green_dark)
                }
                anagramTimer.setTextColor(couleur)
                progressBar.progressTintList= ColorStateList.valueOf(couleur)

            }

        }.start()



    }


}


