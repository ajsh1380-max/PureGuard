package com.myzombie.game;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;

public class Effects {
    public static class Particle {
        public Vector3 pos = new Vector3();
        public Vector3 vel = new Vector3();
        public float life, maxLife, size, r, g, b;
    }

    public Array<Particle> particles = new Array<>();
    public float shakeAmount = 0, shakeTime = 0;
    public float muzzleFlash = 0, recoil = 0, hitMarker = 0;

    public void spawnBlood(Vector3 pos) {
        for (int i = 0; i < 8; i++) {
            Particle p = new Particle();
            p.pos.set(pos);
            p.vel.set((float)Math.random()*5-2.5f, (float)Math.random()*4+1, (float)Math.random()*5-2.5f);
            p.life = 0.7f; p.maxLife = 0.7f;
            p.size = 0.06f + (float)Math.random()*0.06f;
            p.r = 0.85f; p.g = 0.05f; p.b = 0.05f;
            particles.add(p);
        }
    }

    public void triggerShake(float amount) { shakeAmount = Math.max(shakeAmount, amount); shakeTime = 0.15f; }
    public void triggerMuzzleFlash() { muzzleFlash = 0.06f; }
    public void triggerRecoil() { recoil = 1f; }
    public void triggerHitMarker() { hitMarker = 0.15f; }

    public void update(float delta) {
        if (shakeTime > 0) { shakeTime -= delta; if (shakeTime <= 0) shakeAmount = 0; }
        if (muzzleFlash > 0) muzzleFlash -= delta;
        if (recoil > 0) recoil = Math.max(0, recoil - delta * 8);
        if (hitMarker > 0) hitMarker -= delta;

        for (int i = particles.size - 1; i >= 0; i--) {
            Particle p = particles.get(i);
            p.life -= delta;
            if (p.life <= 0) { particles.removeIndex(i); continue; }
            p.vel.y -= 12f * delta;
            p.pos.add(p.vel.x * delta, p.vel.y * delta, p.vel.z * delta);
            if (p.pos.y < 0) { p.pos.y = 0; p.vel.y *= -0.3f; p.vel.x *= 0.6f; p.vel.z *= 0.6f; }
        }
    }

    public void renderParticles(ShapeRenderer s) {
        for (Particle p : particles) {
            float a = p.life / p.maxLife;
            s.setColor(p.r, p.g, p.b, a);
            s.box(p.pos.x - p.size/2, p.pos.y, p.pos.z - p.size/2, p.size, p.size, p.size);
        }
    }

    public float getShakeX() { return shakeAmount > 0 ? (float)(Math.random()*2-1) * shakeAmount : 0; }
    public float getShakeY() { return shakeAmount > 0 ? (float)(Math.random()*2-1) * shakeAmount : 0; }
}
