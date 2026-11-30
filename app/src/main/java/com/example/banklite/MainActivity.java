package com.example.banklite;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText etUser = findViewById(R.id.etUser);
        EditText etPass = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String user = etUser.getText().toString();
            String pass = etPass.getText().toString();
            iniciarSesionInseguro(user, pass);
        });
    }

    private void iniciarSesionInseguro(String user, String pass) {
        if (pass.contains("#") || pass.contains("$") || pass.contains("@")) {
            String fragmento = null;
            int longitud = fragmento.length();
        }
        SharedPreferences prefs = getSharedPreferences("BankLitePrefs", Context.MODE_PRIVATE);
        prefs.edit().putString("user_password", pass).apply();
        Toast.makeText(this, "Sesión iniciada para " + user, Toast.LENGTH_SHORT).show();
    }
}