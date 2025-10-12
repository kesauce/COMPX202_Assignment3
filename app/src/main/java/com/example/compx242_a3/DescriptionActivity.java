package com.example.compx242_a3;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.net.FetchPlaceRequest;
import com.google.android.libraries.places.api.net.PlacesClient;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringJoiner;

public class DescriptionActivity extends AppCompatActivity {

    public static final String TAG = "VolleyQueueTag";

    private final VolleySingleton volleyInstance = VolleySingleton.getInstance(this);

    private final RequestQueue requestQueue = volleyInstance.getRequestQueue();

    private String placeRequestURL = "https://maps.googleapis.com/maps/api/streetview?location=";
    private String weatherRequestURL = "http://api.weatherapi.com/v1/current.json?key=770cc9681aeb4c21b93113257251210&q=";
    private String placeID;
    private String parkName;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_description);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();

        //Create API request URLS
        placeRequestURL += intent.getStringExtra("lat_long") + "&size=640x640&key=AIzaSyCyTt3ceHnFGON72oU1mf2hiJXbnR_RWlM";
        weatherRequestURL += intent.getStringExtra("lat_long");

        placeID = intent.getStringExtra("place_ID");
        parkName = intent.getStringExtra("park_name");

        getPlaceNameAndImage();
        getPlaceInfo();
    }

    //Updates UI with park name and image
    private void getPlaceNameAndImage() {
        //Access resources
        TextView tv_parkName = findViewById(R.id.tv_parkName);
        ImageView iv_parkImage = findViewById(R.id.iv_parkImage);

        tv_parkName.setText(parkName);

        //Create request for StreetView image
        ImageRequest imageRequest = new ImageRequest(placeRequestURL,
            iv_parkImage::setImageBitmap, 0, 0,
            ImageView.ScaleType.CENTER_CROP, Bitmap.Config.ARGB_8888,

            volleyError -> {
                 //TODO: Handle error, e.g. set imageview to indicate no image available
         });
        imageRequest.setTag(TAG);

        //Add the request to the RequestQueue
        requestQueue.add(imageRequest);
    }

    private void getPlaceInfo() {
        ArrayList<PlaceData> placeData = new ArrayList<>();

        Places.initializeWithNewPlacesApiEnabled(getApplicationContext(), "AIzaSyCyTt3ceHnFGON72oU1mf2hiJXbnR_RWlM");

        PlacesClient placesClient = Places.createClient(this);

        List<Place.Field> placeFields = Arrays.asList(
                Place.Field.FORMATTED_ADDRESS,
                Place.Field.CURRENT_OPENING_HOURS,
                Place.Field.RATING,
                Place.Field.USER_RATING_COUNT,
                Place.Field.REVIEWS);

        FetchPlaceRequest placeRequest = FetchPlaceRequest.newInstance(placeID, placeFields);

        //Make Google Places API request
        placesClient.fetchPlace(placeRequest).addOnSuccessListener((response) -> {
            Place place = response.getPlace();

            //Populate ListView
            placeData.add(new PlaceData("Address", place.getFormattedAddress()));

            if (place.getCurrentOpeningHours() != null) {
                List<String> hoursList = place.getCurrentOpeningHours().getWeekdayText();
                StringJoiner sj = new StringJoiner("\n");
                for (String s: hoursList) {
                    sj.add(s);
                }
                placeData.add(new PlaceData("Hours", sj.toString()));
            }
            else {
                placeData.add(new PlaceData("Hours", "Opening hours not available"));
            }

            placeData.add(new PlaceData("Rating & Reviews", place.getRating(), place.getUserRatingCount()));

            //TODO: Handle reviews


        }).addOnFailureListener((exception) -> {
            //TODO: Handle error, i.e. set list view to display error
        });

        //Make Weather API request
        JsonObjectRequest weatherRequest = new JsonObjectRequest(weatherRequestURL, response -> {
            try {
                JSONObject currentWeather = response.getJSONObject("current");
                double temperature = currentWeather.getDouble("temp_c");
                String condition = currentWeather.getJSONObject("condition").getString("text");

                String weather = "Temperature: " + temperature + ", " + condition;

                placeData.add(2, new PlaceData("Current Weather", weather));
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }, volleyError -> {
            //TODO: handle error
        });

        requestQueue.add(weatherRequest);

        CustomRowAdapter adapter = new CustomRowAdapter(this, placeData);
        ListView lv_descriptionList = findViewById(R.id.lv_descriptionList);
        lv_descriptionList.setAdapter(adapter);
    }
}