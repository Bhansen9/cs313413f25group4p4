package edu.luc.etl.cs313.android.simplestopwatch.test.android;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import android.widget.Button;
import android.widget.TextView;
import edu.luc.etl.cs313.android.simplestopwatch.R;
import edu.luc.etl.cs313.android.simplestopwatch.android.StopwatchAdapter;

import static edu.luc.etl.cs313.android.simplestopwatch.common.Constants.MAX_TIMER_SECONDS;

/**
 * Abstract GUI-level test superclass of several essential stopwatch scenarios.
 *
 * @author laufer
 *
 * TODO move this and the other tests to src/test once Android Studio supports
 * non-instrumentation unit tests properly.
 */
public abstract class AbstractStopwatchActivityTest {

    /**
     * Verifies that the activity under test can be launched.
     */
    @Test
    public void testActivityCheckTestCaseSetUpProperly() {
        assertNotNull("activity should be launched successfully", getActivity());
    }

    /** Verifies that the timer initially displays 00. */
    @Test
    public void testActivityScenarioInit() {
        getActivity().runOnUiThread(() -> assertEquals("00", getDisplayedText()));
    }

    /**
     * Verifies the sequence 00 -> 01 -> 02 using the existing button.
     */
    @Test
    public void testActivityScenarioIncrement() {
        getActivity().runOnUiThread(() -> {
            assertEquals("00", getDisplayedText());
            assertTrue(getStartStopButton().performClick());
            assertEquals("01", getDisplayedText());
            assertTrue(getStartStopButton().performClick());
            assertEquals("02", getDisplayedText());
        });
    }

    /**
     * Verifies that the displayed value caps at 99.
     */
    @Test
    public void testActivityScenarioCapsAt99() {
        getActivity().runOnUiThread(() -> {
            for (var i = 0; i < MAX_TIMER_SECONDS + 10; i++) {
                assertTrue(getStartStopButton().performClick());
            }
            assertEquals("99", getDisplayedText());
        });
    }

    // auxiliary methods for easy access to UI widgets

    protected abstract StopwatchAdapter getActivity();

    protected String getDisplayedText() {
        final TextView seconds = getActivity().findViewById(R.id.seconds);
        return seconds.getText().toString();
    }

    protected Button getStartStopButton() {
        return getActivity().findViewById(R.id.startStop);
    }

    /**
     * Explicitly runs tasks scheduled to run on the UI thread in case this is required
     * by the testing framework, e.g., Robolectric.
     */
    protected void runUiThreadTasks() { }
}
