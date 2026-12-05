package edu.luc.etl.cs313.android.simplestopwatch.android;

import android.app.Activity;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.TextView;

import java.util.Locale;

import edu.luc.etl.cs313.android.simplestopwatch.R;
import edu.luc.etl.cs313.android.simplestopwatch.common.StopwatchModelListener;
import edu.luc.etl.cs313.android.simplestopwatch.model.ConcreteStopwatchModelFacade;
import edu.luc.etl.cs313.android.simplestopwatch.model.StopwatchModelFacade;

/**
 * Thin Android {@link Activity} adapter in the Model-View-Adapter (MVA) architecture.
 * Translates UI button clicks into model calls, marshals model updates onto the UI thread,
 * and owns Android audio playback ({@link ToneGenerator}) for timer beeps.
 *
 * @author laufer
 */
public class StopwatchAdapter extends Activity implements StopwatchModelListener {

    private static String TAG = "stopwatch-android-activity";
    private static final int BEEP_DURATION_MILLIS = 200;

    private ToneGenerator toneGenerator;
    private boolean audioReleased;

    /**
     * The state-based dynamic model facade.
     */
    private StopwatchModelFacade model;

    /**
     * Injects the timer model facade (also supports test substitution if needed).
     *
     * @param model timer model facade instance
     */
    protected void setModel(final StopwatchModelFacade model) {
        this.model = model;
    }

    @Override
    protected void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // inject dependency on view so this adapter receives UI events
        setContentView(R.layout.activity_main);
        // inject dependency on model into this so model receives UI events
        this.setModel(new ConcreteStopwatchModelFacade());
        // inject dependency on this into model to register for UI updates
        model.setModelListener(this);
    }

    @Override
    public boolean onCreateOptionsMenu(final Menu menu) {
        getMenuInflater().inflate(R.menu.activity_main, menu);
        return true;
    }

    @Override
    protected void onStart() {
        super.onStart();
        model.start();
    }

    /**
     * Updates the two-digit remaining-seconds display on the Android UI thread.
     *
     * @param time remaining time in seconds
     */
    public void onTimeUpdate(final int time) {
        // UI adapter responsibility to schedule incoming events on UI thread
        runOnUiThread(() -> {
            final TextView tvS = findViewById(R.id.seconds);
            final var locale = Locale.getDefault();
            tvS.setText(String.format(locale, "%02d", time));
        });
    }

    /**
     * Updates the displayed state label on the Android UI thread.
     *
     * @param stateId string resource ID for the active state name
     */
    public void onStateUpdate(final int stateId) {
        // UI adapter responsibility to schedule incoming events on UI thread
        runOnUiThread(() -> {
            final TextView stateName = findViewById(R.id.stateName);
            stateName.setText(getString(stateId));
        });
    }

    /**
     * Plays a short alarm-stream beep tone on demand.
     * Synchronized with {@link #onDestroy()} to prevent using a released {@link ToneGenerator}
     * when background timer ticks race with Activity teardown.
     */
    @Override
    public synchronized void onBeep() {
        if (audioReleased) {
            return;
        }
        if (toneGenerator == null) {
            toneGenerator =
                    new ToneGenerator(AudioManager.STREAM_ALARM, ToneGenerator.MAX_VOLUME);
        }
        toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, BEEP_DURATION_MILLIS);
    }

    @Override
    protected synchronized void onDestroy() {
        // Release native audio resources cleanly when the Activity is destroyed.
        audioReleased = true;
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }
        super.onDestroy();
    }

    /**
     * Forwards multi-function button click events from the XML layout to the model.
     *
     * @param view clicked button view
     */
    public void onStartStop(final View view) {
        model.onStartStop();
    }

}