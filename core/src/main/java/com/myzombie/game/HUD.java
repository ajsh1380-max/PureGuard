package com.myzombie.game;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

public class HUD {
    int w, h;

    public HUD(int w, int h) { this.w = w; this.h = h; }

    public void renderShapes(ShapeRenderer s, Player player, WeaponManager weapons, WaveManager wm,
                             Vector2 leftOrigin, Vector2 leftDelta, boolean joystick) {
        if (joystick) {
            s.setColor(1, 1, 1, 0.3f); s.circle(leftOrigin.x, leftOrigin.y, 80, 24);
            s.setColor(1, 1, 1, 0.6f); s.circle(leftOrigin.x + leftDelta.x, leftOrigin.y + leftDelta.y, 30, 16);
        }
        s.setColor(1, 0.3f, 0.3f, 0.8f); s.rect(w - 260, 40, 220, 180);
        s.setColor(0.3f, 0.4f, 1, 0.8f); s.rect(20, h - 130, 220, 110);
        s.setColor(0.3f, 0.9f, 0.3f, 0.8f); s.rect(w - 140, h - 140, 120, 120);

        s.setColor(1, 1, 1, 0.9f);
        s.rect(w/2 - 2, h/2 - 22, 4, 12);
        s.rect(w/2 - 2, h/2 + 10, 4, 12);
        s.rect(w/2 - 22, h/2 - 2, 12, 4);
        s.rect(w/2 + 10, h/2 - 2, 12, 4);

        s.setColor(0.2f, 0.2f, 0.2f, 0.9f); s.rect(20, h - 180, 250, 30);
        s.setColor(0.8f, 0.2f, 0.2f, 1); s.rect(20, h - 180, 250 * (player.hp / player.maxHp), 30);

        s.setColor(0.2f, 0.2f, 0.2f, 0.9f); s.rect(w/2 - 200, h - 50, 400, 22);
        int nextXP = -1;
        for (Weapon wp : weapons.all) {
            if (!weapons.unlocked.contains(wp, true) && wp.xpToUnlock > 0) {
                if (nextXP == -1 || wp.xpToUnlock < nextXP) nextXP = wp.xpToUnlock;
            }
        }
        if (nextXP > 0) {
            float prog = Math.min(1f, (float) player.xp / nextXP);
            s.setColor(0.3f, 0.8f, 1, 1); s.rect(w/2 - 200, h - 50, 400 * prog, 22);
        }

        Weapon cur = weapons.getCurrent();
        for (int i = 0; i < cur.magSize; i++) {
            if (i < cur.currentAmmo) s.setColor(1, 0.9f, 0.3f, 1);
            else s.setColor(0.3f, 0.3f, 0.3f, 1);
            s.rect(w - 250 + (i % 15) * 14, 240 + (i / 15) * 20, 10, 15);
        }

        if (player.damageFlash > 0) {
            s.setColor(1, 0, 0, 0.4f * (player.damageFlash / 0.3f));
            s.rect(0, 0, w, h);
        }
    }

    public void renderText(SpriteBatch batch, BitmapFont font, Player player, WeaponManager weapons, WaveManager wm) {
        font.draw(batch, "Wave: " + wm.currentWave, w/2 - 60, h - 80);
        Weapon cur = weapons.getCurrent();
        font.draw(batch, cur.name + " Lv" + cur.level, w/2 - 100, h - 100);
        font.draw(batch, "XP: " + player.xp, 20, h - 200);
        font.draw(batch, "HP: " + (int) player.hp, 20, h - 230);
        font.draw(batch, "Lv" + cur.level + " -> " + (cur.level * 200) + "XP", w - 130, h - 60);
        font.draw(batch, "Tap to switch", 20, h - 145);
        font.draw(batch, "Tap to shoot", w - 240, 130);
    }
}
