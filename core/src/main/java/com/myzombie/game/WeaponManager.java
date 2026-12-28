package com.myzombie.game;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;

public class WeaponManager {
    public Array<Weapon> all = new Array<>();
    public Array<Weapon> unlocked = new Array<>();
    public int currentIndex = 0;

    public WeaponManager() {
        all.add(new Weapon("Pistol", 25, 3f, 12, 1.5f, 0));
        all.add(new Weapon("SMG", 15, 8f, 30, 2f, 500));
        all.add(new Weapon("Rifle", 60, 1.5f, 8, 2.5f, 1500));
        all.add(new Weapon("Shotgun", 40, 1f, 6, 2f, 3000).setPellets(3, 8f));
        all.add(new Weapon("Sniper", 200, 0.7f, 5, 3f, 6000).setPierce(2));
        all.add(new Weapon("Minigun", 12, 15f, 100, 4f, 10000));
        all.add(new Weapon("Ray Gun", 80, 2f, 10, 2.5f, 15000).setSplash(3f, 40));
        unlocked.add(all.get(0));
    }

    public Weapon getCurrent() { return unlocked.get(currentIndex); }

    public void nextWeapon() {
        if (unlocked.size > 1) currentIndex = (currentIndex + 1) % unlocked.size;
    }

    public void checkUnlocks(int totalXP) {
        for (Weapon w : all) {
            if (!unlocked.contains(w, true) && totalXP >= w.xpToUnlock) unlocked.add(w);
        }
    }

    public boolean tryUpgrade(Player player, SoundEngine sounds) {
        Weapon cur = getCurrent();
        int cost = cur.level * 200;
        if (player.xp >= cost && cur.level < 5) {
            player.xp -= cost;
            cur.level++;
            if (sounds != null) sounds.playUpgrade();
            return true;
        }
        return false;
    }

    public void update(float delta) {
        for (Weapon w : unlocked) w.update(delta);
    }

    public void tryShoot(Player player, Array<Zombie> zombies, Camera camera, Effects fx, SoundEngine sounds) {
        Weapon w = getCurrent();
        if (!w.shoot()) return;

        fx.triggerMuzzleFlash();
        fx.triggerRecoil();
        fx.triggerShake(w.name.equals("Sniper") ? 0.3f : w.name.equals("Shotgun") ? 0.25f : 0.12f);
        if (sounds != null) sounds.playGunshot();

        Vector3 origin = new Vector3(camera.position);
        for (int i = 0; i < w.pellets; i++) {
            Vector3 dir = new Vector3(camera.direction);
            if (w.spread > 0) {
                float rx = MathUtils.random(-w.spread, w.spread);
                float ry = MathUtils.random(-w.spread, w.spread);
                Vector3 right = dir.cpy().crs(Vector3.Y).nor();
                Vector3 up = right.cpy().crs(dir).nor();
                dir.add(right.scl(rx * 0.017f)).add(up.scl(ry * 0.017f)).nor();
            }
            fireRay(origin, dir, w, zombies, fx, sounds);
        }
    }

    private void fireRay(Vector3 origin, Vector3 dir, Weapon w,
                         Array<Zombie> zombies, Effects fx, SoundEngine sounds) {
        Array<Zombie> hits = new Array<>();
        Array<Float> distances = new Array<>();
        Array<Vector3> hitPositions = new Array<>();

        for (Zombie z : zombies) {
            if (z.dead || z.dying) continue;
            Vector3 zCenter = new Vector3(z.pos.x, z.pos.y + 0.9f, z.pos.z);
            Vector3 toZ = zCenter.cpy().sub(origin);
            float t = toZ.dot(dir);
            if (t < 0 || t > 100) continue;
            Vector3 closest = origin.cpy().add(dir.cpy().scl(t));
            float dist = closest.dst(zCenter);
            if (dist < 0.7f) {
                hits.add(z);
                distances.add(t);
                hitPositions.add(closest);
            }
        }

        for (int i = 0; i < distances.size - 1; i++) {
            for (int j = i + 1; j < distances.size; j++) {
                if (distances.get(j) < distances.get(i)) {
                    float tmpD = distances.get(i); distances.set(i, distances.get(j)); distances.set(j, tmpD);
                    Zombie tmpZ = hits.get(i); hits.set(i, hits.get(j)); hits.set(j, tmpZ);
                    Vector3 tmpP = hitPositions.get(i); hitPositions.set(i, hitPositions.get(j)); hitPositions.set(j, tmpP);
                }
            }
        }

        int maxHits = 1 + w.pierce;
        int dealt = 0;
        for (int i = 0; i < hits.size && dealt < maxHits; i++) {
            Zombie z = hits.get(i);
            z.takeDamage(w.getEffectiveDamage());
            fx.spawnBlood(hitPositions.get(i));
            dealt++;
        }

        if (dealt > 0) {
            fx.triggerHitMarker();
            if (sounds != null) sounds.playHit();
            if (w.splashRadius > 0) {
                Vector3 center = hitPositions.get(0);
                for (Zombie z : zombies) {
                    if (z.dead || z.dying) continue;
                    Vector3 zCenter = new Vector3(z.pos.x, z.pos.y + 0.9f, z.pos.z);
                    if (zCenter.dst(center) < w.splashRadius) {
                        z.takeDamage((int) w.splashDamage);
                    }
                }
                for (int i = 0; i < 4; i++) fx.spawnBlood(center);
            }
        }
    }
}
