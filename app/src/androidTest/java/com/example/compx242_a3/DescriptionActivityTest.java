package com.example.compx242_a3;

import static org.junit.Assert.assertEquals;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;


import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class DescriptionActivityTest {

    Intent intent;

    @Before
    public void createIntent() {
        //Create intent to simulate starting DescriptionActivity from MapsActivity with a known location
        intent = new Intent(ApplicationProvider.getApplicationContext(), DescriptionActivity.class);
        intent.putExtra("place_ID", "ChIJIVCJ2jMZbW0RwCmdJGLvAA8");
        intent.putExtra("lat_long", "-37.7954794,175.3043893");
        intent.putExtra("park_name", "Jansen Park");
    }

    @Test
    public void URLConstructionforWeatherAPITest() {
        try(ActivityScenario<DescriptionActivity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> assertEquals(("https://api.weatherapi.com/v1/current.json?key=" + BuildConfig.WEATHER_API_KEY + "&q=-37.7954794,175.3043893"), activity.weatherRequestURL));
        }
    }

    @Test
    public void URLConstructionforPlacesAPITest() {
        try(ActivityScenario<DescriptionActivity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> assertEquals(("https://maps.googleapis.com/maps/api/streetview?size=640x400&key=" + BuildConfig.PLACES_API_KEY + "&location=-37.7954794,175.3043893"), activity.placeRequestURL));
        }
    }


}