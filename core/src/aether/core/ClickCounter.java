package aether.core;

import java.util.ArrayDeque;

/** Clicks in the last second. The caller passes the time, which keeps it testable. */
public final class ClickCounter {
    private final ArrayDeque<Long> times = new ArrayDeque<>();

    public void click(long nowMillis) {
        times.add(nowMillis);
        trim(nowMillis);
    }

    public int cps(long nowMillis) {
        trim(nowMillis);
        return times.size();
    }

    private void trim(long now) {
        while (!times.isEmpty() && now - times.peekFirst() >= 1000) times.removeFirst();
    }
}
