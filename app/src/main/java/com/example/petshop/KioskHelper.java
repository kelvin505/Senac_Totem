package com.example.petshop;

import android.view.View;
import android.view.Window;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class KioskHelper {

    /**
     * Ativa o modo imersivo "Sticky", escondendo as barras de navegação e status.
     * Ideal para totens de autoatendimento.
     */
    public static void enableKioskMode(Window window) {
        View decorView = window.getDecorView();
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, decorView);
        
        if (controller != null) {
            // Esconde as barras de sistema
            controller.hide(WindowInsetsCompat.Type.systemBars());
            // Garante que elas voltem apenas temporariamente se o usuário deslizar a tela
            controller.setSystemBarsBehavior(
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            );
        }
    }
}