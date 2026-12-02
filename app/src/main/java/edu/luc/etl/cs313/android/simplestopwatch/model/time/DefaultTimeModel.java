package edu.luc.etl.cs313.android.simplestopwatch.model.time;

import static edu.luc.etl.cs313.android.simplestopwatch.common.Constants.*;

/**
 * An implementation of the timer data model.
 */
public class DefaultTimeModel implements TimeModel {

    private int remainingTime = 0;

    private int lapTime = -1;

    private int idleTime = 0;

    @Override
    public void resetRuntime() {
        remainingTime = 0;
    }

    @Override
    public void resetIdletime() { idleTime = 0; }

    @Override
    public void incRuntime() {
        remainingTime = Math.min(remainingTime + SEC_PER_TICK, MAX_TIMER_SECONDS);
    }

    @Override
    public void incIdletime() { idleTime += SEC_PER_TICK; }

    @Override
    public void decRuntime() { remainingTime = Math.max(remainingTime - SEC_PER_TICK, 0); }

    @Override
    public int getRuntime() {
        return remainingTime;
    }

    @Override
    public void setLaptime() {
        lapTime = remainingTime;
    }

    @Override
    public int getLaptime() {
        return lapTime;
    }

    @Override
    public int getIdletime() { return idleTime; }
}
