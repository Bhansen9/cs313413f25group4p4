package edu.luc.etl.cs313.android.simplestopwatch.test.android;

import static org.junit.Assert.assertEquals;

import android.media.ToneGenerator;
import edu.luc.etl.cs313.android.simplestopwatch.android.StopwatchAdapter;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToneGenerator;

/**
 * Concrete Robolectric test subclass. For the Gradle unitTest task to work,
 * the Robolectric dependency needs to be isolated here instead of being present in src/main.
 *
 * @author laufer
 * @see http://pivotal.github.com/robolectric
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 23)
public class StopwatchActivityRobolectric extends AbstractStopwatchActivityTest {

    private static String TAG = "stopwatch-android-activity-robolectric";

    private StopwatchAdapter activity;

    @Before
    public void setUp() {
        ShadowToneGenerator.reset();
        activity = Robolectric.buildActivity(StopwatchAdapter.class).create().start().visible().get();
    }

    @Test
    public void testOnBeepPlaysTone() {
        activity.onBeep();

        final var playedTones = ShadowToneGenerator.getPlayedTones();
        assertEquals(1, playedTones.size());
        assertEquals(ToneGenerator.TONE_PROP_BEEP, playedTones.get(0).type());
    }

    @Override
    protected StopwatchAdapter getActivity() {
        return activity;
    }

    @Override
    protected void runUiThreadTasks() {
        // Robolectric requires us to run the scheduled tasks explicitly!
        org.robolectric.shadows.ShadowLooper.runUiThreadTasks();
    }
}
