package com.example.compx242_a3;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

import com.android.volley.RequestQueue;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class VolleySingletonTest {
    // Store a context variable
    Context context;

    @Before
    public void setUp(){
        context = ApplicationProvider.getApplicationContext();
    }

    @Test
    // Ensures only 1 instance of the volley singleton is being created
    public void getInstanceTest(){
        VolleySingleton volleySingleton1 = VolleySingleton.getInstance(context);
        VolleySingleton volleySingleton2 = VolleySingleton.getInstance(context);

        assertSame(volleySingleton1, volleySingleton2);
    }

    @Test
    // Ensures that the request queue is being returned
    public void getRequestQueueTest(){
        VolleySingleton volleySingleton = VolleySingleton.getInstance(context);
        RequestQueue requestQueue = volleySingleton.getRequestQueue();
        assertNotNull(requestQueue);
    }
}
