package edu.luc.etl.cs313.android.simplestopwatch.common;

/**
 * Observer interface for UI and audio update events emitted by the timer model.
 * Typically implemented by the Android adapter ({@code StopwatchAdapter}) so the
 * model remains decoupled from Android framework classes.
 *
 * @author laufer
 */
public interface StopwatchModelListener {
    /**
     * Notifies the view that the displayed remaining time has changed.
     *
     * @param timeValue remaining time in seconds (0 to {@link Constants#MAX_TIMER_SECONDS})
     */
    void onTimeUpdate(int timeValue);

    /**
     * Notifies the view that the active behavioral state has changed.
     *
     * @param stateId Android string resource ID representing the current state name
     */
    void onStateUpdate(int stateId);

    /**
     * Requests a short audible notification beep from the adapter.
     * Invoked by the state machine via {@code actionBeep()} while keeping media playback
     * isolated inside the Activity layer.
     */
    void onBeep();
}