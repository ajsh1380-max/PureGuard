package com.myzombie.game;

public class Weapon {
    public String name;
    public int damage;
    public float fireRate;
    public int magSize;
    public float reloadTime;
    public int xpToUnlock;
    public int level = 1;
    public int currentAmmo;
    public float reloadTimer = 0;
    public float fireTimer = 0;

    public int pellets = 1;
    public int pierce = 0;
    public float spread = 0;
    public float splashRadius = 0;
    public float splashDamage = 0;

    public Weapon(String name, int damage, float fireRate, int magSize, float reloadTime, int xpToUnlock) {
        this.name = name;
        this.damage = damage;
        this.fireRate = fireRate;
        this.magSize = magSize;
        this.reloadTime = reloadTime;
        this.xpToUnlock = xpToUnlock;
        this.currentAmmo = magSize;
    }

    public int getEffectiveDamage() {
        return (int) (damage * (1 + (level - 1) * 0.25f));
    }

    public void reload() {
        if (reloadTimer <= 0 && currentAmmo < magSize) reloadTimer = reloadTime;
    }

    public void update(float delta) {
        if (reloadTimer > 0) {
            reloadTimer -= delta;
            if (reloadTimer <= 0) { currentAmmo = magSize; reloadTimer = 0; }
        }
        if (fireTimer > 0) fireTimer -= delta;
    }

    public boolean canShoot() {
        return fireTimer <= 0 && currentAmmo > 0 && reloadTimer <= 0;
    }

    public boolean shoot() {
        if (!canShoot()) return false;
        fireTimer = 1f / fireRate;
        currentAmmo--;
        if (currentAmmo <= 0) reload();
        return true;
    }

    public Weapon setPellets(int p, float s) { this.pellets = p; this.spread = s; return this; }
    public Weapon setPierce(int p) { this.pierce = p; return this; }
    public Weapon setSplash(float radius, float dmg) { this.splashRadius = radius; this.splashDamage = dmg; return this; }
}
