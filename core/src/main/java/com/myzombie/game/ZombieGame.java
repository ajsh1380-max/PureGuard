package com.myzombie.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class ZombieGame extends ApplicationAdapter {
    PerspectiveCamera camera;
    OrthographicCamera hudCam;
    ShapeRenderer shapes;
    SpriteBatch batch;
    BitmapFont font;

    Player player;
    Array<Zombie> zombies;
    WaveManager waveManager;
    WeaponManager weapons;
    HUD hud;
    Effects fx;
    SoundEngine sounds;
    GunView gunView;

    int leftPointer = -1;
    Vector2 leftOrigin = new Vector2();
    Vector2 leftDelta = new Vector2();
    int rightPointer = -1;
    Vector2 rightLast = new Vector2();
    int shootPointer = -1;

    float yaw = 0, pitch = 0;
    int w, h;

    @Override
    public void create() {
        w = Gdx.graphics.getWidth();
        h = Gdx.graphics.getHeight();

        camera = new PerspectiveCamera(75, w, h);
        camera.near = 0.1f; camera.far = 100f;
        hudCam = new OrthographicCamera();
        hudCam.setToOrtho(false, w, h);

        shapes = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(2f);

        player = new Player();
        zombies = new Array<>();
        waveManager = new WaveManager();
        weapons = new WeaponManager();
        hud = new HUD(w, h);
        fx = new Effects();
        sounds = new SoundEngine();
        gunView = new GunView();

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                int y = h - screenY;
                if (player.dead) { resetGame(); return true; }

                if (screenX > w - 260 && screenX < w - 40 && y > 40 && y < 220) {
                    shootPointer = pointer; return true;
                }
                if (screenX > w - 140 && screenX < w - 20 && y > h - 140 && y < h - 20) {
                    weapons.tryUpgrade(player, sounds); return true;
                }
                if (screenX > 20 && screenX < 240 && y > h - 130 && y < h - 20) {
                    weapons.nextWeapon(); return true;
                }
                if (screenX < w / 2) {
                    if (leftPointer == -1) {
                        leftPointer = pointer;
                        leftOrigin.set(screenX, y);
                        leftDelta.set(0, 0);
                    }
                    return true;
                }
                if (rightPointer == -1) {
                    rightPointer = pointer;
                    rightLast.set(screenX, y);
                }
                return true;
            }

            @Override
            public boolean touchDragged(int screenX, int screenY, int pointer) {
                int y = h - screenY;
                if (pointer == shootPointer) return true;
                if (pointer == leftPointer) {
                    leftDelta.set(screenX - leftOrigin.x, y - leftOrigin.y);
                    if (leftDelta.len() > 80) leftDelta.setLength(80);
                } else if (pointer == rightPointer) {
                    float dx = screenX - rightLast.x;
                    float dy = y - rightLast.y;
                    yaw += dx * 0.25f;
                    pitch = MathUtils.clamp(pitch + dy * 0.25f, -80f, 80f);
                    rightLast.set(screenX, y);
                }
                return true;
            }

            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                if (pointer == leftPointer) { leftPointer = -1; leftDelta.set(0, 0); }
                else if (pointer == rightPointer) rightPointer = -1;
                else if (pointer == shootPointer) shootPointer = -1;
                return true;
            }
        });
    }

    private void resetGame() {
        player = new Player();
        zombies.clear();
        waveManager = new WaveManager();
        weapons = new WeaponManager();
        yaw = 0; pitch = 0;
        fx = new Effects();
        leftPointer = -1; rightPointer = -1; shootPointer = -1;
        leftDelta.set(0, 0);
    }

    @Override
    public void render() {
        float delta = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);

        if (!player.dead) {
            updatePlayer(delta);
            updateCamera();
            updateZombies(delta);
            waveManager.update(delta, zombies, player);
            while (waveManager.spawnQueue.size > 0 && waveManager.spawnTimer <= 0) {
                zombies.add(waveManager.spawnQueue.removeIndex(0));
                waveManager.spawnTimer = 0.2f;
            }
            if (shootPointer >= 0) weapons.tryShoot(player, zombies, camera, fx, sounds);
            weapons.update(delta);
            weapons.checkUnlocks(player.xp);
            player.update(delta);
            fx.update(delta);
            gunView.update(delta, leftDelta.len() > 5);
        } else {
            updateCamera();
            fx.update(delta);
        }

        Gdx.gl.glClearColor(0.08f, 0.08f, 0.12f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);

        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeType.Filled);

        shapes.setColor(0.12f, 0.18f, 0.12f, 1);
        shapes.box(-50, -1, -50, 100, 1, 100);

        shapes.setColor(0.28f, 0.28f, 0.35f, 1);
        shapes.box(-50, 0, -50, 100, 4, 1);
        shapes.box(-50, 0, 49, 100, 4, 1);
        shapes.box(-50, 0, -50, 1, 4, 100);
        shapes.box(49, 0, -50, 1, 4, 100);

        fx.renderParticles(shapes);

        for (Zombie z : zombies) {
            if (z.dead) continue;
            renderZombie(z);
        }

        shapes.end();
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapes.setProjectionMatrix(hudCam.combined);
        shapes.begin(ShapeType.Filled);
        hud.renderShapes(shapes, player, weapons, waveManager, leftOrigin, leftDelta, leftPointer >= 0);
        gunView.render(shapes, w, h, weapons.getCurrent(), fx);
        shapes.end();

        batch.setProjectionMatrix(hudCam.combined);
        batch.begin();
        hud.renderText(batch, font, player, weapons, waveManager);
        if (fx.hitMarker > 0) {
            font.getData().setScale(3f);
            font.draw(batch, "X", w/2 - 15, h/2 + 15);
            font.getData().setScale(2f);
        }
        if (player.dead) {
            font.getData().setScale(3f);
            font.draw(batch, "GAME OVER", w/2 - 180, h/2 + 40);
            font.getData().setScale(2f);
            font.draw(batch, "Tap to restart", w/2 - 140, h/2 - 20);
        }
        batch.end();
    }

    private void renderZombie(Zombie z) {
        float fallY = z.dying ? Math.max(0.05f, 1 - z.deathAnim * 0.95f) : 1f;
        float legPhase = (float) Math.sin(z.walkAnim) * 22f;
        float armPhase = (float) Math.sin(z.walkAnim) * 28f;

        float r, g, b;
        if (z.type == 0)      { r = 0.55f; g = 0.42f; b = 0.34f; }
        else if (z.type == 1) { r = 0.75f; g = 0.55f; b = 0.20f; }
        else                  { r = 0.42f; g = 0.18f; b = 0.42f; }

        float px = z.pos.x, py = z.pos.y, pz = z.pos.z;
        float legH = 0.85f * fallY;
        float torsoH = 0.75f * fallY;
        float hipY = py + legH;
        float shoulderY = hipY + torsoH - 0.15f * fallY;
        float headBase = hipY + torsoH;

        shapes.identity();
        shapes.translate(px - 0.14f, hipY, pz);
        shapes.rotate(1, 0, 0, legPhase);
        shapes.translate(0, -legH / 2f, 0);
        shapes.setColor(r * 0.82f, g * 0.82f, b * 0.82f, 1);
        cyl(0.16f, legH, 0.20f);

        shapes.identity();
        shapes.translate(px + 0.14f, hipY, pz);
        shapes.rotate(1, 0, 0, -legPhase);
        shapes.translate(0, -legH / 2f, 0);
        cyl(0.16f, legH, 0.20f);

        shapes.identity();
        shapes.translate(px, hipY - 0.05f * fallY, pz);
        shapes.setColor(r * 0.9f, g * 0.9f, b * 0.9f, 1);
        cyl(0.48f, 0.20f * fallY, 0.32f);

        shapes.identity();
        shapes.translate(px, hipY + torsoH / 2f, pz);
        shapes.setColor(r, g, b, 1);
        cyl(0.50f, torsoH, 0.34f);

        shapes.identity();
        shapes.translate(px, shoulderY + 0.05f * fallY, pz);
        cyl(0.62f, 0.18f * fallY, 0.40f);

        shapes.identity();
        shapes.translate(px, headBase + 0.18f * fallY, pz);
        shapes.setColor(r * 1.08f, g * 1.08f, b * 1.08f, 1);
        cyl(0.32f, 0.30f * fallY, 0.32f);

        shapes.identity();
        shapes.translate(px, headBase + 0.33f * fallY + 0.05f * fallY, pz);
        cyl((0.32f) * 0.8f, 0.10f * fallY, (0.32f) * 0.8f);

        shapes.identity();
        shapes.translate(px - 0.32f, shoulderY, pz);
        shapes.rotate(1, 0, 0, -armPhase);
        shapes.translate(0, -0.30f * fallY, 0);
        shapes.setColor(r * 0.88f, g * 0.88f, b * 0.88f, 1);
        cyl(0.14f, 0.60f * fallY, 0.14f);

        shapes.identity();
        shapes.translate(px + 0.32f, shoulderY, pz);
        shapes.rotate(1, 0, 0, armPhase);
        shapes.translate(0, -0.30f * fallY, 0);
        cyl(0.14f, 0.60f * fallY, 0.14f);

        if (fallY > 0.5f) {
            shapes.setColor(1, 0.12f, 0.12f, 1);
            shapes.identity();
            shapes.translate(px - 0.08f, headBase + 0.18f * fallY, pz - 0.16f * fallY);
            cyl(0.06f, 0.04f, 0.04f);
            shapes.identity();
            shapes.translate(px + 0.05f, headBase + 0.18f * fallY, pz - 0.16f * fallY);
            cyl(0.06f, 0.04f, 0.04f);
        }

        shapes.identity();
    }

    // ShapeRenderer has no 3D cylinder: draw a centered box (blocky style) at the current transform
    private void cyl(float width, float height, float depth) {
        shapes.box(-width / 2f, -height / 2f, depth / 2f, width, height, depth);
    }

    private void updatePlayer(float delta) {
        if (leftDelta.len() > 5) {
            Vector2 dir = new Vector2(leftDelta.x, leftDelta.y).nor();
            float speed = 6f * delta;
            float fwdX = MathUtils.sinDeg(yaw);
            float fwdZ = -MathUtils.cosDeg(yaw);
            float rightX = MathUtils.cosDeg(yaw);
            float rightZ = MathUtils.sinDeg(yaw);
            player.position.x += (fwdX * dir.y + rightX * dir.x) * speed;
            player.position.z += (fwdZ * dir.y + rightZ * dir.x) * speed;
        }
        player.position.x = MathUtils.clamp(player.position.x, -48, 48);
        player.position.z = MathUtils.clamp(player.position.z, -48, 48);
    }

    private void updateCamera() {
        float sx = fx.getShakeX();
        float sy = fx.getShakeY();
        camera.position.set(player.position.x + sx, player.position.y + 1.6f + sy, player.position.z);
        float cosPitch = MathUtils.cosDeg(pitch);
        float sinPitch = MathUtils.sinDeg(pitch);
        camera.direction.set(
            MathUtils.sinDeg(yaw) * cosPitch,
            sinPitch,
            -MathUtils.cosDeg(yaw) * cosPitch
        ).nor();
        camera.up.set(0, 1, 0);
        camera.update();
    }

    private void updateZombies(float delta) {
        for (int i = zombies.size - 1; i >= 0; i--) {
            Zombie z = zombies.get(i);
            z.update(delta, player.position, player, sounds);
            if (z.dead) {
                player.addXP(z.xpValue);
                zombies.removeIndex(i);
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        w = width; h = height;
        camera.viewportWidth = w; camera.viewportHeight = h; camera.update();
        hudCam.setToOrtho(false, w, h);
        hud = new HUD(w, h);
    }

    @Override
    public void dispose() {
        shapes.dispose();
        batch.dispose();
        font.dispose();
        sounds.dispose();
    }
}
