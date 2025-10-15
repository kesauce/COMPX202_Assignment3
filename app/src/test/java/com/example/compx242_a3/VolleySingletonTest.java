package com.example.compx242_a3;

import static org.junit.Assert.*;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.android.volley.RequestQueue;

import org.junit.Before;
import org.junit.Test;

public class VolleySingletonTest {
    // Create the context of the app
    Context context;

    @Before
    public void setUp(){
        context = ApplicationProvider.getApplicationContext();
    }

    @Test
    // Tests that
    public void getInstanceTest() {
        // Ensure that both instance are the same
        VolleySingleton volleySingleton1 = VolleySingleton.getInstance(context);
        VolleySingleton volleySingleton2 = VolleySingleton.getInstance(context);

        assertSame(volleySingleton1, volleySingleton2);
    }

    @Test
    public void getRequestQueue() {
    }
}