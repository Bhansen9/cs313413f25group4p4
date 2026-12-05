# COMP 313 Project 4 Report — Group 4

## Group Development Journey

We built our Android timer by extending the Loyola `stopwatch-android-java` repository while preserving its Model-View-Adapter (MVA) architecture, package layout, and dependency-inversion boundaries. Rather than rewriting the app from scratch, we divided the work incrementally in our shared GitHub repository (`cs313413f25group4p4`) and coordinated over email and Microsoft Teams.

First, Ben created the repository, reformatted the display to a two-digit seconds readout (`%02d`), removed the second button so the UI uses one multi-function button, and implemented initial increment behavior. Next, Meg worked on a dedicated feature branch (`rework-states`) and opened Pull Request #1 to replace the stopwatch lap states with four timer states (`StoppedState`, `WaitingState`, `RunningState`, `AlarmingState`), extend `TimeModel` with `decRuntime()` and `idleTime` tracking, and add JUnit 5 state-machine scenario tests. After merging PR #1, Ben implemented lifecycle-safe audio playback in `StopwatchAdapter.onBeep()` using Android's `ToneGenerator` and added our extended state machine diagram (`doc/state_machine_model.png`). Finally, Nova authored this report, added Javadoc and inline design comments across our abstractions, and expanded unit and Robolectric activity tests covering decrement, idle-time, state transitions, and cancel behavior.

A central design decision was keeping `StopwatchAdapter` thin: audio playback stays inside the Activity via `StopwatchModelListener.onBeep()`, while timing rules and guards live in injected model components without static state.

## Extended State Machine Model vs. Actual Code

Our extended state machine model (`doc/state_machine_model.png`) and code share the same four states and behavior: starting at zero, incrementing up to 99, beeping once and starting after a 3-second idle timeout or at 99, counting down once per second, and alarming continuously at zero until canceled.

Implementing the model revealed four concrete differences:
- **State naming:** The diagram labels the input state `Incrementing`, while the code uses `WaitingState` to reflect waiting for another press or the 3-second timeout.
- **Timeout mechanics:** The diagram abstracts `reset 3-sec timer`, whereas `WaitingState` uses a single 1-second `ClockModel` plus an `idleTime` counter in `DefaultTimeModel`, calling `actionRestartClock()` on every press so three full seconds elapse after the latest click.
- **Guard timing:** The diagram places `[time == 99]` on a `Tick` arrow and `Tick [time == 0]` on `Running -> Alarming`. In code, `WaitingState.onStartStop()` checks `isTimeAtMax()` immediately on the 99th press, and `RunningState.onTick()` decrements before checking `isTimeZero()` so the alarm triggers promptly at `00`.
- **Alarm audio:** Instead of continuous audio, `AlarmingState` keeps the 1-second clock running and triggers a 200 ms `ToneGenerator` beep each tick.

Modeling first proved much more effective than coding first: agreeing on states and guards upfront simplified task division and caught edge cases early. With working code in hand, we would update the diagram to rename `Incrementing` to `Waiting`, move `[time == 99]` onto `Button Pressed`, and show per-tick beeping in `Alarming`.