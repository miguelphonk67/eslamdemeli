package com.skysquid.utils.client;

import com.skysquid.utils.Net;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Duelo de espacios: cada pulsación empuja la barra del centro hacia tu lado. */
public class SpaceScreen extends DuelScreen {
    private final Net.SpaceStart info;
    private final long start = Util.getMillis();
    private float target = 0.5f, shown = 0.5f, pulse;
    private boolean spaceDown;

    public SpaceScreen(Net.SpaceStart info) {
        super(Component.literal("Duelo de espacios"));
        this.info = info;
    }

    public void bar(float mine) { target = mine; }

    private long elapsed() { return Util.getMillis() - start - info.countdownTicks() * 50L; }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // el auto-repetir de mantener pulsado no cuenta: hay que soltar y volver a pulsar
        if (keyCode == GLFW.GLFW_KEY_SPACE && !spaceDown && won == null && elapsed() >= 0) {
            spaceDown = true;
            pulse = 1f;
            Net.toServer(new Net.SpacePress());
        }
        return true;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_SPACE) spaceDown = false;
        return true;
    }

    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
        int cx = width / 2, cy = height * 2 / 3;
        shown += (target - shown) * 0.35f;
        pulse = Math.max(0, pulse - 0.12f);

        if (won != null) {
            ctx.drawCenteredString(font, won ? "§a§l¡GANASTE!" : "§c§lPERDISTE", cx, cy - 30, 0xFFFFFF);
        } else if (elapsed() < 0) {
            ctx.drawCenteredString(font, "§ePrepárate... " + (-elapsed() / 1000 + 1), cx, cy - 30, 0xFFFFFF);
        } else {
            ctx.pose().pushPose();
            ctx.pose().translate(cx, cy - 34, 0);
            float s = 1.6f + pulse * 0.5f;
            ctx.pose().scale(s, s, 1);
            ctx.drawCenteredString(font, "§f§l¡ESPACIO!", 0, 0, 0xFFFFFF);
            ctx.pose().popPose();
        }

        int w = 180, h = 14, x = cx - w / 2, y = cy;
        ctx.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFF101014);
        int split = x + Math.round(w * shown);
        ctx.fill(x, y, split, y + h, 0xFF50E070);          // tu lado
        ctx.fill(split, y, x + w, y + h, 0xFFE04050);      // el rival
        ctx.fill(split - 1, y - 4, split + 1, y + h + 4, 0xFFFFFFFF);
        ctx.drawString(font, "Tú", x, y + h + 6, 0xFFFFFF);
        ctx.drawString(font, info.rival(), x + w - font.width(info.rival()), y + h + 6, 0xFFFFFF);
    }
}
