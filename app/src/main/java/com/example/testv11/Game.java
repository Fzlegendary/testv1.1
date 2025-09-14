package com.example.testv11;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;

public class Game extends AppCompatActivity {

    ImageButton backButton;
    int wrongLetters;
    String word;
    Queue<String> q;
    List<String> l;
    List<TextView> letterCells = new ArrayList<>();
    private long startTime; // Track when the game starts
    private Handler timerHandler = new Handler();
    private TextView timerText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);

        startTime = System.currentTimeMillis(); // initialize start time

        // Handle edge-to-edge padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Load queue of words
        q = loadQueueFromCache(this);
        l = new ArrayList<>(q);
        Collections.shuffle(l);
        q = new LinkedList<>(l);
        String[] st = new String[q.size()];
        int index = 0;
        for (String s : q) {
            st[index++] = s;
        }
        Random r = new Random();
        int a = r.nextInt(q.size());
        word = st[a];
        if (word == null) {
            Toast.makeText(this, "Add a word before starting", Toast.LENGTH_SHORT).show();
            getOnBackPressedDispatcher().onBackPressed();
            finish();
        }

        // Back button
        backButton = findViewById(R.id.btnBack);
        backButton.setOnClickListener(v -> {
            getOnBackPressedDispatcher().onBackPressed();
            finish();
        });

        // Timer text
        timerText = findViewById(R.id.timer_text);
        startTimer();

        // Word container
        LinearLayout gameGridContainer = findViewById(R.id.word_container);

        wrongLetters = 0;
        // Create letter cells
        for (int i = 0; i < word.length(); i++) {
            TextView cell = new TextView(this);
            cell.setText("_");
            cell.setTextSize(28);
            cell.setTextColor(Color.WHITE);
            cell.setGravity(Gravity.CENTER);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    100, 100
            );
            params.setMargins(8, 8, 8, 8);
            cell.setLayoutParams(params);

            letterCells.add(cell);
            gameGridContainer.addView(cell);
        }

        // List of all key IDs
        int[] keyIds = {
                R.id.key_q, R.id.key_w, R.id.key_e, R.id.key_r, R.id.key_t,
                R.id.key_u, R.id.key_i, R.id.key_o, R.id.key_p, R.id.key_a,
                R.id.key_s, R.id.key_d, R.id.key_f, R.id.key_g, R.id.key_h,
                R.id.key_j, R.id.key_k, R.id.key_l,
                R.id.key_z, R.id.key_x, R.id.key_c, R.id.key_v, R.id.key_b,
                R.id.key_n, R.id.key_m, R.id.key_y
        };

        // Set OnClickListener for each key
        for (int id : keyIds) {
            Button key = findViewById(id);
            key.setOnClickListener(v -> handleKeyPress((Button) v));
        }
    }

    private void handleKeyPress(Button keyButton) {
        String key = keyButton.getText().toString().toUpperCase();
        boolean found = false;

        for (int i = 0; i < word.length(); i++) {
            String letter = String.valueOf(word.charAt(i)).toUpperCase();
            if (letter.equals(key)) {
                letterCells.get(i).setText(letter);  // reveal letter
                found = true;
            }
        }

        if (!found) {
            wrongLetters++;
            keyButton.setEnabled(false); // disable key
            keyButton.setAlpha(0f); // visually disappear
        }

        // Check if all letters revealed
        boolean allRevealed = true;
        for (TextView cell : letterCells) {
            if (cell.getText().toString().equals("_")) {
                allRevealed = false;
                break;
            }
        }

        if (allRevealed) {
            long elapsedMillis = System.currentTimeMillis() - startTime;
            String time = String.format("%02d:%02d",
                    (elapsedMillis / 1000) / 60,
                    (elapsedMillis / 1000) % 60
            );

            Intent i = new Intent(this, gameWon.class);
            i.putExtra("word", word);
            i.putExtra("wrongLetters", wrongLetters);
            i.putExtra("time", time); // pass elapsed time
            finish();
            startActivity(i);
        }
    }

    private void startTimer() {
        timerHandler.post(new Runnable() {
            @Override
            public void run() {
                long elapsedMillis = System.currentTimeMillis() - startTime;
                String timeStr = String.format("%02d:%02d",
                        (elapsedMillis / 1000) / 60,
                        (elapsedMillis / 1000) % 60);
                timerText.setText(timeStr);
                timerHandler.postDelayed(this, 1000);
            }
        });
    }

    protected Queue<String> loadQueueFromCache(Context context) {
        Queue<String> queue = new LinkedList<>();
        try {
            FileInputStream fis = context.openFileInput("queue.cache");
            ObjectInputStream ois = new ObjectInputStream(fis);
            Object obj = ois.readObject();
            ois.close();
            fis.close();

            if (obj instanceof Queue<?>) {
                Queue<?> rawQueue = (Queue<?>) obj;

                boolean allStrings = true;
                for (Object item : rawQueue) {
                    if (!(item instanceof String)) {
                        allStrings = false;
                        break;
                    }
                }

                if (allStrings) {
                    queue = new LinkedList<>();
                    for (Object item : rawQueue) {
                        queue.add((String) item);
                    }
                } else {
                    Log.e("QueueLoad", "Queue contains non-String items!");
                }
            } else {
                Log.e("QueueLoad", "Cached object is not a Queue.");
            }

        } catch (IOException | ClassNotFoundException e) {
            Toast.makeText(this, e.toString(), Toast.LENGTH_SHORT).show();
            try {
                Queue<String> u = new LinkedList<>();
                FileOutputStream fos = this.openFileOutput("queue.cache", Context.MODE_PRIVATE);
                ObjectOutputStream oos = new ObjectOutputStream(fos);
                oos.writeObject(u);
                oos.close();
                fos.close();
            } catch (IOException y) {
                Toast.makeText(this, y.toString(), Toast.LENGTH_SHORT).show();
            }
        }
        return queue;
    }
}
