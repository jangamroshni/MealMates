package com.example.mealmates;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.Toast;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceError;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class Logout extends AppCompatActivity {

    private WebView pieChartWebView;
    private Button refreshButton;

    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logout);

        pieChartWebView = findViewById(R.id.pieChartWebView);
        refreshButton = findViewById(R.id.refreshButton);

        // Request camera permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_REQUEST_CODE);
        }

        // WebView setup
        WebSettings webSettings = pieChartWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }

        pieChartWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    Toast.makeText(Logout.this, "Chart Load Error: " + error.getDescription(), Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Firebase anonymous sign-in
        FirebaseAuth.getInstance().signInAnonymously().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                loadPieChart(); // Load data after successful login
            } else {
                Toast.makeText(Logout.this, "Firebase Auth Failed", Toast.LENGTH_SHORT).show();
            }
        });

        refreshButton.setOnClickListener(v -> loadPieChart());
    }

    private void loadPieChart() {
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("Users");

        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int donorCount = 0, receiverCount = 0, volunteerCount = 0;

                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    String role = userSnapshot.child("role").getValue(String.class);
                    Log.d("UserRole", "Role found: " + role);
                    if (role != null) {
                        switch (role) {
                            case "Donor": donorCount++; break;
                            case "Receiver": receiverCount++; break;
                            case "Volunteer": volunteerCount++; break;
                        }
                    }
                }

                String pieChartHtml = generatePieChartHtml(donorCount, receiverCount, volunteerCount);
                pieChartWebView.loadData(pieChartHtml, "text/html", "UTF-8");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Logout.this, "Firebase Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String generatePieChartHtml(int donorCount, int receiverCount, int volunteerCount) {
        return "<html><head>" +
                "<script type=\"text/javascript\" src=\"https://www.gstatic.com/charts/loader.js\"></script>" +
                "<script type=\"text/javascript\">" +
                "google.charts.load('current', {'packages':['corechart']});" +
                "google.charts.setOnLoadCallback(drawChart);" +
                "function drawChart() {" +
                "var data = google.visualization.arrayToDataTable([" +
                "['Role', 'Count']," +
                "['Donor', " + donorCount + "]," +
                "['Receiver', " + receiverCount + "]," +
                "['Volunteer', " + volunteerCount + "]" +
                "]);" +
                "var options = {title:'User Roles', is3D:true};" +
                "var chart = new google.visualization.PieChart(document.getElementById('piechart_3d'));" +
                "chart.draw(data, options);" +
                "}" +
                "</script></head>" +
                "<body><div id=\"piechart_3d\" style=\"width:100%;height:100%;\"></div></body></html>";
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Camera Permission Granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Camera Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (pieChartWebView != null) {
            pieChartWebView.destroy();
        }
        super.onDestroy();
    }
}
