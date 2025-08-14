package com.example.mealmates;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class HomeScreen extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_screen);

        findViewById(R.id.page3_btn1).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to start SecondActivity
                Intent intent = new Intent(HomeScreen.this, donar_login.class);
                startActivity(intent); // This starts the new activity
            }
        });

        findViewById(R.id.page3_btn2).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to start SecondActivity
                Intent intent = new Intent(HomeScreen.this, volu_login.class);
                startActivity(intent); // This starts the new activity
            }
        });

        findViewById(R.id.page3_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to start SecondActivity
                Intent intent = new Intent(HomeScreen.this, receiver_login.class);
                startActivity(intent); // This starts the new activity
            }
        });

        findViewById(R.id.button2).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to start SecondActivity
                Intent intent = new Intent(HomeScreen.this, AboutUs.class);
                startActivity(intent); // This starts the new activity
            }
        });

        findViewById(R.id.page3_btn5).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to start SecondActivity
                Intent intent = new Intent(HomeScreen.this, MapActivity.class);
                startActivity(intent); // This starts the new activity
            }
        });

        findViewById(R.id.page3_btn4).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to start SecondActivity
                Intent intent = new Intent(HomeScreen.this, History.class);
                startActivity(intent); // This starts the new activity
            }
        });

        findViewById(R.id.page3_btn3).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to start SecondActivity
                Intent intent = new Intent(HomeScreen.this, Logout.class);
                startActivity(intent); // This starts the new activity
            }
        });

        findViewById(R.id.btn_profile).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to start SecondActivity
                Intent intent = new Intent(HomeScreen.this, Profile.class);
                startActivity(intent); // This starts the new activity
            }
        });
    }
}