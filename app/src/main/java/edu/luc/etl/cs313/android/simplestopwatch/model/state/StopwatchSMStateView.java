package edu.luc.etl.cs313.android.simplestopwatch.model.state;

/**
 * The restricted view states have of their surrounding state machine.
 * This is a client-specific interface in Peter Coad's terminology.
 *
 * @author laufer
 */
interface StopwatchSMStateView {

    // transitions
    void toRunningState();
    void toStoppedState();
    void toWaitingState();
    void toAlarmingState();

    // actions
    void actionInit();
    void actionReset();
    void actionStart();
    void actionStop();
    void actionInc();
    void actionUpdateView();
    void actionDec();
    void actionResetIdle();
    void actionIncIdle();
    void actionBeep();
    void actionRestartClock();

    // state-dependent UI updates
    void updateUIRuntime();

    // guards
    boolean isTimeAtMax();
    boolean isTimeZero();
    boolean isIdleTimeout();
}
