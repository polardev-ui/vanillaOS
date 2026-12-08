package com.joshclark.vanillaos;
import android.content.Context;
import android.media.*;
import java.io.*;
import java.util.Random;

/** Procedurally synthesised UI sounds (no audio assets): glassy ticks, taps, sweeps and the startup chime. */
final class Sfx {
  static final int TICK = 0, SELECT = 1, BACK = 2, OPEN = 3, CLOSE = 4, BUMP = 5, CHIME = 6, SR = 22050;
  static SoundPool pool; static final int[] ids = new int[7]; static Context app;
  static synchronized void init(Context c) {
    if (pool != null) return; app = c.getApplicationContext();
    pool = new SoundPool.Builder().setMaxStreams(4).setAudioAttributes(new AudioAttributes.Builder()
      .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
    new Thread(() -> {
      float[][] spec = { // start Hz, end Hz, ms, amplitude, fifth mix, noise
        {2300, 1750, 26, .20f, .25f, .15f}, {1046, 990, 110, .26f, .5f, .05f}, {784, 560, 95, .22f, .3f, .04f},
        {520, 1100, 170, .16f, .35f, .02f}, {1100, 480, 150, .14f, .35f, .02f}, {150, 110, 70, .40f, .1f, 0}};
      for (int i = 0; i < spec.length; i++) ids[i] = load("s" + i, synth(spec[i]));
      ids[CHIME] = load("chime", chime());
    }).start();
  }
  static void play(int s) { play(s, 1f); }
  static void play(int s, float v) { if (pool == null || ids[s] == 0 || !Prefs.b(app, "sfx", true)) return; pool.play(ids[s], v, v, 1, 0, 1f); }
  static short[] synth(float[] p) {
    int n = (int) (SR * p[2] / 1000f); short[] o = new short[n]; double a = 0, b = 0; Random r = new Random(1);
    for (int i = 0; i < n; i++) {
      float t = i / (float) n, f = p[0] + (p[1] - p[0]) * t; a += 2 * Math.PI * f / SR; b += 3 * Math.PI * f / SR;
      double env = Math.min(1, i / (SR * .002)) * Math.pow(1 - t, 2.2), s = Math.sin(a) + p[4] * Math.sin(b) + p[5] * (r.nextFloat() * 2 - 1) * Math.pow(1 - t, 8);
      o[i] = (short) (Math.max(-1, Math.min(1, s * env * p[3])) * 32767);
    }
    return o;
  }
  static short[] chime() { // C major 9 arpeggio, glassy partials
    float[] notes = {523.25f, 659.25f, 783.99f, 987.77f, 1174.66f}; int n = (int) (SR * 2.6f); float[] mix = new float[n];
    for (int k = 0; k < notes.length; k++) { int st = (int) (SR * .11f * k);
      for (int i = st; i < n; i++) { float t = (i - st) / (float) SR; double env = Math.min(1, t / .012) * Math.exp(-t * 2.2);
        mix[i] += (float) ((Math.sin(2 * Math.PI * notes[k] * t) + .3 * Math.sin(4 * Math.PI * notes[k] * t)) * env * .11); } }
    short[] o = new short[n]; for (int i = 0; i < n; i++) o[i] = (short) (Math.max(-1, Math.min(1, mix[i])) * 32767); return o;
  }
  static int load(String name, short[] pcm) {
    try { File f = new File(app.getCacheDir(), "sfx_" + name + ".wav"); int d = pcm.length * 2; ByteArrayOutputStream b = new ByteArrayOutputStream(44 + d);
      b.write("RIFF".getBytes()); le(b, 36 + d, 4); b.write("WAVEfmt ".getBytes()); le(b, 16, 4); le(b, 1, 2); le(b, 1, 2); le(b, SR, 4); le(b, SR * 2, 4); le(b, 2, 2); le(b, 16, 2);
      b.write("data".getBytes()); le(b, d, 4); for (short s : pcm) le(b, s, 2);
      FileOutputStream o = new FileOutputStream(f); o.write(b.toByteArray()); o.close(); return pool.load(f.getPath(), 1);
    } catch (Exception e) { return 0; }
  }
  static void le(ByteArrayOutputStream b, int v, int n) { for (int i = 0; i < n; i++) b.write((v >> (8 * i)) & 255); }
}
