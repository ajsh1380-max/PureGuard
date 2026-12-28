package com.myzombie.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;

public class SoundEngine {
    public Sound gunshot1, gunshot2, zombieGroan, hit, playerHurt, reload, upgrade;

    public SoundEngine() {
        gunshot1 = createNoise(22050, 0.12f, 40f, 0.7f, 0.75f);
        gunshot2 = createNoise(22050, 0.15f, 35f, 0.6f, 0.65f);
        zombieGroan = createGroan(22050, 0.7f, 90f, 0.35f);
        hit = createNoise(22050, 0.08f, 80f, 0.5f, 0.9f);
        playerHurt = createNoise(22050, 0.25f, 25f, 0.6f, 0.3f);
        reload = createNoise(22050, 0.18f, 45f, 0.4f, 0.4f);
        upgrade = createTone(22050, 0.25f, 440f, 880f, 0.5f);
    }

    public void playGunshot() {
        if (Math.random() < 0.5f) gunshot1.play(0.7f);
        else gunshot2.play(0.7f);
    }
    public void playZombieGroan() { zombieGroan.play(0.35f, 0.7f + (float)Math.random()*0.5f, 0f); }
    public void playHit() { hit.play(0.55f); }
    public void playPlayerHurt() { playerHurt.play(0.7f); }
    public void playReload() { reload.play(0.5f); }
    public void playUpgrade() { upgrade.play(0.6f); }

    private Sound createNoise(int sr, float dur, float decay, float amp, float smooth) {
        int len = (int)(sr * dur);
        short[] s = new short[len];
        float last = 0;
        for (int i = 0; i < len; i++) {
            float t = (float)i / sr;
            float env = (float)Math.exp(-t * decay);
            float noise = (float)Math.random() * 2 - 1;
            last = last * (1 - smooth) + noise * smooth;
            s[i] = (short)(last * env * amp * 32000);
        }
        return toSound(s, sr);
    }

    private Sound createGroan(int sr, float dur, float freq, float amp) {
        int len = (int)(sr * dur);
        short[] s = new short[len];
        for (int i = 0; i < len; i++) {
            float t = (float)i / sr;
            float env = (float)Math.sin(t / dur * Math.PI);
            float vib = (float)Math.sin(2 * Math.PI * 5 * t) * 15;
            float carrier = (float)Math.sin(2 * Math.PI * (freq + vib) * t);
            float noise = (float)Math.random() * 2 - 1;
            s[i] = (short)((carrier * 0.7f + noise * 0.3f) * env * amp * 32000);
        }
        return toSound(s, sr);
    }

    private Sound createTone(int sr, float dur, float f1, float f2, float amp) {
        int len = (int)(sr * dur);
        short[] s = new short[len];
        for (int i = 0; i < len; i++) {
            float t = (float)i / sr;
            float env = (float)Math.exp(-t * 5);
            float f = f1 + (f2 - f1) * (t / dur);
            s[i] = (short)(Math.sin(2 * Math.PI * f * t) * env * amp * 32000);
        }
        return toSound(s, sr);
    }

    private int soundIndex = 0;

    private Sound toSound(short[] samples, int sr) {
        // File is kept (and overwritten next launch): on Android the sound loads
        // asynchronously, so deleting it right away would leave the sound silent.
        FileHandle fh = Gdx.files.local("snd_" + (soundIndex++) + ".wav");
        writeWav(fh, samples, sr);
        return Gdx.audio.newSound(fh);
    }

    private void writeWav(FileHandle fh, short[] samples, int sr) {
        int ds = samples.length * 2;
        byte[] h = new byte[44];
        h[0]='R'; h[1]='I'; h[2]='F'; h[3]='F';
        wi(h, 4, 36 + ds);
        h[8]='W'; h[9]='A'; h[10]='V'; h[11]='E';
        h[12]='f'; h[13]='m'; h[14]='t'; h[15]=' ';
        wi(h, 16, 16);
        ws(h, 20, (short)1);
        ws(h, 22, (short)1);
        wi(h, 24, sr);
        wi(h, 28, sr * 2);
        ws(h, 32, (short)2);
        ws(h, 34, (short)16);
        h[36]='d'; h[37]='a'; h[38]='t'; h[39]='a';
        wi(h, 40, ds);

        byte[] full = new byte[44 + ds];
        System.arraycopy(h, 0, full, 0, 44);
        for (int i = 0; i < samples.length; i++) {
            full[44 + i*2] = (byte)(samples[i] & 0xFF);
            full[44 + i*2 + 1] = (byte)((samples[i] >> 8) & 0xFF);
        }
        fh.writeBytes(full, false);
    }

    private void wi(byte[] b, int o, int v) {
        b[o]=(byte)(v&0xFF); b[o+1]=(byte)((v>>8)&0xFF);
        b[o+2]=(byte)((v>>16)&0xFF); b[o+3]=(byte)((v>>24)&0xFF);
    }
    private void ws(byte[] b, int o, short v) {
        b[o]=(byte)(v&0xFF); b[o+1]=(byte)((v>>8)&0xFF);
    }

    public void dispose() {
        gunshot1.dispose(); gunshot2.dispose(); zombieGroan.dispose();
        hit.dispose(); playerHurt.dispose(); reload.dispose(); upgrade.dispose();
    }
}
