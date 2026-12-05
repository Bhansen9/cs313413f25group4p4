package edu.luc.etl.cs313.android.simplestopwatch.model.state;

import edu.luc.etl.cs313.android.simplestopwatch.R;

/**
 * Time-entry state (labeled {@code Incrementing} in the UML state diagram).
 * Each button press increments remaining time and restarts the 3-second idle window;
 * reaching {@code 99} or letting 3 idle seconds elapse emits one beep and transitions
 * to {@link RunningState}.
 */
class WaitingState implements StopwatchState {

    public WaitingState(final StopwatchSMStateView sm) {
        this.sm = sm;
    }

    private final StopwatchSMStateView sm;

    @Override
    public void onStartStop() {
        sm.actionInc();
        // Restarting the 1-second clock ensures both a full 3-second idle window after the
        // most recent click and a full 1-second interval before decrementing from 99 -> 98.
        sm.actionRestartClock();
        if (sm.isTimeAtMax()) { sm.actionBeep(); sm.toRunningState(); }
        else { sm.actionResetIdle(); }
    }

    @Override
    public void onTick() {
        sm.actionIncIdle();
        // After 3 idle ticks with no further presses, signal start and begin counting down.
        if (sm.isIdleTimeout()) { sm.actionBeep(); sm.toRunningState(); }
    }

    @Override
    public void updateView() {
        sm.updateUIRuntime();
    }

    @Override
    public int getId() {
        return R.string.WAITING;
    }
}