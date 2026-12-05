package edu.luc.etl.cs313.android.simplestopwatch.model.state;

import edu.luc.etl.cs313.android.simplestopwatch.R;

/**
 * Alarm state entered when the countdown reaches {@code 00}.
 * Emits a notification beep on every clock tick indefinitely until the user presses the
 * multi-function button to silence the alarm and return to {@link StoppedState}.
 */
class AlarmingState implements StopwatchState {

    public AlarmingState(final StopwatchSMStateView sm) {
        this.sm = sm;
    }

    private final StopwatchSMStateView sm;

    @Override
    public void onStartStop() {
        // Button acts as Stop Alarm: halt periodic ticks, keep display at 00, return to Stopped.
        sm.actionStop();
        sm.actionReset();
        sm.toStoppedState();
    }

    @Override
    public void onTick() {
        // Continue beeping on every 1-second tick until user acknowledges.
        sm.actionBeep();
    }

    @Override
    public void updateView() {
        sm.updateUIRuntime();
    }

    @Override
    public int getId() {
        return R.string.ALARMING;
    }
}