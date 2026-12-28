package com.myzombie.game;

import com.badlogic.gdx.math.Vector3;

public class Player {
    public Vector3 position = new Vector3(0, 0, 0);
    public float hp = 100;
    public float maxHp = 100;
    public int xp = 0;
    public float damageFlash = 0;
    public boolean dead = false;

    public void takeDamage(float dmg) {
        hp -= dmg;
        damageFlash = 0.3f;
        if (hp <= 0) { hp = 0; dead = true; }
    }

    public void addXP(int amount) { xp += amount; }

    public void update(float delta) {
        if (damageFlash > 0) damageFlash -= delta;
        if (hp < maxHp && damageFlash <= 0) {
            hp = Math.min(maxHp, hp + 5 * delta);
        }
    }
}
