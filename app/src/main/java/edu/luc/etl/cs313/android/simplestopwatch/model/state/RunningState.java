package edu.luc.etl.cs313.android.simplestopwatch.model.state;

import edu.luc.etl.cs313.android.simplestopwatch.R;

/**
 * Active countdown state. Decrements remaining time by one second on each clock tick,
 * transitions to {@link AlarmingState} when time reaches zero, or cancels back to
 * {@link StoppedState} at {@code 00} if the user presses the button.
 */
class RunningState implements StopwatchState {

    public RunningState(final StopwatchSMStateView sm) {
        this.sm = sm;
    }

    private final StopwatchSMStateView sm;

    @Override
    public void onStartStop() {
        // Button acts as Cancel while running: stop clock, reset display to 00, return to Stopped.
        sm.actionStop();
        sm.actionReset();
        sm.toStoppedState();
    }

    @Override
    public void onTick() {
        // Decrement first and then test for zero so the alarm begins immediately upon reaching 00.
        sm.actionDec();
        // Keep the clock running so AlarmingState can beep once per tick until stopped.
        if (sm.isTimeZero()) { sm.actionBeep(); sm.toAlarmingState(); }
    }

    @Override
    public void updateView() {
        sm.updateUIRuntime();
    }

    @Override
    public int getId() {
        return R.string.RUNNING;
    }
}