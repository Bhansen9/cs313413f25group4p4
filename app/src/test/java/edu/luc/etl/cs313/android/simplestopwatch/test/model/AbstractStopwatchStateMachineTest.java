package edu.luc.etl.cs313.android.simplestopwatch.test.model;

import static edu.luc.etl.cs313.android.simplestopwatch.common.Constants.SEC_PER_TICK;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static edu.luc.etl.cs313.android.simplestopwatch.common.Constants.MAX_TIMER_SECONDS;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.luc.etl.cs313.android.simplestopwatch.R;
import edu.luc.etl.cs313.android.simplestopwatch.common.StopwatchModelListener;
import edu.luc.etl.cs313.android.simplestopwatch.model.clock.ClockModel;
import edu.luc.etl.cs313.android.simplestopwatch.model.clock.TickListener;
import edu.luc.etl.cs313.android.simplestopwatch.model.state.StopwatchStateMachine;
import edu.luc.etl.cs313.android.simplestopwatch.model.time.TimeModel;

/**
 * Testcase superclass for the stopwatch state machine model. Unit-tests the state
 * machine in fast-forward mode by directly triggering successive tick events
 * without the presence of a pseudo-real-time clock. Uses a single unified mock
 * object for all dependencies of the state machine model.
 *
 * @author laufer
 * @see http://xunitpatterns.com/Testcase%20Superclass.html
 */
public abstract class AbstractStopwatchStateMachineTest {

    private StopwatchStateMachine model;

    private UnifiedMockDependency dependency;

    @BeforeEach
    public void setUp() throws Exception {
        dependency = new UnifiedMockDependency();
    }

    @AfterEach
    public void tearDown() {
        dependency = null;
    }

    /**
     * Setter for dependency injection. Usually invoked by concrete testcase
     * subclass.
     *
     * @param model
     */
    protected void setModel(final StopwatchStateMachine model) {
        this.model = model;
        if (model == null)
            return;
        this.model.setModelListener(dependency);
        this.model.actionInit();
    }

    protected UnifiedMockDependency getDependency() {
        return dependency;
    }

    /**
     * Verifies that we're initially in the stopped state (and told the listener
     * about it).
     */
    @Test
    public void testPreconditions() {
        assertEquals(R.string.STOPPED, dependency.getState());
    }

    /**
     * Verifies that button presses increment the timer without leaving the stopped state.
     */
    @Test
    public void testScenarioIncrement() {
        assertTimeEquals(0);
        assertFalse(dependency.isStarted());

        model.onStartStop();
        assertTimeEquals(1);
        model.onStartStop();
        assertTimeEquals(2);

        assertEquals(R.string.WAITING, dependency.getState());
        assertTrue(dependency.isStarted());
    }

    /**
     * Verifies that reaching 99 beeps once and starts the timer running.
     */
    @Test
    public void testScenarioMaxStartsRunning() {
        for (var i = 0; i < MAX_TIMER_SECONDS; i++) {
            model.onStartStop();
        }

        assertTimeEquals(MAX_TIMER_SECONDS);
        assertEquals(R.string.RUNNING, dependency.getState());
        assertTrue(dependency.isStarted());
        assertEquals(1, dependency.getBeepCount());
    }

    /**
     * Verifies that a button press, waiting 2 seconds results in no beeps, but waiting a full 3 seconds results in 1 beep.
     */
    @Test
    public void testScenarioTimeout() {
        model.onStartStop();
        onTickRepeat(2);
        assertEquals(R.string.WAITING, dependency.getState());
        assertEquals(0, dependency.getBeepCount());

        onTickRepeat(1);
        assertEquals(R.string.RUNNING, dependency.getState());
        assertEquals(1, dependency.getBeepCount());
    }

    /**
     * Verifies that a button press, waiting 2 seconds, another button press, waiting another 2 seconds results in staying in the waiting state.
     */
    @Test
    public void testScenarioPressResetsTimeout() {
        model.onStartStop();
        onTickRepeat(2);
        model.onStartStop();
        onTickRepeat(2);

        assertEquals(R.string.WAITING, dependency.getState());
    }

    /**
     * Verifies that pressing the button while running cancels the timer: back to Stopped with time 0 and the clock off.
     */
    @Test
    public void testScenarioCancel() {
        model.onStartStop();
        model.onStartStop();
        onTickRepeat(3);
        assertEquals(R.string.RUNNING, dependency.getState());
        assertTimeEquals(2);

        model.onStartStop();
        assertEquals(R.string.STOPPED, dependency.getState());
        assertTimeEquals(0);
        assertFalse(dependency.isStarted());
    }

    /**
     * Verifies that running time down to zero results in alarming; 5 more ticks result in 5 more beeps; Press results in Stopped state.
     */
    @Test
    public void testScenarioAlarm() {
        model.onStartStop();
        model.onStartStop();
        assertEquals(R.string.WAITING, dependency.getState());

        onTickRepeat(3);
        assertEquals(R.string.RUNNING, dependency.getState());
        assertEquals(1, dependency.getBeepCount());
        assertTimeEquals(2);

        onTickRepeat(2);
        assertEquals(R.string.ALARMING, dependency.getState());
        assertTimeEquals(0);
        assertEquals(2, dependency.getBeepCount());

        onTickRepeat(5);
        assertEquals(7, dependency.getBeepCount());

        model.onStartStop();
        assertEquals(R.string.STOPPED, dependency.getState());
        assertEquals(7, dependency.getBeepCount());
        assertFalse(dependency.isStarted());
        assertTimeEquals(0);
    }

    /**
     * Sends the given number of tick events to the model.
     *
     *  @param n the number of tick events
     */
    protected void onTickRepeat(final int n) {
        for (var i = 0; i < n; i++)
            model.onTick();
    }

    /**
     * Checks whether the model has invoked the expected time-keeping
     * methods on the mock object.
     */
    protected void assertTimeEquals(final int t) {
        assertEquals(t, dependency.getTime());
    }
}

/**
 * Manually implemented mock object that unifies the three dependencies of the
 * stopwatch state machine model. The three dependencies correspond to the three
 * interfaces this mock object implements.
 *
 * @author laufer
 */
class UnifiedMockDependency implements TimeModel, ClockModel, StopwatchModelListener {

    private int timeValue = -1, stateId = -1, beepCount = 0;

    private int runningTime = 0;

    private int idleTime = 0;

    private boolean started = false;

    public int getTime() {
        return timeValue;
    }

    public int getState() {
        return stateId;
    }

    public int getBeepCount() { return beepCount; }

    public boolean isStarted() {
        return started;
    }

    @Override
    public void onTimeUpdate(final int timeValue) {
        this.timeValue = timeValue;
    }

    @Override
    public void onStateUpdate(final int stateId) {
        this.stateId = stateId;
    }

    @Override
    public void setTickListener(TickListener listener) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void start() {
        started = true;
    }

    @Override
    public void stop() {
        started = false;
    }

    @Override
    public void resetRuntime() {
        runningTime = 0;
    }

    @Override
    public void incRuntime() {
        runningTime = Math.min(runningTime + 1, MAX_TIMER_SECONDS);
    }

    @Override
    public void decRuntime() { runningTime = Math.max(runningTime - 1, 0); }

    @Override
    public int getRuntime() {
        return runningTime;
    }

    @Override
    public int getIdletime() { return idleTime; }

    @Override
    public void resetIdletime() { idleTime = 0; }

    @Override
    public void incIdletime() { idleTime++; }

    @Override
    public void onBeep() { beepCount++; }
}
