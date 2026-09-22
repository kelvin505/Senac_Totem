package com.example.petshop.utils;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

public class PhoneMaskWatcher implements TextWatcher {

    private final EditText editText;
    private boolean isUpdating = false;
    private String oldString = "";

    public PhoneMaskWatcher(EditText editText) {
        this.editText = editText;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        oldString = s.toString();
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        // Nada a fazer aqui
    }

    @Override
    public void afterTextChanged(Editable s) {
        if (isUpdating) {
            isUpdating = false;
            return;
        }

        String str = s.toString().replaceAll("[^\\d]", "");
        
        // Limita a 11 dígitos numéricos
        if (str.length() > 11) {
            str = str.substring(0, 11);
        }

        String mask = "";
        if (str.length() == 0) {
            mask = "";
        } else if (str.length() <= 2) {
            mask = "(" + str;
        } else if (str.length() <= 6) {
            mask = "(" + str.substring(0, 2) + ") " + str.substring(2);
        } else if (str.length() <= 10) {
            // Formato Fixo: (XX) XXXX-XXXX
            mask = "(" + str.substring(0, 2) + ") " + str.substring(2, 6) + "-" + str.substring(6);
        } else {
            // Formato Celular: (XX) XXXXX-XXXX
            mask = "(" + str.substring(0, 2) + ") " + str.substring(2, 7) + "-" + str.substring(7);
        }

        isUpdating = true;
        editText.setText(mask);
        editText.setSelection(mask.length());
    }
}