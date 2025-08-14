package com.example.mealmates;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    public static int slide_in_right;
    EditText id, name, address, mob, food_type, quantity;
    Button btnSubmit, btnShow;

    FirebaseDatabase db = FirebaseDatabase.getInstance();
    DatabaseReference reference = db.getReference().child("Users");


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        id = findViewById(R.id.editDonorId);
        name = findViewById(R.id.editName);
        address = findViewById(R.id.editAddress);
        mob = findViewById(R.id.editContact);
        food_type = findViewById(R.id.editfoodtype);
        quantity = findViewById(R.id.editQuntity);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnShow = findViewById(R.id.btnShow);

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String Id = id.getText().toString();
                String Name = name.getText().toString();
                String Address = address.getText().toString();
                String Mobile = mob.getText().toString();
                String Food = food_type.getText().toString();
                String Quantity = quantity.getText().toString();
                String Role = "Donor"; // <-- You can replace this with dynamic input if needed

                HashMap<String, String> usermap = new HashMap<>();
                usermap.put("ID", Id);
                usermap.put("Name", Name);
                usermap.put("Address", Address);
                usermap.put("Mobile", Mobile);
                usermap.put("Food", Food);
                usermap.put("Quantity", Quantity);
                usermap.put("role", Role); // <-- Important for pie chart

                reference.push().setValue(usermap).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        Toast.makeText(MainActivity.this, "Data Saved", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        btnShow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(),showDataActivity.class);
                startActivity(intent);
                finish();
            }
        });





    }
}