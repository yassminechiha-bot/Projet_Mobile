package com.example.projet_mobile

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projet_mobile.Jeux.SequenceActivity
import com.example.projet_mobile.Jeux.activity_modeEntrainement
import com.example.projet_mobile.Jeux.microphoneActivity
import com.example.projet_mobile.bluetooth.BluetoothActivity
import com.example.projet_mobile.bluetooth.PermissionsHelper

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.layout)

        if (!PermissionsHelper.toutesAccordees(this)) {
            PermissionsHelper.demanderPermissions(this)
        }

        findViewById<Button>(R.id.btnSolo).setOnClickListener {
            val intent = Intent(this, GameFlowActivity::class.java)
            intent.putExtra("mode", "SOLO")
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnMulti).setOnClickListener {
            startActivity(Intent(this, BluetoothActivity::class.java))
        }
        findViewById<Button>(R.id.btnTest).setOnClickListener {
            startActivity(Intent(this, activity_modeEntrainement ::class.java))
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == PermissionsHelper.CODE_DEMANDE_PERMISSIONS) {
            if (PermissionsHelper.toutesAccordees(this)) {
                Toast.makeText(this, "Permissions accordées", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(
                    this,
                    "Permissions refusées → Bluetooth inutilisable",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}