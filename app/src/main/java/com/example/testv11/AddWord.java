package com.example.testv11;

import android.content.Context;
import android.content.Intent;
import android.media.Image;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Queue;

public class AddWord extends AppCompatActivity {
    String word;
    EditText r;
    Button save, done;
    ImageButton backButton;
    Queue<String> q;
    boolean flag = true;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_word);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        backButton = findViewById(R.id.back_button_from_AddWord);
        backButton.setOnClickListener(v -> {
            getOnBackPressedDispatcher().onBackPressed();
            finish();// Simulates the back button
        });


        q = loadQueueFromCache(this);
        save = findViewById(R.id.btn_save_word);
        done = findViewById(R.id.btn_done);
        done.setOnClickListener(v ->{
            getOnBackPressedDispatcher().onBackPressed();
           finish();
        });
        save.setOnClickListener(v ->{
             r = findViewById(R.id.newWord);
            word = r.getText().toString().trim();
            r.setText("");
            try {
                if (q.contains(word)){
                    Toast.makeText(this, "word already exists", Toast.LENGTH_SHORT).show();
                    flag = false;
                }
                else if(word.contains(" ")) {
                    Toast.makeText(this, "no spaces allowed, only one word", Toast.LENGTH_SHORT).show();
                    flag = false;
                }
                else if(!word.equals("")){
                    q.offer(word);
                }
                else {
                    flag = false;
                    Toast.makeText(this, "type a word", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "save failed", Toast.LENGTH_SHORT).show();
                flag = false;
            }
        finally {
                if(flag)
                    Toast.makeText(AddWord.this, "word saved!", Toast.LENGTH_SHORT).show();
            }
        });


    }

    @Override
    public void finish(){
        super.finish();
        try {
            FileOutputStream fos = AddWord.this.openFileOutput("queue.cache", Context.MODE_PRIVATE);
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(q);
            oos.close();
            fos.close();
        } catch (IOException e) {
            Toast.makeText(AddWord.this, e.toString(), Toast.LENGTH_SHORT).show();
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
                FileOutputStream fos = AddWord.this.openFileOutput("queue.cache", Context.MODE_PRIVATE);
                ObjectOutputStream oos = new ObjectOutputStream(fos);
                oos.writeObject(u);
                oos.close();
                fos.close();
            } catch (IOException y) {
                Toast.makeText(AddWord.this, y.toString(), Toast.LENGTH_SHORT).show();
            }
        }
        return queue;
    }

}