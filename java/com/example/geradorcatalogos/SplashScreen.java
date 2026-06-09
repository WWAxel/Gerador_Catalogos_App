package com.example.geradorcatalogos;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SplashScreen extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        // Esconde a barra superior do aplicativo para a tela ficar mais limpa
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Aguarda 3000 milissegundos (3 segundos)
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                // Navega para a MainActivity
                Intent intent = new Intent(SplashScreen.this, MainActivity.class);
                startActivity(intent);

                // Finaliza a tela atual para o usuário não voltar pra Splash ao apertar "Voltar"
                finish();
            }
        }, 3000);
    }
}