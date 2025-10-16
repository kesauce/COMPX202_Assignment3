package com.example.compx242_a3;

import android.content.Context;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

import com.android.volley.RequestQueue;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.LatLng;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class MapsActivityTest {

    @Test
    public void mapInitialisationTest(){
        // Tries to launch an instance of map activity
        try(ActivityScenario<MapsActivity> scenario = ActivityScenario.launch(MapsActivity.class)) {
            // Grabs the map from the activity
            scenario.onActivity(activity -> {
                GoogleMap map = activity.getmMap();
                assertNotNull(map);
            });
        }
    }

    @Test
    // Tests if the current location is being show on the map
    public void currentLocationTest(){
        // Tries to launch an instance of map activity
        try(ActivityScenario<MapsActivity> scenario = ActivityScenario.launch(MapsActivity.class)){
            // Grabs the map from the activity
            scenario.onActivity(activity -> {
                GoogleMap map = activity.getmMap();
                assertNotNull(map);

            map.setOnMapLoadedCallback(() -> {
                LatLng target = map.getCameraPosition().target;

                // UOW coordinates
                assertEquals(-37.7950, target.latitude, 0.0001);
                assertEquals(175.3010, target.longitude, 0.0001);
            });
        });

    }

}}
