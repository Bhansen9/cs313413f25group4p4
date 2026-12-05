package edu.luc.etl.cs313.android.simplestopwatch.model.state;

/**
 * Restricted client-specific view that concrete {@link StopwatchState} classes have
 * of their surrounding state machine (Interface Segregation Principle).
 * Exposes only transitions, model actions, UI updates, and guard predicates.
 *
 * @author laufer
 */
interface StopwatchSMStateView {

    // transitions
    /** Transitions the state machine to {@link RunningState}. */
    void toRunningState();
    /** Transitions the state machine to {@link StoppedState}. */
    void toStoppedState();
    /** Transitions the state machine to {@link WaitingState}. */
    void toWaitingState();
    /** Transitions the state machine to {@link AlarmingState}. */
    void toAlarmingState();

    // actions
    /** Stops the clock, resets time to zero, and enters {@link StoppedState}. */
    void actionInit();
    /** Resets remaining time to zero and refreshes the display. */
    void actionReset();
    /** Starts the 1-second periodic clock. */
    void actionStart();
    /** Stops the periodic clock. */
    void actionStop();
    /** Increments remaining time by one second (up to 99) and refreshes the display. */
    void actionInc();
    /** Delegates display refresh to the current state. */
    void actionUpdateView();
    /** Decrements remaining time by one second (down to 0) and refreshes the display. */
    void actionDec();
    /** Resets the 3-second idle counter to zero and refreshes the display. */
    void actionResetIdle();
    /** Increments the 3-second idle counter by one second and refreshes the display. */
    void actionIncIdle();
    /** Triggers an audible beep notification through the model listener. */
    void actionBeep();
    /** Restarts the 1-second clock so the next tick occurs a full second from now. */
    void actionRestartClock();

    // state-dependent UI updates
    /** Pushes the current remaining time to the UI listener. */
    void updateUIRuntime();

    // guards
    /** @return {@code true} if remaining time has reached {@code MAX_TIMER_SECONDS} (99) */
    boolean isTimeAtMax();
    /** @return {@code true} if remaining time has reached zero */
    boolean isTimeZero();
    /** @return {@code true} if elapsed idle time has reached {@code IDLE_TIMEOUT_SECONDS} (3) */
    boolean isIdleTimeout();
}