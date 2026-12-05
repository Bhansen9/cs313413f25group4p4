package edu.luc.etl.cs313.android.simplestopwatch.model.time;

/**
 * Passive data model for the timer's remaining countdown time and input idle time.
 * Holds state values without emitting events or depending on Android classes.
 *
 * @author laufer
 */
public interface TimeModel {
    /** Resets the remaining timer value to zero seconds. */
    void resetRuntime();

    /** Increments the remaining timer value by one tick, capped at {@code MAX_TIMER_SECONDS}. */
    void incRuntime();

    /**
     * Returns the current remaining timer value in seconds.
     *
     * @return remaining time in seconds
     */
    int getRuntime();

    /** Decrements the remaining timer value by one tick, floored at zero. */
    void decRuntime();

    /** Resets the idle-timeout counter to zero seconds. */
    void resetIdletime();

    /** Increments the idle-timeout counter by one tick while waiting for user input. */
    void incIdletime();

    /**
     * Returns the number of idle seconds elapsed since the most recent button press.
     *
     * @return elapsed idle time in seconds
     */
    int getIdletime();
}