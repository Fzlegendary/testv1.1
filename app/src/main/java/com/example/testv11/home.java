package com.example.testv11;

import android.content.Intent;
import android.os.Bundle;
import android.service.autofill.OnClickAction;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

public class home extends AppCompatActivity implements View.OnClickListener {
    TextView tv;
    Button btnAddWord, btnDeleteWord, btnStart, btnViewWords;
    String username;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent i = getIntent();
        username = i.getExtras().getString("username");
        tv = findViewById(R.id.tv);
        tv.setText(tv.getText().toString() + " " + username + '!');

        btnViewWords = findViewById(R.id.btn_view_words);
        btnAddWord = findViewById(R.id.btn_add_word);
        btnStart = findViewById(R.id.btn_start_game);
        btnAddWord.setOnClickListener(this);
        btnStart.setOnClickListener(this);
        btnViewWords.setOnClickListener(this);
    }
    @Override
    public void onClick(View v) {
        if (v.equals(btnStart)) {
            Intent i = new Intent(this, Game.class);
            Toast.makeText(this, "start", Toast.LENGTH_SHORT).show();
            startActivity(i);
        }
        else if (v == btnAddWord) {
            Intent i = new Intent(this, AddWord.class);
            Toast.makeText(this, "add", Toast.LENGTH_SHORT).show();
            startActivity(i);
        }
        else if (v.equals(btnViewWords)) {
            Intent i = new Intent(this, view_words.class);
            Toast.makeText(this, "view", Toast.LENGTH_SHORT).show();
            startActivity(i);
        }
    }
}