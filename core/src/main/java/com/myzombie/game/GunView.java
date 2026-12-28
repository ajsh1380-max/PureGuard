package com.myzombie.game;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class GunView {
    public float swayX = 0, swayY = 0, bobPhase = 0;

    public void update(float delta, boolean moving) {
        if (moving) {
            bobPhase += delta * 6;
            swayX = (float)Math.sin(bobPhase * 1.3) * 6;
            swayY = (float)Math.abs(Math.sin(bobPhase)) * 8;
        } else {
            bobPhase += delta * 1.5f;
            swayX = (float)Math.sin(bobPhase) * 2;
            swayY = (float)Math.abs(Math.sin(bobPhase * 0.7)) * 2;
        }
    }

    public void render(ShapeRenderer s, int w, int h, Weapon wp, Effects fx) {
        float baseX = w * 0.65f;
        float baseY = 50;
        float recoil = fx.recoil * 40;
        float x = baseX + swayX;
        float y = baseY + swayY - recoil;

        switch (wp.name) {
            case "Pistol":   renderPistol(s, x, y, fx); break;
            case "SMG":      renderSMG(s, x, y, fx); break;
            case "Rifle":    renderRifle(s, x, y, fx); break;
            case "Shotgun":  renderShotgun(s, x, y, fx); break;
            case "Sniper":   renderSniper(s, x, y, fx); break;
            case "Minigun":  renderMinigun(s, x, y, fx); break;
            case "Ray Gun":  renderRayGun(s, x, y, fx); break;
            default:         renderPistol(s, x, y, fx); break;
        }
    }

    private void renderPistol(ShapeRenderer s, float x, float y, Effects fx) {
        s.setColor(0.2f, 0.2f, 0.22f, 1); s.rect(x + 20, y - 60, 45, 60);
        s.setColor(0.15f, 0.15f, 0.18f, 1); s.rect(x, y, 140, 55);
        s.setColor(0.08f, 0.08f, 0.1f, 1); s.rect(x + 140, y + 18, 90, 20);
        s.setColor(0.1f, 0.1f, 0.1f, 1); s.rect(x + 120, y + 55, 20, 8);
        muzzleFlash(s, x + 240, y + 28, fx);
    }

    private void renderSMG(ShapeRenderer s, float x, float y, Effects fx) {
        s.setColor(0.22f, 0.22f, 0.25f, 1); s.rect(x + 15, y - 70, 50, 70);
        s.setColor(0.18f, 0.18f, 0.2f, 1); s.rect(x, y, 200, 55);
        s.setColor(0.12f, 0.12f, 0.14f, 1); s.rect(x + 90, y - 90, 45, 90);
        s.setColor(0.05f, 0.05f, 0.06f, 1); s.rect(x + 200, y + 22, 110, 18);
        s.setColor(0.25f, 0.22f, 0.18f, 1); s.rect(x - 40, y + 5, 45, 45);
        muzzleFlash(s, x + 320, y + 30, fx);
    }

    private void renderRifle(ShapeRenderer s, float x, float y, Effects fx) {
        s.setColor(0.28f, 0.2f, 0.12f, 1); s.rect(x + 20, y - 55, 45, 55);
        s.setColor(0.2f, 0.18f, 0.15f, 1); s.rect(x, y, 250, 55);
        s.setColor(0.15f, 0.15f, 0.15f, 1); s.rect(x + 80, y - 60, 45, 60);
        s.setColor(0.08f, 0.06f, 0.05f, 1); s.rect(x + 250, y + 20, 180, 16);
        s.setColor(0.3f, 0.2f, 0.12f, 1); s.rect(x - 60, y + 2, 60, 50);
        s.setColor(0.1f, 0.1f, 0.1f, 1); s.rect(x + 120, y + 55, 100, 18);
        muzzleFlash(s, x + 440, y + 28, fx);
    }

    private void renderShotgun(ShapeRenderer s, float x, float y, Effects fx) {
        s.setColor(0.3f, 0.22f, 0.12f, 1); s.rect(x + 15, y - 60, 50, 60);
        s.setColor(0.18f, 0.14f, 0.1f, 1); s.rect(x, y, 220, 65);
        s.setColor(0.25f, 0.18f, 0.1f, 1); s.rect(x + 60, y - 45, 130, 45);
        s.setColor(0.05f, 0.05f, 0.05f, 1); s.rect(x + 220, y + 22, 180, 28);
        s.setColor(0.08f, 0.08f, 0.08f, 1); s.rect(x + 220, y + 5, 180, 16);
        s.setColor(0.35f, 0.22f, 0.12f, 1); s.rect(x - 70, y, 70, 55);
        muzzleFlash(s, x + 410, y + 36, fx);
    }

    private void renderSniper(ShapeRenderer s, float x, float y, Effects fx) {
        s.setColor(0.15f, 0.15f, 0.18f, 1); s.rect(x + 20, y - 55, 45, 55);
        s.setColor(0.14f, 0.14f, 0.16f, 1); s.rect(x, y, 280, 50);
        s.setColor(0.05f, 0.05f, 0.06f, 1); s.rect(x + 280, y + 22, 280, 14);
        s.setColor(0.08f, 0.08f, 0.1f, 1); s.rect(x + 80, y + 50, 180, 30);
        s.setColor(0.02f, 0.02f, 0.02f, 1); s.rect(x + 100, y + 55, 140, 20);
        s.setColor(0.1f, 0.1f, 0.1f, 1); s.rect(x + 240, y - 50, 5, 50);
        s.rect(x + 260, y - 50, 5, 50);
        s.setColor(0.1f, 0.12f, 0.1f, 1); s.rect(x - 70, y + 2, 70, 48);
        muzzleFlash(s, x + 570, y + 28, fx);
    }

    private void renderMinigun(ShapeRenderer s, float x, float y, Effects fx) {
        s.setColor(0.2f, 0.2f, 0.22f, 1); s.rect(x + 20, y - 60, 50, 60);
        s.setColor(0.12f, 0.12f, 0.14f, 1); s.rect(x, y, 240, 80);
        for (int i = 0; i < 5; i++) {
            s.setColor(0.05f + i * 0.02f, 0.05f, 0.06f, 1);
            s.rect(x + 240, y + 10 + i * 14, 200, 10);
        }
        s.setColor(0.22f, 0.18f, 0.1f, 1); s.rect(x + 60, y - 80, 140, 80);
        s.setColor(0.4f, 0.3f, 0.1f, 1); s.rect(x + 190, y - 80, 20, 80);
        muzzleFlash(s, x + 450, y + 45, fx);
    }

    private void renderRayGun(ShapeRenderer s, float x, float y, Effects fx) {
        s.setColor(0.3f, 0.3f, 0.35f, 1); s.rect(x + 20, y - 60, 45, 60);
        s.setColor(0.4f, 0.5f, 0.4f, 1); s.rect(x, y, 180, 65);
        s.setColor(0.2f, 0.8f, 0.3f, 1); s.rect(x + 80, y - 70, 60, 70);
        s.setColor(0.4f, 1f, 0.5f, 1); s.rect(x + 85, y - 65, 50, 60);
        s.setColor(0.3f, 0.7f, 0.4f, 1); s.rect(x + 180, y + 15, 140, 30);
        s.setColor(0.6f, 1f, 0.7f, 1); s.rect(x + 320, y + 8, 30, 44);
        s.setColor(0.35f, 0.55f, 0.4f, 1); s.rect(x + 180, y - 10, 130, 20);
        s.setColor(0.3f, 1f, 0.4f, 0.6f); s.circle(x + 335, y + 30, 30, 14);
        muzzleFlash(s, x + 340, y + 30, fx);
    }

    private void muzzleFlash(ShapeRenderer s, float mx, float my, Effects fx) {
        if (fx.muzzleFlash > 0) {
            float sz = fx.muzzleFlash / 0.06f * 70;
            s.setColor(1, 0.85f, 0.3f, 0.6f * (fx.muzzleFlash / 0.06f));
            s.circle(mx, my, sz, 14);
            s.setColor(1, 0.55f, 0.1f, 0.85f);
            s.circle(mx, my, sz * 0.55f, 12);
            s.setColor(1, 1, 0.9f, 1);
            s.circle(mx, my, sz * 0.25f, 10);
        }
    }
}
