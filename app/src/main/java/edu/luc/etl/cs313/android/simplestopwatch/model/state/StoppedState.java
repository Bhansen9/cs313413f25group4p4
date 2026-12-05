package edu.luc.etl.cs313.android.simplestopwatch.model.state;

import edu.luc.etl.cs313.android.simplestopwatch.R;

/**
 * Initial idle state where the timer is stopped at {@code 00} seconds and the clock is off.
 * Pressing the multi-function button increments the time to {@code 01}, starts the 1-second
 * clock for the 3-second idle timeout, and transitions to {@link WaitingState}.
 */
class StoppedState implements StopwatchState {

    public StoppedState(final StopwatchSMStateView sm) {
        this.sm = sm;
    }

    private final StopwatchSMStateView sm;

    @Override
    public void onStartStop() {
        // Begin time entry: clear any prior idle count, increment 0 -> 1, and start timeout clock.
        sm.actionResetIdle();
        sm.actionInc();
        sm.actionStart();
        sm.toWaitingState();
    }

    @Override
    public void onTick() {
        // Clock is stopped in this state; ignore any stale ticks safely.
    }

    @Override
    public void updateView() {
        sm.updateUIRuntime();
    }

    @Override
    public int getId() {
        return R.string.STOPPED;
    }
}