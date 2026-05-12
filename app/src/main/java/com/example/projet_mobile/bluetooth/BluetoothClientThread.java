package com.example.projet_mobile.bluetooth;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.UUID;

public class BluetoothClientThread extends Thread {

    private static final UUID UUID_APP =
            UUID.fromString("83e2bb59-c086-4d86-a59d-a3cce53e64e2");

    private final Context context;
    private final BluetoothAdapter bluetoothAdapter;
    private final BluetoothSocket socket;

    @SuppressLint("MissingPermission")
    public BluetoothClientThread(BluetoothDevice device, Context context, BluetoothAdapter bluetoothAdapter) {
        this.context = context;
        this.bluetoothAdapter = bluetoothAdapter;

        BluetoothSocket tempSocket = null;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (aPermission(Manifest.permission.BLUETOOTH_CONNECT)) {
                    tempSocket = device.createRfcommSocketToServiceRecord(UUID_APP);
                } else {
                    Log.e("BT_CLIENT", "Permission BLUETOOTH_CONNECT refusée");
                }
            } else {
                tempSocket = device.createRfcommSocketToServiceRecord(UUID_APP);
            }
        } catch (IOException e) {
            Log.e("BT_CLIENT", "Erreur création socket client", e);
        }

        this.socket = tempSocket;
    }

    @Override
    public void run() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!aPermission(Manifest.permission.BLUETOOTH_CONNECT)) {
                Log.e("BT_CLIENT", "Permission BLUETOOTH_CONNECT refusée");
                return;
            }
        }

        if (socket == null) {
            Log.e("BT_CLIENT", "Socket client null");
            return;
        }

        try {
            if (bluetoothAdapter != null && bluetoothAdapter.isDiscovering()) {
                bluetoothAdapter.cancelDiscovery();
            }

            socket.connect();
            Log.d("BT_CLIENT", "Connexion réussie");

            BluetoothConnectionHolder.setSocket(socket);

            envoyerPremierMessage("READY");
            Log.d("BT_CLIENT", "READY envoyé");

            Intent intent = new Intent("BT_CONNECTED");
            intent.setPackage(context.getPackageName());
            context.sendBroadcast(intent);

            Log.d("BT_CLIENT", "Broadcast BT_CONNECTED envoyé");

            new Handler(Looper.getMainLooper()).post(() ->
                    Toast.makeText(context, "Connecté au serveur", Toast.LENGTH_SHORT).show()
            );

            ecouterMessages();

        } catch (IOException e) {
            Log.e("BT_CLIENT", "Connexion échouée", e);

            try {
                socket.close();
            } catch (IOException closeError) {
                Log.e("BT_CLIENT", "Erreur fermeture socket", closeError);
            }
        }
    }

    private void envoyerPremierMessage(String texte) throws IOException {
        OutputStream outputStream = socket.getOutputStream();
        outputStream.write((texte + "\n").getBytes());
        outputStream.flush();
    }

    private void ecouterMessages() {
        new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()))) {

                String ligne;

                while ((ligne = reader.readLine()) != null) {
                    Log.d("BT_CLIENT_RECEIVE", "Message reçu : " + ligne);

                    Intent intent = new Intent("BLUETOOTH_MESSAGE");
                    intent.setPackage(context.getPackageName());
                    intent.putExtra("message", ligne);
                    context.sendBroadcast(intent);
                }

            } catch (IOException e) {
                Log.e("BT_CLIENT", "Erreur réception", e);
            }
        }).start();
    }

    private boolean aPermission(String permission) {
        return ContextCompat.checkSelfPermission(context, permission)
                == PackageManager.PERMISSION_GRANTED;
    }
}