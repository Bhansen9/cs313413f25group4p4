package edu.luc.etl.cs313.android.simplestopwatch.model.time;

import static edu.luc.etl.cs313.android.simplestopwatch.common.Constants.*;

/**
 * Default in-memory implementation of {@link TimeModel}.
 * Tracks both the remaining countdown seconds (clamped to {@code [0, MAX_TIMER_SECONDS]})
 * and the idle seconds elapsed during time entry in {@code WaitingState}.
 */
public class DefaultTimeModel implements TimeModel {

    private int remainingTime = 0;

    private int idleTime = 0;

    @Override
    public void resetRuntime() {
        remainingTime = 0;
    }

    @Override
    public void resetIdletime() { idleTime = 0; }

    @Override
    public void incRuntime() {
        // Clamp at MAX_TIMER_SECONDS (99) so the two-digit display never overflows.
        remainingTime = Math.min(remainingTime + SEC_PER_TICK, MAX_TIMER_SECONDS);
    }

    @Override
    public void incIdletime() { idleTime += SEC_PER_TICK; }

    @Override
    public void decRuntime() {
        // Clamp at 0 to guarantee remaining time never becomes negative.
        remainingTime = Math.max(remainingTime - SEC_PER_TICK, 0);
    }

    @Override
    public int getRuntime() {
        return remainingTime;
    }

    @Override
    public int getIdletime() { return idleTime; }
}