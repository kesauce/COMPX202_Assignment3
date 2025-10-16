package com.example.compx242_a3;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.model.Review;
import com.google.android.libraries.places.api.net.FetchPlaceRequest;
import com.google.android.libraries.places.api.net.PlacesClient;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringJoiner;

public class DescriptionActivity extends AppCompatActivity {

    //Tags for API errors
    public final String VOLLEYQUEUETAG = "VolleyQueueTag";
    public final String VOLLEYERRORTAG = "VolleyErrorTag";
    public final String VOLLEYRESPONSETAG = "VolleyResponseTag";
    public final String PLACESRESPONSETAG = "PlacesResponseTag";
    public final String PLACESERRORTAG = "PlacesErrorTag";

    public RequestQueue requestQueue;

    //API Request URLs and related elements
    public String placeRequestURL = "https://maps.googleapis.com/maps/api/streetview?size=640x400&key=" + BuildConfig.PLACES_API_KEY + "&location=";
    public String weatherRequestURL = "https://api.weatherapi.com/v1/current.json?key=" + BuildConfig.WEATHER_API_KEY + "&q=";
    public String placeID;
    public PlacesClient placesClient;
    public final ArrayList<PlaceData> placeData = new ArrayList<>();
    CustomRowAdapter adapter;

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

        //Initialise Volley RequestQueue
        VolleySingleton volleyInstance = VolleySingleton.getInstance(this);
        requestQueue = volleyInstance.getRequestQueue();

        //Get intent into
        Intent intent = getIntent();

        //Append parameters to API request URLs
        placeRequestURL += intent.getStringExtra("lat_long");
        weatherRequestURL += intent.getStringExtra("lat_long");

        placeID = intent.getStringExtra("place_ID");

        //Set park name TextView
        String parkName = intent.getStringExtra("park_name");
        TextView tv_parkName = findViewById(R.id.tv_parkName);
        tv_parkName.setText(parkName);

        //Initialise elements of the list to allow for elements to be placed at the specific indexes
        //needed to maintain the ListView order regardless of which API call completes first.
        //Entries cannot be initialised to null as they still need to be accessed for use in the
        //ListView.
        placeData.add(new PlaceData("Address", "", RowType.INFO));
        placeData.add(new PlaceData("Hours", "", RowType.INFO));
        placeData.add(new PlaceData("Current Weather", "", RowType.INFO));
        placeData.add(new PlaceData("Rating & Reviews", -1, -1, RowType.INFO));

        //Set ListView adapter to display park info
        adapter = new CustomRowAdapter(this, placeData);
        ListView lv_descriptionList = findViewById(R.id.lv_descriptionList);
        lv_descriptionList.setAdapter(adapter);

