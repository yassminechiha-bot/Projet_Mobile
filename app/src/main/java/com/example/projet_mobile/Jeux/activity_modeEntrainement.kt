package com.example.projet_mobile.Jeux

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

import androidx.appcompat.app.AppCompatActivity
import com.example.projet_mobile.DessinPrecisionActivity
import com.example.projet_mobile.R

class activity_modeEntrainement :AppCompatActivity() {

    private lateinit var btnAngle: Button
    private lateinit var btnMicro: Button
    private lateinit var btnDessine:Button
    private lateinit var btnDevineImage:Button
    private lateinit var btnAnnagrame:Button
    private lateinit var btnSequence:Button



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mode_entrainement)

        btnDessine=findViewById<Button>(R.id.btnDessine)
        btnAnnagrame=findViewById<Button>(R.id.btnAnnagrame)
        btnSequence=findViewById<Button>(R.id.btnSequence)
        btnAngle=findViewById<Button>(R.id.btnAngle)
        btnDevineImage=findViewById<Button>(R.id.btnDevineImage)
        btnMicro=findViewById<Button>(R.id.btnMicro)


        btnDessine.setOnClickListener {
            val intent=Intent(this, DessinPrecisionActivity::class.java)
            intent.putExtra("modeEntrainement",true)
            startActivity(intent)
        }
        btnAnnagrame.setOnClickListener {
            val intent=Intent(this, AnagramActivity::class.java)
            intent.putExtra("modeEntrainement",true)
            startActivity(intent)
        }
        btnSequence.setOnClickListener {
            val intent=Intent(this, SequenceActivity::class.java)
            intent.putExtra("modeEntrainement",true)
            startActivity(intent)
        }
        btnAngle.setOnClickListener {
            val intent=Intent(this, AngleMasterActivity::class.java)
            intent.putExtra("modeEntrainement",true)
            startActivity(intent)
        }
        btnDevineImage.setOnClickListener {
            val intent=Intent(this, DevineImageActivity::class.java)
            intent.putExtra("modeEntrainement",true)
            startActivity(intent)
        }

        btnMicro.setOnClickListener {
            val intent=Intent(this, microphoneActivity::class.java)
            intent.putExtra("modeEntrainement",true)
            startActivity(intent)
        }

    }
}
