package com.myzombie.game;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;

public class WaveManager {
    public int currentWave = 0;
    public Array<Zombie> spawnQueue = new Array<>();
    public float spawnTimer = 0;
    public boolean waveActive = false;
    public float interWaveTimer = 1f;

    public void update(float delta, Array<Zombie> zombies, Player player) {
        if (!waveActive) {
            if (zombies.size == 0 && spawnQueue.size == 0) {
                interWaveTimer -= delta;
                if (interWaveTimer <= 0) startNextWave(player);
            }
        } else {
            if (zombies.size == 0 && spawnQueue.size == 0) waveActive = false;
        }
        if (spawnTimer > 0) spawnTimer -= delta;
    }

    public void startNextWave(Player player) {
        currentWave++;
        int count = (int) Math.floor(0.24 * currentWave * currentWave + 12 * currentWave + 6);
        float hpMult = currentWave <= 9 ? 1f : 1f + (currentWave - 9) * 0.1f;

        for (int i = 0; i < count; i++) {
            float angle = MathUtils.random(0, MathUtils.PI2);
            float radius = MathUtils.random(15, 25);
            Vector3 pos = new Vector3(
                MathUtils.clamp(player.position.x + MathUtils.cos(angle) * radius, -47f, 47f),
                0,
                MathUtils.clamp(player.position.z + MathUtils.sin(angle) * radius, -47f, 47f)
            );
            int type = 0;
            if (currentWave >= 3 && MathUtils.random() < 0.2f) type = 1;
            if (currentWave >= 6 && MathUtils.random() < 0.15f) type = 2;
            float hp = 100 * hpMult;
            float speed = 2f + currentWave * 0.05f;
            if (type == 1) speed *= 1.7f;
            spawnQueue.add(new Zombie(pos, hp, speed, 50, type));
        }
        waveActive = true;
        interWaveTimer = 3f;
    }
}