        //Make API requests for park info
        streetViewRequest();
        placesRequest();
        weatherRequest();
    }

    //Updates UI with park name and image
    public void streetViewRequest() {
        ImageView iv_parkImage = findViewById(R.id.iv_parkImage);

        //Create request for StreetView image
        ImageRequest imageRequest = new ImageRequest(placeRequestURL,
            //On success, add the image to the ImageView and make a log that the response was received
                bitmap -> {
                    iv_parkImage.setImageBitmap(bitmap);
                    Log.i(VOLLEYRESPONSETAG, "Street View Static API response received");
                }, 0, 0, ImageView.ScaleType.CENTER_CROP, Bitmap.Config.ARGB_8888,

            //On error, add a placeholder image and log the error
            volleyError -> {
                iv_parkImage.setImageDrawable(AppCompatResources.getDrawable(this, R.drawable.img_park_placeholder));
                Log.e(VOLLEYERRORTAG, "Street View Static API Call Failed: " + volleyError.toString());
        });

        //Add a tag to the Volley Request, and add to the request queue
        imageRequest.setTag(VOLLEYQUEUETAG);
        requestQueue.add(imageRequest);
    }

    public void placesRequest() {
        if (placesClient == null) {
            Places.initializeWithNewPlacesApiEnabled(getApplicationContext(), BuildConfig.PLACES_API_KEY);
            placesClient = Places.createClient(this);
        }

        List<Place.Field> placeFields = Arrays.asList(
                Place.Field.FORMATTED_ADDRESS,
                Place.Field.CURRENT_OPENING_HOURS,
                Place.Field.RATING,
                Place.Field.USER_RATING_COUNT,
                Place.Field.REVIEWS);

        FetchPlaceRequest placeRequest = FetchPlaceRequest.newInstance(placeID, placeFields);

        //Make Google Places API request
        placesClient.fetchPlace(placeRequest).addOnSuccessListener((response) -> {
            //Log the response
            Log.i(PLACESRESPONSETAG, response.toString());

            //Retrieve the Place object from the response to access it's data
            Place place = response.getPlace();

            //Get Address
            placeData.set(0, new PlaceData("Address", place.getFormattedAddress(), RowType.INFO));

            //Get Opening Hours
            if (place.getCurrentOpeningHours() != null) {

                List<String> hoursList = place.getCurrentOpeningHours().getWeekdayText();
                StringJoiner sj = new StringJoiner("\n");
                for (String s : hoursList) {
                    sj.add(s);
                }

                placeData.set(1, new PlaceData("Hours", sj.toString(), RowType.INFO));
            } else {
                placeData.set(1, new PlaceData("Hours", "Opening hours not available", RowType.INFO));
            }

            //Get Ratings
            if (place.getRating() == null || place.getUserRatingCount() == null) {
                placeData.set(3, new PlaceData("Rating & Reviews", -1, -1, RowType.RATING));
            } else {
                placeData.set(3, new PlaceData("Rating & Reviews", place.getRating(), place.getUserRatingCount(), RowType.RATING));
            }

            //Get Reviews
            List<Review> reviews = place.getReviews();
            if (reviews == null) {
                placeData.add(new PlaceData("No reviews available!", "", RowType.REVIEW));
            } else {
                for (Review r : reviews) {
                    Double rating = r.getRating();
                    String review = "\"" + r.getText() + "\"";
                    String author = r.getAuthorAttribution().getName();

                    String title = author + " (" + rating + " stars):";

                    placeData.add(new PlaceData(title, review, RowType.REVIEW));
                }
            }

            //Notify adapter to update ListView
            adapter.notifyDataSetChanged();

        }).addOnFailureListener((exception) -> {
            //On error, set default error messages to display in the ListView and log the error
            placeData.set(0, new PlaceData("Address", "Address could not be retrieved", RowType.INFO));
            placeData.set(1, new PlaceData("Hours", "Opening hours not available", RowType.INFO));
            placeData.set(3, new PlaceData("Rating & Reviews", -1, -1, RowType.INFO));
            Log.e(PLACESERRORTAG, "Places API Call Failed: " + exception);
        });
    }

    public void weatherRequest() {
        //Make Weather API request
        JsonObjectRequest weatherRequest = new JsonObjectRequest(weatherRequestURL, response -> {
            try {
                //Log that the response was received
                Log.i(VOLLEYRESPONSETAG, "Weather API response received:\n" + response);

                //Extract the response details
                JSONObject currentWeather = response.getJSONObject("current");
                double temperature = currentWeather.getDouble("temp_c");
                String condition = currentWeather.getJSONObject("condition").getString("text");

                //Construct the string for the ListView
                String weather = "Temperature: " + temperature + ", " + condition;
                placeData.set(2, new PlaceData("Current Weather", weather, RowType.INFO));

                //Notify adapter to update ListView
                adapter.notifyDataSetChanged();
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }, volleyError ->  {
            //On error, set default error messages to display in the ListView and log the error
            placeData.set(2, new PlaceData("Current Weather", "Weather data could not be retrieved!", RowType.INFO));
            Log.e(VOLLEYERRORTAG, "Weather API Call Failed: " + volleyError);
        });

        //Add a tag to the Volley Request, and add to the request queue
        weatherRequest.setTag(VOLLEYQUEUETAG);
        requestQueue.add(weatherRequest);
    }
}