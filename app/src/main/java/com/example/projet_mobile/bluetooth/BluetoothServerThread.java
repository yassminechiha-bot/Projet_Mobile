package com.example.projet_mobile.bluetooth;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.core.content.ContextCompat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.UUID;

public class BluetoothServerThread extends Thread {

    private static final UUID UUID_APP =
            UUID.fromString("83e2bb59-c086-4d86-a59d-a3cce53e64e2");

    private final Context context;
    private final BluetoothServerSocket serverSocket;

    @SuppressLint("MissingPermission")
    public BluetoothServerThread(BluetoothAdapter adapter, Context context) {
        this.context = context;

        BluetoothServerSocket tempServerSocket = null;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (aPermission(Manifest.permission.BLUETOOTH_CONNECT)) {
                    tempServerSocket = adapter.listenUsingRfcommWithServiceRecord("JeuESIR", UUID_APP);
                } else {
                    Log.e("BT_SERVER", "Permission BLUETOOTH_CONNECT refusée");
                }
            } else {
                tempServerSocket = adapter.listenUsingRfcommWithServiceRecord("JeuESIR", UUID_APP);
            }
        } catch (IOException e) {
            Log.e("BT_SERVER", "Erreur création socket serveur", e);
        }

        this.serverSocket = tempServerSocket;
    }

    @Override
    public void run() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!aPermission(Manifest.permission.BLUETOOTH_CONNECT)) {
                Log.e("BT_SERVER", "Permission BLUETOOTH_CONNECT refusée");
                return;
            }
        }

        if (serverSocket == null) {
            Log.e("BT_SERVER", "ServerSocket null");
            return;
        }

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Log.e("BT_SERVER", "Thread interrompu", e);
        }

        try {
            Log.d("BT_SERVER", "En attente d'une connexion...");

            BluetoothSocket socketClient = serverSocket.accept();

            if (socketClient != null) {
                Log.d("BT_SERVER", "Client connecté");

                BluetoothConnectionHolder.setSocket(socketClient);

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(socketClient.getInputStream())
                );

                String premierMessage = reader.readLine();
                Log.d("BT_SERVER", "Premier message reçu : " + premierMessage);

                if ("READY".equals(premierMessage) || "BONJOUR".equals(premierMessage)) {
                    Log.d("BT_SERVER", "Client prêt");

                    Intent intent = new Intent("BT_CONNECTED");
                    intent.setPackage(context.getPackageName());
                    context.sendBroadcast(intent);

                    Log.d("BT_SERVER", "Broadcast BT_CONNECTED envoyé");

                    ecouterMessages(reader);
                } else {
                    Log.e("BT_SERVER", "Message inattendu : " + premierMessage);
                }
            }

        } catch (IOException e) {
            Log.e("BT_SERVER", "Erreur accept()", e);
        }
    }

    private void ecouterMessages(BufferedReader reader) {
        new Thread(() -> {
            try {
                String ligne;

                while ((ligne = reader.readLine()) != null) {
                    Log.d("BT_SERVER_RECEIVE", "Message reçu : " + ligne);

                    Intent intent = new Intent("BLUETOOTH_MESSAGE");
                    intent.setPackage(context.getPackageName());
                    intent.putExtra("message", ligne);
                    context.sendBroadcast(intent);
                }

            } catch (IOException e) {
                Log.e("BT_SERVER", "Erreur réception message", e);
            }
        }).start();
    }

    private boolean aPermission(String permission) {
        return ContextCompat.checkSelfPermission(context, permission)
                == PackageManager.PERMISSION_GRANTED;
    }
}