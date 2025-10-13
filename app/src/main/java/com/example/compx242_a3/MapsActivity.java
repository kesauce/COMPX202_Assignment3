package com.example.compx242_a3;

import static android.content.ContentValues.TAG;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.example.compx242_a3.databinding.ActivityMapsBinding;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.net.FetchPlaceRequest;
import com.google.android.libraries.places.api.net.FetchPlaceResponse;
import com.google.android.libraries.places.api.net.PlacesClient;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;
import com.google.android.libraries.places.api.model.AutocompleteSessionToken;
//import com.google.android.libraries.places.api.model.TypeFilter;


import java.util.Arrays;
import java.util.List;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private ActivityMapsBinding binding;
    private FusedLocationProviderClient fusedLocationClient;
    private PlacesClient placesClient;
    private AutocompleteSessionToken sessionToken;

    // Activity result launcher for Places Autocomplete
    private ActivityResultLauncher<Intent> placeAutocompleteLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Places SDK with new API
        initializeNewPlacesSDK();

        // Set up the Autocomplete launcher
        setupAutocompleteLauncher();

        // Set up search view
        setupSearchView();

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        // Check location permissions
        checkLocationPermissions();
    }

    private void initializeNewPlacesSDK() {
        // Initialize with new Places API enabled
        if (!Places.isInitialized()) {
            Places.initializeWithNewPlacesApiEnabled(getApplicationContext(), "AIzaSyCyTt3ceHnFGON72oU1mf2hiJXbnR_RWlM");
        }
        placesClient = Places.createClient(this);

        // Create initial session token
        sessionToken = AutocompleteSessionToken.newInstance();
    }




    private void setupAutocompleteLauncher() {
        placeAutocompleteLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            handlePlaceSelection(data);
                        }
                    }
                    else if (result.getResultCode() == AutocompleteActivity.RESULT_ERROR) {
                        Intent data = result.getData();
                        Status status = Autocomplete.getStatusFromIntent(data);
                        Log.e(TAG, "Error during autocomplete: " + status.getStatusMessage());
                        Toast.makeText(this, "Place search failed: " + status.getStatusMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                    else if (result.getResultCode() == RESULT_CANCELED) {
                        // User canceled the search
                        Log.i(TAG, "User canceled place search");

                        // Clear focus and hide keyboard
                        androidx.appcompat.widget.SearchView searchView = findViewById(R.id.searchView);
                        searchView.clearFocus();
                    }
                });
    }

    private void setupSearchView() {
        androidx.appcompat.widget.SearchView searchView = findViewById(R.id.searchView);

        searchView.setOnQueryTextListener(new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // Launch Places Autocomplete when user submits search
                launchPlacesAutocomplete();
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // You could implement real-time suggestions here
                return false;
            }
        });

        // Also launch when search view is focused
        searchView.setOnQueryTextFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                launchPlacesAutocomplete();
            }
        });

        // Launch when search icon is clicked
        searchView.setOnSearchClickListener(v -> {
            launchPlacesAutocomplete();
        });
    }

    //builds the intent to be used to search for the location
    private void launchPlacesAutocomplete() {
        try {
            // Create a new intent builder for Places Autocomplete
            Intent autocompleteIntent = new Autocomplete.IntentBuilder(
                    AutocompleteActivityMode.OVERLAY,
                    Arrays.asList(
                            Place.Field.ID,
                            Place.Field.DISPLAY_NAME,
                            Place.Field.LOCATION,
                            Place.Field.FORMATTED_ADDRESS,
                            Place.Field.TYPES
                    ))
                    .build(this);

            // Launch the Autocomplete activity
            placeAutocompleteLauncher.launch(autocompleteIntent);

        } catch (Exception e) {
            Log.e(TAG, "Error launching Places Autocomplete", e);
            Toast.makeText(this, "Error starting place search", Toast.LENGTH_SHORT).show();
        }
    }

    private void handlePlaceSelection(Intent data) {
        // Get the selected place
        Place place = Autocomplete.getPlaceFromIntent(data);

        // Update the map with the selected place
        updateMapWithSelectedPlace(place);

        // Create a new session token for the next request
        sessionToken = AutocompleteSessionToken.newInstance();

        // unfocus the text box
        androidx.appcompat.widget.SearchView searchView = findViewById(R.id.searchView);
        searchView.clearFocus();
    }

    private void updateMapWithSelectedPlace(Place place) {
        LatLng latLng = place.getLocation();
        if (latLng != null && mMap != null) {
            // Clear existing markers
            mMap.clear();

            // Add marker for selected place
            mMap.addMarker(new MarkerOptions()
                    .position(latLng)
                    .title(place.getDisplayName())
                    .snippet(place.getFormattedAddress())
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));

            // Move camera to the selected place
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f));

            // Show success message
            String message = "Place selected: " + place.getDisplayName();
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

            Log.i(TAG, "Place: " + place.getDisplayName() + ", " + place.getFormattedAddress());
        } else {
            Toast.makeText(this, "Place location not available", Toast.LENGTH_SHORT).show();
        }
    }

//    private void fetchPlaceDetails(String placeId) {
//        // Specify the fields to request
//        List<Place.Field> placeFields = Arrays.asList(
//                Place.Field.DISPLAY_NAME,
//                Place.Field.FORMATTED_ADDRESS,
//                Place.Field.LOCATION,
//                Place.Field.NATIONAL_PHONE_NUMBER,
//                Place.Field.WEBSITE_URI,
//                Place.Field.OPENING_HOURS
//        );
//
//        // Create fetch request
//        FetchPlaceRequest request = FetchPlaceRequest.builder(placeId, placeFields)
//                .setSessionToken(sessionToken)
//                .build();
//
//        // Fetch place details
//        placesClient.fetchPlace(request)
//                .addOnSuccessListener((response) -> {
//                    Place detailedPlace = response.getPlace();
//                    Log.i(TAG, "Detailed place info: " + detailedPlace.getDisplayName());
//                })
//                .addOnFailureListener((exception) -> {
//                    Log.e(TAG, "Place details fetch failed: " + exception.getMessage());
//                });
//    }

    private void checkLocationPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            Log.w(TAG, "Location permission not granted -> requesting");
            askPermissions();
        }
        else {
            Log.w(TAG, "Location permission already granted");
        }
    }

    private void askPermissions() {
        ActivityResultLauncher<String[]> permissionLauncher =
                registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {

                    boolean finePermission = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                    boolean coarsePermission = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);

                    if (finePermission && coarsePermission) {
                        Log.w(TAG, "Location permission granted");
                        Toast.makeText(this, "Location permission granted", Toast.LENGTH_SHORT).show();
                        enableUserLocation();
                        getCurrentLocation();
                    } else {
                        Log.w(TAG, "Location permission denied");
                        Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
                        // Continue without location features
                    }
                });

        permissionLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

            enableUserLocation();
            getCurrentLocation();
        }
    }

    private void enableUserLocation() {
        if (mMap != null &&
                (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED)) {

            mMap.setMyLocationEnabled(true);
            mMap.getUiSettings().setMyLocationButtonEnabled(true);
        }
    }

    private void getCurrentLocation() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null && mMap != null) {
                        LatLng current = new LatLng(location.getLatitude(), location.getLongitude());
                        updateMapWithCurrentLocation(current);
                    }
                });
    }

    private void updateMapWithCurrentLocation(LatLng coordinates) {
        mMap.addMarker(new MarkerOptions()
                .position(coordinates)
                .title("Current location")
                .icon(BitmapDescriptorFactory.fromResource(R.drawable.img_marker_location_current)));

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(coordinates, 15f));
    }
}