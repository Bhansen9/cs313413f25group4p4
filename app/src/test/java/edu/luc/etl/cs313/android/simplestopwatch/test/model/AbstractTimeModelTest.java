package edu.luc.etl.cs313.android.simplestopwatch.test.model;

import static edu.luc.etl.cs313.android.simplestopwatch.common.Constants.IDLE_TIMEOUT_SECONDS;
import static edu.luc.etl.cs313.android.simplestopwatch.common.Constants.MAX_TIMER_SECONDS;
import static edu.luc.etl.cs313.android.simplestopwatch.common.Constants.SEC_PER_TICK;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import edu.luc.etl.cs313.android.simplestopwatch.model.time.TimeModel;

/**
 * Testcase superclass for the {@link TimeModel} abstraction.
 * Verifies remaining-time increment/decrement bounds, reset behavior, and idle-time tracking.
 *
 * @author laufer
 * @see <a href="http://xunitpatterns.com/Testcase%20Superclass.html">Testcase Superclass</a>
 */
public abstract class AbstractTimeModelTest {

    private TimeModel model;

    /**
     * Setter for dependency injection. Usually invoked by concrete testcase
     * subclass.
     *
     * @param model concrete {@link TimeModel} instance under test
     */
    protected void setModel(final TimeModel model) {
        this.model = model;
    }

    /**
     * Verifies that remaining time and idle time are initially 0.
     */
    @Test
    public void testPreconditions() {
        assertEquals(0, model.getRuntime());
        assertEquals(0, model.getIdletime());
    }

    /**
     * Verifies that runtime is incremented correctly by one tick.
     */
    @Test
    public void testIncrementRuntimeOne() {
        final var rt = model.getRuntime();
        model.incRuntime();
        assertEquals(rt + SEC_PER_TICK, model.getRuntime());
    }

    /**
     * Verifies that remaining time caps at 99 seconds.
     */
    @Test
    public void testIncrementRuntimeMany() {
        for (int i = 0; i < MAX_TIMER_SECONDS + 10; i++) {
            model.incRuntime();
        }
        assertEquals(MAX_TIMER_SECONDS, model.getRuntime());
    }

    /**
     * Verifies that runtime decrements by one tick per call.
     */
    @Test
    public void testDecrementRuntimeOne() {
        model.incRuntime();
        model.incRuntime();
        model.decRuntime();
        assertEquals(SEC_PER_TICK, model.getRuntime());
    }

    /**
     * Verifies that decrementing runtime never goes below 0.
     */
    @Test
    public void testDecrementRuntimeStopsAtZero() {
        model.decRuntime();
        assertEquals(0, model.getRuntime());
        model.incRuntime();
        for (int i = 0; i < 5; i++) {
            model.decRuntime();
        }
        assertEquals(0, model.getRuntime());
    }

    /**
     * Verifies that resetRuntime clears remaining time back to 0.
     */
    @Test
    public void testResetRuntime() {
        for (int i = 0; i < 5; i++) {
            model.incRuntime();
        }
        model.resetRuntime();
        assertEquals(0, model.getRuntime());
    }

    /**
     * Verifies that idle time increments per tick and resets cleanly to 0.
     */
    @Test
    public void testIdleTimeIncrementAndReset() {
        assertEquals(0, model.getIdletime());
        for (int i = 0; i < IDLE_TIMEOUT_SECONDS; i++) {
            model.incIdletime();
        }
        assertEquals(IDLE_TIMEOUT_SECONDS * SEC_PER_TICK, model.getIdletime());
        model.resetIdletime();
        assertEquals(0, model.getIdletime());
    }

}