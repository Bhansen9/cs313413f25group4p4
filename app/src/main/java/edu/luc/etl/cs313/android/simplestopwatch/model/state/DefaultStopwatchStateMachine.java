package edu.luc.etl.cs313.android.simplestopwatch.model.state;

import edu.luc.etl.cs313.android.simplestopwatch.common.StopwatchModelListener;
import edu.luc.etl.cs313.android.simplestopwatch.model.clock.ClockModel;
import edu.luc.etl.cs313.android.simplestopwatch.model.time.TimeModel;

import static edu.luc.etl.cs313.android.simplestopwatch.common.Constants.*;

/**
 * State-pattern implementation of the countdown timer's dynamic behavior.
 * Receives {@link TimeModel} and {@link ClockModel} via constructor dependency injection
 * (no static mutable state) and coordinates transitions among {@link StoppedState},
 * {@link WaitingState}, {@link RunningState}, and {@link AlarmingState}.
 *
 * @author laufer
 */
public class DefaultStopwatchStateMachine implements StopwatchStateMachine {

    /**
     * Constructs the state machine with its injected passive time model and active clock model.
     *
     * @param timeModel  tracks remaining seconds and idle-timeout seconds
     * @param clockModel emits periodic 1-second tick events
     */
    public DefaultStopwatchStateMachine(final TimeModel timeModel, final ClockModel clockModel) {
        this.timeModel = timeModel;
        this.clockModel = clockModel;
    }

    private final TimeModel timeModel;

    private final ClockModel clockModel;

    /**
     * The current behavioral state in the State design pattern.
     */
    private StopwatchState state;

    protected void setState(final StopwatchState state) {
        this.state = state;
        listener.onStateUpdate(state.getId());
    }

    private StopwatchModelListener listener;

    @Override
    public void setModelListener(final StopwatchModelListener listener) {
        this.listener = listener;
    }

    // Forward input events to the current state.
    // Synchronized because onStartStop() arrives on the Android UI thread while
    // onTick() arrives asynchronously from the background java.util.Timer thread.
    @Override public synchronized void onStartStop() { state.onStartStop(); }
    @Override public synchronized void onTick()      { state.onTick(); }

    @Override public void updateUIRuntime() { listener.onTimeUpdate(timeModel.getRuntime()); }

    // Reusable state instances wired to this state machine via StopwatchSMStateView.
    private final StopwatchState STOPPED     = new StoppedState(this);
    private final StopwatchState RUNNING     = new RunningState(this);
    private final StopwatchState WAITING = new WaitingState(this);
    private final StopwatchState ALARMING = new AlarmingState(this);

    // transitions
    @Override public void toRunningState()    { setState(RUNNING); }
    @Override public void toStoppedState()    { setState(STOPPED); }
    @Override public void toWaitingState() { setState(WAITING); }
    @Override public void toAlarmingState() { setState(ALARMING); }

    // actions
    @Override public void actionInit()       { clockModel.stop(); toStoppedState(); actionReset(); }
    @Override public void actionReset()      { timeModel.resetRuntime(); actionUpdateView(); }
    @Override public void actionStart()      { clockModel.start(); }
    @Override public void actionStop()       { clockModel.stop(); }
    @Override public void actionInc()        { timeModel.incRuntime(); actionUpdateView(); }
    @Override public void actionUpdateView() { state.updateView(); }
    @Override public void actionDec() { timeModel.decRuntime(); actionUpdateView(); }
    @Override public void actionBeep() { listener.onBeep(); }
    @Override public void actionRestartClock() { clockModel.stop(); clockModel.start(); }
    @Override public void actionResetIdle() {timeModel.resetIdletime(); actionUpdateView();}
    @Override public void actionIncIdle() {timeModel.incIdletime(); actionUpdateView();}

    // Time-dependent guards evaluated against the injected TimeModel.
    @Override public boolean isTimeAtMax() { return timeModel.getRuntime() >= MAX_TIMER_SECONDS; }
    @Override public boolean isTimeZero() { return timeModel.getRuntime() == 0; }
    @Override public boolean isIdleTimeout() { return timeModel.getIdletime() >= IDLE_TIMEOUT_SECONDS; }

}