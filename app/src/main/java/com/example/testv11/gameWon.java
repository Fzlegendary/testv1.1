package com.example.testv11;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class gameWon extends AppCompatActivity {
String word;
Button playAgain;
int wrongLetters;
TextView w;
String t;
    TextView wrongL, time;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game_won);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Intent i = getIntent();
        playAgain = findViewById(R.id.btn_play_again);
        playAgain.setOnClickListener(v -> {
            Intent a = new Intent(this, Game.class);
            startActivity(a);
            finish();
        });
    try {
        t = i.getExtras().getString("time");
        time = findViewById(R.id.time);
        time.setText(t);
    }
    catch (Exception e){
        Toast.makeText(this, "timer failed", Toast.LENGTH_SHORT).show();
    }
    try {
        word = i.getExtras().getString("word");
        wrongL = findViewById(R.id.wordRev);
        wrongL.setText(word);
    }
    catch (Exception e){
        Toast.makeText(this, "word reveal failed", Toast.LENGTH_SHORT).show();
    }
    try {
        wrongLetters = i.getExtras().getInt("wrongLetters");
        w = findViewById(R.id.WL);
        w.setText(String.valueOf(wrongLetters));
    }
    catch (Exception e){
        Toast.makeText(this, "wrong letters counter failed", Toast.LENGTH_SHORT).show();
    }
    }
}