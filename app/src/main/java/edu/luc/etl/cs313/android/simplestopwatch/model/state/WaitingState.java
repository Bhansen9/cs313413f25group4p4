package edu.luc.etl.cs313.android.simplestopwatch.model.state;

import edu.luc.etl.cs313.android.simplestopwatch.R;

/** The user is entering time; starts running after 3 idle seconds or at 99. */
class WaitingState implements StopwatchState {

    public WaitingState(final StopwatchSMStateView sm) {
        this.sm = sm;
    }

    private final StopwatchSMStateView sm;

    @Override
    public void onStartStop() {
        sm.actionInc();
        sm.actionRestartClock();
        if (sm.isTimeAtMax()) { sm.actionBeep(); sm.toRunningState(); }
        else { sm.actionResetIdle(); }
    }

    @Override
    public void onTick() {
        sm.actionIncIdle();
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
