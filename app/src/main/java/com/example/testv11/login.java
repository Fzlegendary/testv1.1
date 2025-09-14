package com.example.testv11;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class login extends AppCompatActivity {
    Button btn;
    String password, username;
    EditText password1, username1;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        password1 = findViewById(R.id.ETpassword);
        username1 = findViewById(R.id.ETusername);
        btn = findViewById(R.id.btnLogin);
        btn.setOnClickListener(v -> {
            password = password1.getText().toString().trim();
            username = username1.getText().toString().trim();
            Intent i = new Intent(login.this, home.class);
            if( 4 < username.length()){
                i.putExtra("username", username);;
                startActivity(i);
                finish();
            }
            else {
                Toast.makeText(login.this, "username must be more than 4 characters", Toast.LENGTH_SHORT).show();
            }
        });
    }
}