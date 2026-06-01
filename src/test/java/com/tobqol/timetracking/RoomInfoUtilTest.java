package com.tobqol.timetracking;

import org.junit.Test;

import static com.tobqol.timetracking.RoomInfoUtil.formatDiffTime;
import static com.tobqol.timetracking.RoomInfoUtil.parsePaceTicks;
import static org.junit.Assert.assertEquals;

public class RoomInfoUtilTest
{
    // --- parsePaceTicks ---

    @Test
    public void parsePaceTicks_nullReturnsZero()
    {
        assertEquals(0, parsePaceTicks(null));
    }

    @Test
    public void parsePaceTicks_emptyReturnsZero()
    {
        assertEquals(0, parsePaceTicks(""));
        assertEquals(0, parsePaceTicks("   "));
    }

    @Test
    public void parsePaceTicks_invalidReturnsZero()
    {
        assertEquals(0, parsePaceTicks("abc"));
        assertEquals(0, parsePaceTicks("1:zz"));
        assertEquals(0, parsePaceTicks(":"));
    }

    @Test
    public void parsePaceTicks_negativeOrZeroReturnsZero()
    {
        assertEquals(0, parsePaceTicks("0"));
        assertEquals(0, parsePaceTicks("0:00"));
        assertEquals(0, parsePaceTicks("-1:00"));
    }

    @Test
    public void parsePaceTicks_mmSsBasic()
    {
        // 1:30 = 90s = 150 ticks (1 tick = 0.6s)
        assertEquals(150, parsePaceTicks("1:30"));
        // 0:30 = 30s = 50 ticks
        assertEquals(50, parsePaceTicks("0:30"));
        // 12:00 = 720s = 1200 ticks
        assertEquals(1200, parsePaceTicks("12:00"));
    }

    @Test
    public void parsePaceTicks_mmSsWithFractional()
    {
        // 0:30.6 = 30.6s = 51 ticks exactly
        assertEquals(51, parsePaceTicks("0:30.6"));
        // 1:30.0 = same as 1:30
        assertEquals(150, parsePaceTicks("1:30.0"));
    }

    @Test
    public void parsePaceTicks_secondsOnly()
    {
        // "90" means 90s = 150 ticks
        assertEquals(150, parsePaceTicks("90"));
        // "30" means 30s = 50 ticks
        assertEquals(50, parsePaceTicks("30"));
    }

    @Test
    public void parsePaceTicks_trimsWhitespace()
    {
        assertEquals(150, parsePaceTicks("  1:30  "));
    }

    @Test
    public void parsePaceTicks_roundsHalf()
    {
        // 0.3s -> 0.5 ticks -> rounds to 1
        assertEquals(1, parsePaceTicks("0:00.3"));
        // 0.2s -> 0.333 ticks -> rounds to 0... but we treat 0 as "no pace",
        // and our impl returns 0 when totalSeconds > 0 but rounds to 0 ticks.
        assertEquals(0, parsePaceTicks("0:00.2"));
    }

    // --- formatDiffTime ---

    @Test
    public void formatDiffTime_zeroIsPositiveSigned()
    {
        assertEquals("+0:00", formatDiffTime(0));
    }

    @Test
    public void formatDiffTime_positiveAhead()
    {
        // 10 ticks = 6s
        assertEquals("+0:06", formatDiffTime(10));
        // 100 ticks = 60s = 1:00
        assertEquals("+1:00", formatDiffTime(100));
        // 150 ticks = 90s = 1:30
        assertEquals("+1:30", formatDiffTime(150));
    }

    @Test
    public void formatDiffTime_negativeBehind()
    {
        assertEquals("-0:06", formatDiffTime(-10));
        assertEquals("-1:00", formatDiffTime(-100));
        assertEquals("-1:30", formatDiffTime(-150));
    }

    @Test
    public void formatDiffTime_largeValues()
    {
        // 1000 ticks = 600s = 10:00
        assertEquals("+10:00", formatDiffTime(1000));
        assertEquals("-10:00", formatDiffTime(-1000));
    }

    // --- parsePaceTicks <-> formatDiffTime symmetry ---

    @Test
    public void parseFormatRoundtrip()
    {
        // Parsed value, formatted as diff against 0, drops the sign as expected.
        int ticks = parsePaceTicks("2:30");
        assertEquals("+2:30", formatDiffTime(ticks));
    }
}
