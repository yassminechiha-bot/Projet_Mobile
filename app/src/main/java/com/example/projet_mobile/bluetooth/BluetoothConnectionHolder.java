package com.example.projet_mobile.bluetooth;


import android.bluetooth.BluetoothSocket;
import android.util.Log;

import java.io.IOException;
import java.io.OutputStream;


public class BluetoothConnectionHolder {

    private static BluetoothSocket activeSocket;

    public static void setSocket(BluetoothSocket socket) {
        activeSocket = socket;
    }

    public static void envoyerMessage(String message) {
        if (activeSocket == null) {
            Log.e("BT_SEND", "Socket null, impossible d'envoyer : " + message);
            return;
        }

        try {
            OutputStream outputStream = activeSocket.getOutputStream();
            outputStream.write((message + "\n").getBytes());
            outputStream.flush();
            Log.d("BT_SEND", "Message envoyé : " + message);
        } catch (IOException e) {
            Log.e("BT_SEND", "Erreur envoi message", e);
        }
    }
}