package com.example.testv11;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.LinkedList;
import java.util.Queue;


public class view_words extends AppCompatActivity{
    static int a = 0;
Queue<String> q;
        com.google.android.material.floatingactionbutton.FloatingActionButton AddWord, delWord;
    TextView tv;
    ImageButton btnBack, btnRefresh;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_words);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        q = loadQueueFromCache(view_words.this);
        btnBack = findViewById(R.id.back_button_from_view_words);
        btnBack.setOnClickListener(v -> {
            getOnBackPressedDispatcher().onBackPressed();
            finish();// Simulates the back button
        });
        tv = findViewById(R.id.words_count);

        btnRefresh = findViewById(R.id.refresh_button);
        btnRefresh.setOnClickListener(v -> {
            refreshWordList(q);
            onResume();
        });
        AddWord = findViewById(R.id.fab_add_word);
        AddWord.setOnClickListener(v ->{
            onPause();
            Intent i = new Intent(this, AddWord.class);
            startActivity(i);
        });
    }


    protected void refreshWordList(Queue<String> queue) {
        LinearLayout wordsList = findViewById(R.id.words_list);
        wordsList.removeAllViews(); // Clear the old list
        if (!queue.isEmpty()) {
            a = 0;
            for (String word : queue) {
                a++;
                addWordToView(word, findViewById(R.id.words_list), queue);
            }
            tv.setText("Total words: " + a);
        }
        else
            tv.setText("Total words: 0");
    }


    @Override
    public void onResume(){
        super.onResume();
        q = loadQueueFromCache(this);
        refreshWordList(q);
    }
    protected void addWordToView(String word, LinearLayout parentLayout, Queue<String> queue) {
        // Create horizontal layout for the word item
        LinearLayout itemLayout = new LinearLayout(this);
        itemLayout.setOrientation(LinearLayout.HORIZONTAL);
        itemLayout.setPadding(12, 12, 12, 12);
        itemLayout.setGravity(Gravity.CENTER_VERTICAL);

        // Create the TextView
        TextView wordText = new TextView(this);
        wordText.setText(word);
        wordText.setTextSize(16);
        wordText.setTextColor(Color.parseColor("#333333"));
        wordText.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        ));

        // Create the delete button
        FloatingActionButton deleteButton = new FloatingActionButton(this);
        deleteButton.setImageResource(android.R.drawable.ic_menu_delete);
        deleteButton.setColorFilter(Color.parseColor("#FFFFFF"));
        deleteButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F44336")));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(8, 8, 8, 8);
        deleteButton.setLayoutParams(params);
        deleteButton.setCompatElevation(6f);

        deleteButton.setOnClickListener(v -> {
            queue.remove(word);
            saveQueue(queue);
            refreshWordList(q);
        });

        // Add views to layout
        itemLayout.addView(wordText);
        itemLayout.addView(deleteButton);

        // Add the item layout to the parent layout
        parentLayout.addView(itemLayout);
    }


    protected void saveQueue(Queue<String> q){
        try {
            FileOutputStream fos = this.openFileOutput("queue.cache", Context.MODE_PRIVATE);
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(q);
            oos.close();
            fos.close();
        } catch (IOException e) {
            Toast.makeText(this, e.toString(), Toast.LENGTH_SHORT).show();
        }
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

        }
        catch (IOException | ClassNotFoundException e) {
            Toast.makeText(this, e.toString(), Toast.LENGTH_SHORT).show();
            try {
                Queue<String> u = new LinkedList<>();
                FileOutputStream fos = view_words.this.openFileOutput("queue.cache", Context.MODE_PRIVATE);
                ObjectOutputStream oos = new ObjectOutputStream(fos);
                oos.writeObject(u);
                oos.close();
                fos.close();
            } catch (IOException y) {
                Toast.makeText(view_words.this, y.toString(), Toast.LENGTH_SHORT).show();
            }
        }
        return queue;
    }

}