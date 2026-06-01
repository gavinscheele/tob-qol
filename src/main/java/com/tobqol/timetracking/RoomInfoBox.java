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
import com.tobqol.config.times.PaceDisplayType;
import net.runelite.client.ui.overlay.infobox.InfoBox;
import net.runelite.client.ui.overlay.infobox.InfoBoxPriority;
import org.apache.commons.lang3.StringUtils;

import java.awt.*;
import java.awt.image.BufferedImage;

import static com.tobqol.timetracking.RoomInfoUtil.formatDiffTime;
import static com.tobqol.timetracking.RoomInfoUtil.formatTime;

public class RoomInfoBox extends InfoBox
{
    private final TheatreQOLConfig config;
    private final String room;
    private final int roomTicks;
    private final int paceTicks;
    private final String baseTooltip;

    public RoomInfoBox(
            BufferedImage image,
            TheatreQOLPlugin plugin,
            TheatreQOLConfig config,
            String room,
            int roomTicks,
            int paceTicks,
            String tooltip
    )
    {
        super(image, plugin);

        this.config = config;
        this.room = room;
        this.roomTicks = roomTicks;
        this.paceTicks = paceTicks;
        this.baseTooltip = tooltip;

        setPriority(InfoBoxPriority.LOW);
    }

    @Override
    public String getName()
    {
        return room;
    }

    @Override
    public String getText()
    {
        String absolute = StringUtils.substringBefore(formatTime(roomTicks), ".");

        if (paceTicks <= 0)
        {
            return absolute;
        }

        PaceDisplayType mode = config.paceDisplayMode();
        int delta = roomTicks - paceTicks;

        switch (mode)
        {
            case DIFF:
                return formatDiffTime(delta);
            case BOTH:
                return absolute + " " + formatDiffTime(delta);
            case ABSOLUTE:
            default:
                return absolute;
        }
    }

    @Override
    public Color getTextColor()
    {
        if (paceTicks <= 0)
        {
            return Color.GREEN;
        }

        return roomTicks <= paceTicks ? Color.GREEN : Color.RED;
    }

    @Override
    public String getTooltip()
    {
        if (paceTicks <= 0)
        {
            return baseTooltip;
        }

        String paceLine = "Pace - " + formatTime(paceTicks)
                + " (" + formatDiffTime(roomTicks - paceTicks) + ")";

        if (baseTooltip == null || baseTooltip.isEmpty())
        {
            return paceLine;
        }

        return baseTooltip + "</br>" + paceLine;
    }

    @Override
    public boolean render()
    {
        return config.displayRoomTimes().isInfobox();
    }
}
