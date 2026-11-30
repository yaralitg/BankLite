package com.example.banklite;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText etUser = findViewById(R.id.etUser);
        EditText etPass = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String user = etUser.getText().toString().trim();
            String pass = etPass.getText().toString();
            if (validarEntradas(user, pass)) {
                procesarInicioSesionSeguro(user, pass);
            }
        });
    }

    private boolean validarEntradas(String user, String pass) {
        if (user.isEmpty() || pass.length() < 8) {
            Toast.makeText(this, "Usuario vacío o contraseña menor a 8 caracteres", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (!pass.matches("^[a-zA-Z0-9@#$%^&+=!._-]+$")) {
            Toast.makeText(this, "Caracteres no permitidos", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void procesarInicioSesionSeguro(String user, String pass) {
        try {
            String passwordHasheada = aplicarSha256(pass);
            guardarSesionEncriptada(user, passwordHasheada);
            Toast.makeText(this, "Inicio de sesión seguro exitoso", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error controlado: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private String aplicarSha256(String input) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    private void guardarSesionEncriptada(String user, String hashPass) throws Exception {
        MasterKey masterKey = new MasterKey.Builder(this)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();

        SharedPreferences sharedPreferences = EncryptedSharedPreferences.create(
                this,
                "BankLite_Secure_Prefs",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );

        sharedPreferences.edit()
                .putString("session_user", user)
                .putString("session_token", hashPass)
                .apply();
    }
}