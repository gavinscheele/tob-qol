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
import net.runelite.client.ui.overlay.infobox.InfoBox;
import net.runelite.client.ui.overlay.infobox.InfoBoxPriority;
import org.apache.commons.lang3.StringUtils;

import java.awt.*;
import java.awt.image.BufferedImage;

import static com.tobqol.timetracking.RoomInfoUtil.formatTime;

/**
 * Infobox shown after Xarpus completes: displays the Verzik time needed to hit
 * the user's configured target completion time.
 */
public class VerzikTargetInfoBox extends InfoBox
{
    private final TheatreQOLConfig config;
    private final int neededTicks;
    private final String tooltip;

    public VerzikTargetInfoBox(
            BufferedImage image,
            TheatreQOLPlugin plugin,
            TheatreQOLConfig config,
            int neededTicks,
            String tooltip
    )
    {
        super(image, plugin);

        this.config = config;
        this.neededTicks = neededTicks;
        this.tooltip = tooltip;

        setPriority(InfoBoxPriority.HIGH);
    }

    @Override
    public String getName()
    {
        return "Verzik Target";
    }

    @Override
    public String getText()
    {
        if (neededTicks >= 0)
        {
            return StringUtils.substringBefore(formatTime(neededTicks), ".");
        }
        return "-" + StringUtils.substringBefore(formatTime(-neededTicks), ".");
    }

    @Override
    public Color getTextColor()
    {
        return neededTicks < 0 ? Color.RED : Color.GREEN;
    }

    @Override
    public String getTooltip()
    {
        return tooltip;
    }

    @Override
    public boolean render()
    {
        return config.displayVerzikTarget();
    }
}
