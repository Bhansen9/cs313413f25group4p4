package edu.luc.etl.cs313.android.simplestopwatch.common;

/**
 * Shared timing constants used across the timer model, state machine, and tests.
 */
public enum Constants {

    ;

    /** Number of seconds represented by a single clock tick or button increment. */
    public static final int SEC_PER_TICK = 1;
    /** Number of seconds in one minute. */
    public static final int SEC_PER_MIN = 60;
    /** Number of seconds in one hour. */
    public static final int SEC_PER_HOUR = 3600;
    /** Upper bound for the two-digit timer display (99 seconds). */
    public static final int MAX_TIMER_SECONDS = 99;
    /** Idle duration in seconds before the timer automatically transitions from Waiting to Running. */
    public static final int IDLE_TIMEOUT_SECONDS = 3;

}