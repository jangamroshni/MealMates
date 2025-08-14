package com.example.mealmates;

import android.Manifest;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.*;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class Donation_form extends AppCompatActivity implements OnMapReadyCallback {

    private Spinner spinnerFoodType;
    private NumberPicker quantityPicker, qualityPicker;
    private TimePicker timePicker;
    private EditText editDonorName, editDonorPhone, editLocation;
    private Button buttonDonate;
    private MapView mapView;

    private FirebaseAuth mAuth;
    private DatabaseReference donationsRef, usersRef;

    private FusedLocationProviderClient fusedLocationClient;
    private GoogleMap googleMap;
    private LatLng selectedLatLng;

    private static final String MAP_VIEW_BUNDLE_KEY = "MapViewBundleKey";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donation_form);

        // Initialize views
        spinnerFoodType = findViewById(R.id.spinnerFoodType);
        quantityPicker = findViewById(R.id.quantityPicker);
        qualityPicker = findViewById(R.id.qualityPicker);
        timePicker = findViewById(R.id.timePicker);
        editDonorName = findViewById(R.id.editDonorName);
        editDonorPhone = findViewById(R.id.editDonorPhone);
        editLocation = findViewById(R.id.editLocation);
        buttonDonate = findViewById(R.id.buttonDonate);
        mapView = findViewById(R.id.mapView);

        // Firebase references
        mAuth = FirebaseAuth.getInstance();
        donationsRef = FirebaseDatabase.getInstance().getReference("donations");
        usersRef = FirebaseDatabase.getInstance().getReference("Users");

        // UI setup
        setupSpinnersAndPickers();
        fetchUserDetails();

        // MapView setup
        Bundle mapViewBundle = savedInstanceState != null ? savedInstanceState.getBundle(MAP_VIEW_BUNDLE_KEY) : null;
        mapView.onCreate(mapViewBundle);
        mapView.getMapAsync(this);

        // OnClick
        buttonDonate.setOnClickListener(v -> uploadDonation());
    }

    private void setupSpinnersAndPickers() {
        String[] foodOptions = {"Rice", "Dal", "Sabzi", "Dry Ingredients", "Drink", "Vegetables"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, foodOptions);
        spinnerFoodType.setAdapter(adapter);

        quantityPicker.setMinValue(1);
        quantityPicker.setMaxValue(50);
        qualityPicker.setMinValue(1);
        qualityPicker.setMaxValue(24);
        timePicker.setIs24HourView(false);
    }

    private void fetchUserDetails() {
        String userId = mAuth.getCurrentUser().getUid();
        usersRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("Name").getValue(String.class);
                    String phone = snapshot.child("Mobile").getValue(String.class);
                    if (name != null) editDonorName.setText(name);
                    if (phone != null) editDonorPhone.setText(phone);
                }
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Donation_form.this, "Failed to load user info", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchLocationAndCenterMap() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Location permission not granted", Toast.LENGTH_SHORT).show();
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null && googleMap != null) {
                selectedLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(selectedLatLng, 15));
                googleMap.addMarker(new MarkerOptions().position(selectedLatLng).title("Pickup Location"));
                getAddressFromCoordinates(location.getLatitude(), location.getLongitude());
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap map) {
        this.googleMap = map;
        googleMap.getUiSettings().setZoomControlsEnabled(true);

        fetchLocationAndCenterMap();

        googleMap.setOnCameraIdleListener(() -> {
            selectedLatLng = googleMap.getCameraPosition().target;
            getAddressFromCoordinates(selectedLatLng.latitude, selectedLatLng.longitude);
        });
    }

    private void getAddressFromCoordinates(double latitude, double longitude) {
        Geocoder geocoder = new Geocoder(this);
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                String address = addresses.get(0).getAddressLine(0);
                editLocation.setText(address);
            } else {
                editLocation.setText("Address not found");
            }
        } catch (Exception e) {
            e.printStackTrace();
            editLocation.setText("Geocoding error");
        }
    }

    private void uploadDonation() {
        String foodType = spinnerFoodType.getSelectedItem().toString();
        int quantity = quantityPicker.getValue();
        int quality = qualityPicker.getValue();
        String preparedAt = new SimpleDateFormat("hh:mm a", Locale.getDefault())
                .format(new GregorianCalendar(0, 0, 0, timePicker.getHour(), timePicker.getMinute()).getTime());
        String donorName = editDonorName.getText().toString();
        String donorPhone = editDonorPhone.getText().toString();

        if (selectedLatLng == null) {
            Toast.makeText(this, "Please select location on map", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Uploading donation...");
        progressDialog.show();

        String donationId = donationsRef.push().getKey();
        Map<String, Object> donationData = new HashMap<>();
        donationData.put("donationId", donationId);
        donationData.put("donorId", mAuth.getCurrentUser().getUid());
        donationData.put("donorName", donorName);
        donationData.put("donorPhone", donorPhone);
        donationData.put("foodType", foodType);
        donationData.put("quantity", quantity + " kg");
        donationData.put("quality", quality + " hour(s)");
        donationData.put("preparedAt", preparedAt);
        donationData.put("status", "pending");
        donationData.put("receiverId", null);
        donationData.put("location", selectedLatLng.latitude + "," + selectedLatLng.longitude);
        donationData.put("address", editLocation.getText().toString());

        donationsRef.child(donationId).setValue(donationData).addOnCompleteListener(task -> {
            progressDialog.dismiss();
            if (task.isSuccessful()) showThankYouDialog();
            else Toast.makeText(this, "Failed to upload donation", Toast.LENGTH_SHORT).show();
        });
    }

    private void showThankYouDialog() {
        new AlertDialog.Builder(this)
                .setTitle("🎉 Thank You!")
                .setMessage("Your food donation has been successfully submitted.")
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }

    // MapView lifecycle
    @Override public void onResume() { super.onResume(); mapView.onResume(); }
    @Override public void onStart() { super.onStart(); mapView.onStart(); }
    @Override public void onStop() { super.onStop(); mapView.onStop(); }
    @Override public void onPause() { mapView.onPause(); super.onPause(); }
    @Override public void onDestroy() { mapView.onDestroy(); super.onDestroy(); }
    @Override public void onLowMemory() { super.onLowMemory(); mapView.onLowMemory(); }
    @Override protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        Bundle mapViewBundle = outState.getBundle(MAP_VIEW_BUNDLE_KEY);
        if (mapViewBundle == null) {
            mapViewBundle = new Bundle();
            outState.putBundle(MAP_VIEW_BUNDLE_KEY, mapViewBundle);
        }
        mapView.onSaveInstanceState(mapViewBundle);
    }
}
