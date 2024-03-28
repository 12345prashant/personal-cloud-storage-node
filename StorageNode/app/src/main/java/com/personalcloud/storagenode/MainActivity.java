package com.personalcloud.storagenode;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.personalcloud.storagenode.service.NodeRegistrationService;
import com.personalcloud.storagenode.service.StorageNodeForegroundService;
import com.personalcloud.storagenode.storage.LocalStorageManager;
import com.personalcloud.storagenode.storage.NodePreferenceManager;
import com.personalcloud.storagenode.utils.NetworkUtils;

public class MainActivity extends AppCompatActivity {

    private TextView txtStatus;
    private TextView txtIP;

    private EditText edtPairingCode;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        txtStatus = findViewById(R.id.txtStatus);
        txtIP = findViewById(R.id.txtIP);

        edtPairingCode = findViewById(R.id.edtPairingCode);
        btnRegister = findViewById(R.id.btnRegister);

        startStorageService();

        txtStatus.setText("Server Running");

        LocalStorageManager storageManager =
                new LocalStorageManager(this);

        txtStatus.append(
                "\nStorage Path:\n"
                        + storageManager.getStorageDirectory().getAbsolutePath()
        );

        txtIP.setText(
                "http://"
                        + NetworkUtils.getIPAddress()
                        + ":8080"
        );

        NodePreferenceManager preferenceManager =
                new NodePreferenceManager(this);

        if (preferenceManager.getSharedSecret() != null) {

            txtStatus.append("\nAlready Registered");

            btnRegister.setEnabled(false);
            edtPairingCode.setEnabled(false);

            return;
        }

        btnRegister.setOnClickListener(v -> {

            String pairingCode =
                    edtPairingCode.getText().toString().trim();

            if (pairingCode.isEmpty()) {

                edtPairingCode.setError("Enter Pairing Code");

                return;
            }

            btnRegister.setEnabled(false);

            new Thread(() -> {

                NodeRegistrationService service =
                        new NodeRegistrationService(MainActivity.this);

                boolean registered =
                        service.register(pairingCode);

                runOnUiThread(() -> {

                    if (registered) {

                        txtStatus.append("\nNode Registered");

                        edtPairingCode.setEnabled(false);

                        restartStorageService();

                    } else {

                        txtStatus.append("\nRegistration Failed");

                        btnRegister.setEnabled(true);

                    }

                });

            }).start();

        });

    }

    private void startStorageService() {

        Intent intent =
                new Intent(
                        this,
                        StorageNodeForegroundService.class
                );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            startForegroundService(intent);

        } else {

            startService(intent);

        }

    }

    private void restartStorageService() {

        stopService(
                new Intent(
                        this,
                        StorageNodeForegroundService.class
                )
        );

        startStorageService();

    }

}