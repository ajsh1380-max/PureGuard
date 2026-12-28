package com.myzombie.game;

import com.badlogic.gdx.math.Vector3;

public class Zombie {
    public Vector3 pos;
    public float hp, maxHp, speed;
    public float attackDamage = 10, attackCooldown = 1f, attackTimer = 0;
    public boolean dead = false, dying = false;
    public float deathAnim = 0, walkAnim = 0, groanTimer;
    public int xpValue, type;

    public Zombie(Vector3 pos, float hp, float speed, int xpValue, int type) {
        this.pos = pos.cpy();
        this.hp = hp; this.maxHp = hp;
        this.speed = speed;
        this.xpValue = xpValue;
        this.type = type;
        this.groanTimer = (float)Math.random() * 6 + 2;
        if (type == 2) { attackDamage = 25; this.hp *= 2; this.maxHp *= 2; }
    }

    public void update(float delta, Vector3 playerPos, Player player, SoundEngine sounds) {
        if (dying) {
            deathAnim += delta * 3;
            if (deathAnim >= 1) dead = true;
            return;
        }
        if (dead) return;

        Vector3 toPlayer = new Vector3(playerPos.x - pos.x, 0, playerPos.z - pos.z);
        float dist = toPlayer.len();
        if (dist > 1.5f) {
            toPlayer.nor().scl(speed * delta);
            pos.x += toPlayer.x;
            pos.z += toPlayer.z;
            walkAnim += delta * speed * 3;
        } else {
            attackTimer -= delta;
            if (attackTimer <= 0) {
                player.takeDamage(attackDamage);
                attackTimer = attackCooldown;
                if (sounds != null) sounds.playPlayerHurt();
            }
        }

        groanTimer -= delta;
        if (groanTimer <= 0) {
            if (sounds != null && Math.random() < 0.25f) sounds.playZombieGroan();
            groanTimer = (float)Math.random() * 9 + 4;
        }
    }

    public void takeDamage(int dmg) {
        hp -= dmg;
        if (hp <= 0 && !dying) { dying = true; deathAnim = 0; }
    }
}
