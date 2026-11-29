package edu.luc.etl.cs313.android.simplestopwatch.model.time;

import static edu.luc.etl.cs313.android.simplestopwatch.common.Constants.*;

/**
 * An implementation of the stopwatch data model.
 */
public class DefaultTimeModel implements TimeModel {

    private int remainingTime = 0;

    private int lapTime = -1;

    @Override
    public void resetRuntime() {
        remainingTime = 0;
    }

    @Override
    public void incRuntime() {
        remainingTime = Math.min(remainingTime + SEC_PER_TICK, MAX_TIMER_SECONDS);
    }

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
}
