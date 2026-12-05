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
 * Abstract GUI-level test superclass of essential Android timer scenarios.
 * Executed by both Robolectric unit tests and Android instrumentation tests.
 *
 * @author laufer
 */
public abstract class AbstractStopwatchActivityTest {

    /**
     * Verifies that the activity under test can be launched.
     */
    @Test
    public void testActivityCheckTestCaseSetUpProperly() {
        assertNotNull("activity should be launched successfully", getActivity());
    }

    /** Verifies that the timer initially displays 00 in the Stopped state. */
    @Test
    public void testActivityScenarioInit() {
        getActivity().runOnUiThread(() -> {
            assertEquals("00", getDisplayedText());
            assertEquals(getActivity().getString(R.string.STOPPED), getStateText());
        });
    }

    /**
     * Verifies the sequence 00 -> 01 -> 02 using the single multi-function button.
     */
    @Test
    public void testActivityScenarioIncrement() {
        getActivity().runOnUiThread(() -> {
            assertEquals("00", getDisplayedText());
            assertTrue(getStartStopButton().performClick());
            assertEquals("01", getDisplayedText());
            assertEquals(getActivity().getString(R.string.WAITING), getStateText());
            assertTrue(getStartStopButton().performClick());
            assertEquals("02", getDisplayedText());
            assertEquals(getActivity().getString(R.string.WAITING), getStateText());
        });
    }

    /**
     * Verifies that the displayed value caps at 99 and immediately enters Running.
     */
    @Test
    public void testActivityScenarioCapsAt99() {
        getActivity().runOnUiThread(() -> {
            for (var i = 0; i < MAX_TIMER_SECONDS; i++) {
                assertTrue(getStartStopButton().performClick());
            }
            assertEquals("99", getDisplayedText());
            assertEquals(getActivity().getString(R.string.RUNNING), getStateText());
        });
    }

    /**
     * Verifies full UI state progression: Stopped -> Waiting -> Running (at 99) ->
     * Stopped (canceled back to 00 on next button press).
     */
    @Test
    public void testActivityScenarioCancelFromRunning() {
        getActivity().runOnUiThread(() -> {
            assertEquals("00", getDisplayedText());
            assertEquals(getActivity().getString(R.string.STOPPED), getStateText());
            for (var i = 0; i < MAX_TIMER_SECONDS; i++) {
                assertTrue(getStartStopButton().performClick());
            }
            assertEquals("99", getDisplayedText());
            assertEquals(getActivity().getString(R.string.RUNNING), getStateText());
            // Pressing the button while running cancels and resets to 00 in Stopped.
            assertTrue(getStartStopButton().performClick());
            assertEquals("00", getDisplayedText());
            assertEquals(getActivity().getString(R.string.STOPPED), getStateText());
        });
    }

    // auxiliary methods for easy access to UI widgets

    protected abstract StopwatchAdapter getActivity();

    protected String getDisplayedText() {
        final TextView seconds = getActivity().findViewById(R.id.seconds);
        return seconds.getText().toString();
    }

    protected String getStateText() {
        final TextView stateName = getActivity().findViewById(R.id.stateName);
        return stateName.getText().toString();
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