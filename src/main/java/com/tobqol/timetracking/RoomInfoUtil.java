/*
 * Copyright (c) 2022, Damen <gh: damencs>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:

 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.

 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.

 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.tobqol.timetracking;

import com.tobqol.TheatreQOLConfig;
import com.tobqol.TheatreQOLPlugin;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.awt.image.BufferedImage;
import java.util.concurrent.TimeUnit;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RoomInfoUtil
{
    static final int TICK_LENGTH = 600;

    public static String formatTime(int current, int previous)
    {
        return " (" + formatTime(current - previous) + ")";
    }

    public static String formatTime(int ticks)
    {
        int millis = ticks * TICK_LENGTH;
        String hundredths = String.valueOf(millis % 1000).substring(0, 1);

        return String.format("%d:%02d.%s",
                TimeUnit.MILLISECONDS.toMinutes(millis) % TimeUnit.HOURS.toMinutes(1),
                TimeUnit.MILLISECONDS.toSeconds(millis) % TimeUnit.MINUTES.toSeconds(1),
                hundredths);
    }

    /**
     * Parse a user-entered pace string like "1:23", "1:23.4", or "83" into game ticks.
     * Returns 0 on null/empty/invalid input (treated as "no pace set").
     */
    public static int parsePaceTicks(String input)
    {
        if (input == null)
        {
            return 0;
        }

        String s = input.trim();
        if (s.isEmpty())
        {
            return 0;
        }

        try
        {
            double totalSeconds;
            int colonIdx = s.indexOf(':');
            if (colonIdx < 0)
            {
                totalSeconds = Double.parseDouble(s);
            }
            else
            {
                int minutes = Integer.parseInt(s.substring(0, colonIdx));
                double seconds = Double.parseDouble(s.substring(colonIdx + 1));
                totalSeconds = minutes * 60.0 + seconds;
            }

            if (totalSeconds <= 0)
            {
                return 0;
            }

            return (int) Math.round(totalSeconds * 1000.0 / TICK_LENGTH);
        }
        catch (NumberFormatException ignored)
        {
            return 0;
        }
    }

    /**
     * Format a signed tick delta as "+0:05" / "-0:12" for diffs against pace.
     */
    public static String formatDiffTime(int deltaTicks)
    {
        int absMillis = Math.abs(deltaTicks) * TICK_LENGTH;
        String sign = deltaTicks < 0 ? "-" : "+";

        return String.format("%s%d:%02d",
                sign,
                TimeUnit.MILLISECONDS.toMinutes(absMillis) % TimeUnit.HOURS.toMinutes(1),
                TimeUnit.MILLISECONDS.toSeconds(absMillis) % TimeUnit.MINUTES.toSeconds(1));
    }

    /**
     * Look up the user-configured pace (in ticks) for a given room name.
     * Room names come from the boss labels passed into the infoboxes ("Maiden", "Bloat", ...).
     */
    public static int paceTicksForRoom(TheatreQOLConfig config, String roomName)
    {
        if (roomName == null)
        {
            return 0;
        }

        switch (roomName)
        {
            case "Maiden": return parsePaceTicks(config.maidenPace());
            case "Bloat": return parsePaceTicks(config.bloatPace());
            case "Nylocas": return parsePaceTicks(config.nylocasPace());
            case "Sotetseg": return parsePaceTicks(config.sotetsegPace());
            case "Xarpus": return parsePaceTicks(config.xarpusPace());
            case "Verzik": return parsePaceTicks(config.verzikPace());
            default: return 0;
        }
    }

    public static RoomInfoBox createInfoBox(TheatreQOLPlugin plugin, TheatreQOLConfig config, BufferedImage image, String bossName, int roomTicks, String tooltip)
    {
        int paceTicks = paceTicksForRoom(config, bossName);
        return new RoomInfoBox(image, plugin, config, bossName, roomTicks, paceTicks, tooltip);
    }
}
