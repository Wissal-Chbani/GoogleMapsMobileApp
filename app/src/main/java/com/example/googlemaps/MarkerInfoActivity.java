package com.example.googlemaps;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

public class MarkerInfoActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EditText editText = new EditText(this);
        Button button = new Button(this);
        button.setText("Valider");

        setContentView(editText);
        addContentView(button, new android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        button.setOnClickListener(v -> {
            String titreSaisi = editText.getText().toString();

            Intent resultIntent = new Intent();
            resultIntent.putExtra("title", titreSaisi);

            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }
}