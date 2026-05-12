package com.example.projet_mobile.bluetooth;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.projet_mobile.GameFlowActivity;
import com.example.projet_mobile.R;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BluetoothActivity extends AppCompatActivity {

    private BluetoothAdapter bluetoothAdapter;
    private BluetoothServerThread serveurBluetooth;

    private boolean connexionEnCoursOuEtablie = false;
    private boolean gameFlowDejaLance = false;
    private boolean receiverScanEnregistre = false;
    private boolean receiverConnexionEnregistre = false;

    private ListView listeDevices;
    private ArrayAdapter<String> listeAdapter;

    private final List<String> appareilsDetectes = new ArrayList<>();
    private final Set<String> adressesAjoutees = new HashSet<>();

    private ActivityResultLauncher<Intent> activationBluetoothLauncher;

    private String mode = "";

    @SuppressLint("MissingPermission")
    private final BroadcastReceiver receiverBluetooth = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            String action = intent.getAction();

            if (BluetoothAdapter.ACTION_DISCOVERY_STARTED.equals(action)) {
                Log.d("BT_SCAN", "Scan démarré");
                return;
            }

            if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
                Log.d("BT_SCAN", "Scan terminé");
                return;
            }

            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                BluetoothDevice appareil = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (appareil == null) return;

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        !aPermission(Manifest.permission.BLUETOOTH_CONNECT)) {
                    Log.e("BT_SCAN", "Permission BLUETOOTH_CONNECT manquante");
                    return;
                }

                String nom = appareil.getName() != null ? appareil.getName() : "Inconnu";
                String adresse = appareil.getAddress();

                if (!adressesAjoutees.contains(adresse)) {
                    adressesAjoutees.add(adresse);

                    String affichage = nom + " - " + adresse;

                    runOnUiThread(() -> {
                        appareilsDetectes.add(affichage);
                        listeAdapter.notifyDataSetChanged();
                    });

                    Log.d("BT_SCAN", affichage);
                }
            }
        }
    };

    private final BroadcastReceiver connectionReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            Log.d("BT_FLOW", "Broadcast reçu : " + intent.getAction());

            if (!"BT_CONNECTED".equals(intent.getAction())) return;

            Log.d("BT_FLOW", "Connexion détectée");

            connexionEnCoursOuEtablie = true;

            if (listeDevices != null) {
                listeDevices.setEnabled(false);
            }

            arreterScanSilencieux();
            lancerGameFlowSiBesoin();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bluetooth);

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth non supporté", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initialiserVue();
        initialiserActivationBluetooth();
        enregistrerReceiverConnexion();

        if (!permissionsBluetoothAccordees()) {
            Toast.makeText(this, "Permissions Bluetooth refusées ou manquantes", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        if (!bluetoothAdapter.isEnabled()) {
            Intent enableIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            activationBluetoothLauncher.launch(enableIntent);
        }

        Toast.makeText(this, "Choisis serveur ou scanner", Toast.LENGTH_SHORT).show();
    }

    private void initialiserVue() {

        listeDevices = findViewById(R.id.deviceListView);

        listeAdapter = new ArrayAdapter<>(
                this,
                R.layout.list_item_device,
                R.id.deviceName,
                appareilsDetectes
        );

        listeDevices.setAdapter(listeAdapter);

        findViewById(R.id.btnServeur).setOnClickListener(v -> {
            if (!permissionsBluetoothAccordees()) {
                Toast.makeText(this, "Permissions manquantes", Toast.LENGTH_SHORT).show();
                return;
            }

            if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
                Toast.makeText(this, "Active le Bluetooth puis réessaie", Toast.LENGTH_SHORT).show();
                return;
            }

            mode = "serveur";

            rendreVisible();
            lancerServeur();

            Toast.makeText(this, "Serveur lancé", Toast.LENGTH_SHORT).show();
        });

        listeDevices.setOnItemClickListener((parent, view, position, id) -> {

            if (connexionEnCoursOuEtablie) {
                Toast.makeText(this, "Déjà connecté", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!permissionsBluetoothAccordees()) {
                Toast.makeText(this, "Permissions manquantes", Toast.LENGTH_SHORT).show();
                return;
            }

            if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
                Toast.makeText(this, "Active le Bluetooth puis réessaie", Toast.LENGTH_SHORT).show();
                return;
            }

            String valeur = appareilsDetectes.get(position);
            String[] morceaux = valeur.split(" - ");

            if (morceaux.length == 2) {

                mode = "client";

                String adresseMac = morceaux[1];

                BluetoothDevice appareil = bluetoothAdapter.getRemoteDevice(adresseMac);

                connexionEnCoursOuEtablie = true;
                listeDevices.setEnabled(false);

                BluetoothClientThread client =
                        new BluetoothClientThread(appareil, this, bluetoothAdapter);

                client.start();
            }
        });

        findViewById(R.id.startScanButton).setOnClickListener(v -> {
            mode = "client";
            verifierPermissionsEtScanner();
        });

        findViewById(R.id.stopScanButton).setOnClickListener(v -> arreterScan());
    }

    private void initialiserActivationBluetooth() {
        activationBluetoothLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (bluetoothAdapter != null && bluetoothAdapter.isEnabled()) {
                        Toast.makeText(this, "Bluetooth activé", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Bluetooth refusé", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private boolean permissionsBluetoothAccordees() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return aPermission(Manifest.permission.BLUETOOTH_SCAN)
                    && aPermission(Manifest.permission.BLUETOOTH_CONNECT)
                    && aPermission(Manifest.permission.BLUETOOTH_ADVERTISE);
        } else {
            return aPermission(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void verifierPermissionsEtScanner() {
        if (!permissionsBluetoothAccordees()) {
            Toast.makeText(this, "Permissions Bluetooth manquantes", Toast.LENGTH_SHORT).show();
            return;
        }

        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
            Toast.makeText(this, "Active le Bluetooth puis réessaie", Toast.LENGTH_SHORT).show();
            return;
        }

        demarrerScan();
    }

    @SuppressLint("MissingPermission")
    private void rendreVisible() {
        if (!permissionsBluetoothAccordees()) return;

        Intent intentVisible = new Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE);
        intentVisible.putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 300);
        startActivity(intentVisible);
    }

    private void lancerServeur() {
        if (!permissionsBluetoothAccordees()) return;

        Log.d("BT_SERVER", "Serveur lancé");

        serveurBluetooth = new BluetoothServerThread(bluetoothAdapter, this);
        serveurBluetooth.start();
    }

    @SuppressLint("MissingPermission")
    private void demarrerScan() {

        if (!permissionsBluetoothAccordees()) return;
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) return;

        if (bluetoothAdapter.isDiscovering()) {
            bluetoothAdapter.cancelDiscovery();
        }

        appareilsDetectes.clear();
        adressesAjoutees.clear();
        listeAdapter.notifyDataSetChanged();

        arreterScanSilencieux();

        IntentFilter filtre = new IntentFilter();
        filtre.addAction(BluetoothDevice.ACTION_FOUND);
        filtre.addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED);
        filtre.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiverBluetooth, filtre, Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(receiverBluetooth, filtre);
        }

        receiverScanEnregistre = true;

        bluetoothAdapter.startDiscovery();

        Toast.makeText(this, "Scan lancé", Toast.LENGTH_SHORT).show();
    }

    @SuppressLint("MissingPermission")
    private void arreterScan() {
        arreterScanSilencieux();
        Toast.makeText(this, "Scan arrêté", Toast.LENGTH_SHORT).show();
    }

    @SuppressLint("MissingPermission")
    private void arreterScanSilencieux() {
        if (receiverScanEnregistre) {
            try {
                unregisterReceiver(receiverBluetooth);
            } catch (Exception ignored) {
            }

            receiverScanEnregistre = false;
        }

        if (bluetoothAdapter != null && permissionsBluetoothAccordees()) {
            if (bluetoothAdapter.isDiscovering()) {
                bluetoothAdapter.cancelDiscovery();
            }
        }
    }

    private void enregistrerReceiverConnexion() {
        IntentFilter filtreConnexion = new IntentFilter("BT_CONNECTED");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(connectionReceiver, filtreConnexion, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(connectionReceiver, filtreConnexion);
        }

        receiverConnexionEnregistre = true;
    }

    private void lancerGameFlowSiBesoin() {
        if (gameFlowDejaLance) return;

        gameFlowDejaLance = true;

        Log.d("BT_FLOW", "Lancement GameFlowActivity, estServeur = " + "serveur".equals(mode));

        Intent intent = new Intent(this, GameFlowActivity.class);
        intent.putExtra("mode", "MULTI");
        intent.putExtra("estServeur", "serveur".equals(mode));
        startActivity(intent);
    }

    private boolean aPermission(String permission) {
        return ContextCompat.checkSelfPermission(this, permission)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (receiverConnexionEnregistre) {
            try {
                unregisterReceiver(connectionReceiver);
            } catch (Exception ignored) {
            }

            receiverConnexionEnregistre = false;
        }

        arreterScanSilencieux();
    }
}