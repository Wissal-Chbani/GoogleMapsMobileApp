package com.example.googlemaps;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class MarkerDetailActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String title = getIntent().getStringExtra("title");

        TextView textView = new TextView(this);
        textView.setText(title);

        setContentView(textView);
    }
}