package dinboxfix;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * fix14: where exactly the stand-in channel goes on. The two channels stamp their pieces with clocks of their own
 * (Antena 1: SD 4.7 s ahead of HD; Eurosport: HD 8.4 s behind 4K), and how early a piece arrives says little: 4-5 s were
 * heard twice. Now the sound decides: the last seconds of the one are looked for in the newest pieces of the other (match),
 * and the first piece of the other starts at its picture key nearest to that moment (cut). Plain Java, no Android.
 */
final class Seam {
    static final int RATE = 4000;                       // sound is compared at 4 kHz mono

    /** Reads a transport stream as it passes by: the first AAC sound (as ADTS) and where the picture's keys are. */
    static final class Ts {
        private final byte[] pk = new byte[188]; private int have;
        private int pmt = -1, video = -1, audio = -1, codec;
        long v0 = -1, a0 = -1;                          // first picture / sound time (90 kHz)
        final ArrayList<Long> keys = new ArrayList<Long>();
        final ByteArrayOutputStream adts = new ByteArrayOutputStream();
        private boolean lost;
        void feed(byte[] b, int o, int n) {
            while (n > 0 && !lost) {
                if (have == 0 && b[o] != 0x47) { lost = true; return; }              // not a plain transport stream: nothing to compare
                int c = Math.min(n, 188 - have); System.arraycopy(b, o, pk, have, c); have += c; o += c; n -= c;
                if (have == 188) { have = 0; packet(pk, 0); }
            }
        }
        private void packet(byte[] p, int o) {
            int pid = pid(p, o), at = payload(p, o); boolean start = (p[o + 1] & 0x40) != 0;
            if (at < 0) return;
            if (pid == 0 && start && pmt < 0) { int q = at + 1 + (p[at] & 255) + 8; if (q + 4 <= o + 188) pmt = (p[q + 2] & 0x1f) << 8 | p[q + 3] & 255; }
            else if (pid == pmt && start && video < 0) {
                int q = at + 1 + (p[at] & 255), len = (p[q + 1] & 15) << 8 | p[q + 2] & 255, z = Math.min(q + 3 + len - 4, o + 188);
                for (int i = q + 12 + ((p[q + 10] & 15) << 8 | p[q + 11] & 255); i + 5 <= z; ) {
                    int t = p[i] & 255, id = (p[i + 1] & 0x1f) << 8 | p[i + 2] & 255;
                    if ((t == 0x1b || t == 0x24 || t == 2) && video < 0) { video = id; codec = t; }
                    if (t == 0x0f && audio < 0) audio = id;
                    i += 5 + ((p[i + 3] & 15) << 8 | p[i + 4] & 255);
                }
            } else if (pid == video && start) {
                long t = pts(p, at, o + 188);
                if (t >= 0 && v0 < 0) v0 = t;
                if (t >= 0 && key(p, at, o + 188, codec)) keys.add(t);
            } else if (pid == audio) {
                if (start) { long t = pts(p, at, o + 188); if (t >= 0 && a0 < 0) a0 = t; at += 9 + (p[at + 8] & 255); }
                if (a0 >= 0 && at < o + 188) adts.write(p, at, o + 188 - at);
            }
        }
        /** How long after the picture the sound starts, in ms (mostly a little before it: < 0). */
        long lead() { return a0 < 0 || v0 < 0 ? 0 : diff(a0, v0) / 90; }
        /** The keys, in seconds after the first picture. */
        double[] keyTimes() { double[] r = new double[keys.size()]; for (int i = 0; i < r.length; i++) r[i] = diff(keys.get(i), v0) / 90000.0; return r; }
    }
    private static int pid(byte[] p, int o) { return (p[o + 1] & 0x1f) << 8 | p[o + 2] & 255; }
    private static int payload(byte[] p, int o) {
        int c = p[o + 3] >> 4 & 3; if ((c & 1) == 0) return -1;
        int at = o + 4 + (c == 3 ? 1 + (p[o + 4] & 255) : 0); return at < o + 188 ? at : -1;
    }
    /** A picture that can be the first one: the provider doesn't flag it, but its decoder settings come right at its start. */
    private static boolean key(byte[] p, int at, int end, int codec) {
        for (int i = at + 9 + (p[at + 8] & 255); i + 3 < end; i++) if (p[i] == 0 && p[i + 1] == 0 && p[i + 2] == 1) {
            int b = p[i + 3] & 255;
            if (codec == 0x1b ? (b & 31) == 7 || (b & 31) == 5 : codec == 0x24 ? (b >> 1 & 63) >= 32 && (b >> 1 & 63) <= 34 || (b >> 1 & 63) >= 16 && (b >> 1 & 63) <= 21 : b == 0xb3) return true;
        }
        return false;
    }
    private static long pts(byte[] p, int i, int end) {
        if (i + 14 > end || p[i] != 0 || p[i + 1] != 0 || p[i + 2] != 1 || (p[i + 7] & 0x80) == 0) return -1;
        return (long) (p[i + 9] >> 1 & 7) << 30 | (p[i + 10] & 255) << 22 | (p[i + 11] & 254) << 14 | (p[i + 12] & 255) << 7 | (p[i + 13] & 255) >> 1;
    }
    private static long diff(long a, long b) { long d = (a - b) & 0x1ffffffffL; return d > 0x100000000L ? d - 0x200000000L : d; }

    /** The piece from its picture key at this second on (sound with it); null = that can't be done. */
    static byte[] cut(byte[] ts, double from) {
        Ts t = new Ts(); t.feed(ts, 0, ts.length);
        if (t.lost || t.v0 < 0 || t.video < 0 || ts.length % 188 != 0) return null;
        long at = -1; for (long k : t.keys) if (Math.abs(diff(k, t.v0) / 90000.0 - from) < 0.3) at = k;
        if (at < 0) return null;
        long lead = t.a0 < 0 ? 0 : Math.max(-45000, Math.min(0, diff(t.a0, t.v0)));     // the sound of a piece starts a little before its picture: the same here
        ByteArrayOutputStream o = new ByteArrayOutputStream(ts.length);
        java.util.HashSet<Integer> on = new java.util.HashSet<Integer>(); boolean pat = false, pmt = false;
        for (int i = 0; i < ts.length; i += 188) {
            int pid = pid(ts, i), p = payload(ts, i); boolean start = (ts[i + 1] & 0x40) != 0;
            if (pid == 0 || pid == t.pmt || pid == 0x11) { if (pid == 0 && !pat || pid == t.pmt && !pmt || on.contains(t.video)) o.write(ts, i, 188); if (pid == 0) pat = true; if (pid == t.pmt) pmt = true; continue; }
            if (!on.contains(pid) && start && p >= 0) { long q = pts(ts, p, i + 188); if (q >= 0 && (pid == t.video ? q == at : diff(q, at) >= lead)) on.add(pid); }
            if (on.contains(pid)) o.write(ts, i, 188);
        }
        return on.contains(t.video) ? o.toByteArray() : null;
    }

    /** Where x (RATE Hz) is found in y: { seconds from y's start, likeness 0..1, likeness of the next best place }. */
    static double[] match(float[] x, float[] y) {
        int n = x.length, m = y.length - n;
        if (n < RATE || m < 1) return new double[] { 0, 0, 0 };
        int size = 1; while (size < y.length + n) size <<= 1;
        double[] ar = new double[size], ai = new double[size]; double mx = 0, my = 0, ex = 0;
        for (float v : x) mx += v; mx /= n; for (float v : y) my += v; my /= y.length;
        for (int i = 0; i < n; i++) { double v = x[i] - mx; ex += v * v; ai[n - 1 - i] = v; }      // both in one transform: y real, x (backwards) imaginary
        double[] sum = new double[y.length + 1];
        for (int i = 0; i < y.length; i++) { double v = y[i] - my; ar[i] = v; sum[i + 1] = sum[i] + v * v; }
        fft(ar, ai, false);
        double[] cr = new double[size], ci = new double[size];
        for (int k = 0; k < size; k++) {
            int j = (size - k) & (size - 1);
            double yr = (ar[k] + ar[j]) / 2, yi = (ai[k] - ai[j]) / 2, xr = (ai[k] + ai[j]) / 2, xi = (ar[j] - ar[k]) / 2;
            cr[k] = yr * xr - yi * xi; ci[k] = yr * xi + yi * xr;
        }
        fft(cr, ci, true);
        double[] r = new double[m + 1]; int best = 0;
        for (int i = 0; i <= m; i++) { double e = (sum[i + n] - sum[i]) * ex; r[i] = e > 1e-9 ? cr[i + n - 1] / Math.sqrt(e) : 0; if (r[i] > r[best]) best = i; }
        double next = 0; for (int i = 0; i <= m; i++) if (Math.abs(i - best) > RATE / 5) next = Math.max(next, r[i]);
        return new double[] { best / (double) RATE, r[best], next };
    }
    static boolean sure(double[] m) { return m[1] > 0.45 && m[1] > 1.6 * m[2]; }

    private static void fft(double[] a, double[] b, boolean back) {
        int n = a.length;
        for (int i = 1, j = 0; i < n; i++) { int k = n >> 1; for (; (j & k) != 0; k >>= 1) j ^= k; j ^= k; if (i < j) { double t = a[i]; a[i] = a[j]; a[j] = t; t = b[i]; b[i] = b[j]; b[j] = t; } }
        double[] c = new double[n / 2], s = new double[n / 2];
        for (int i = 0; i < n / 2; i++) { double w = 2 * Math.PI * i / n * (back ? 1 : -1); c[i] = Math.cos(w); s[i] = Math.sin(w); }
        for (int len = 2; len <= n; len <<= 1) for (int h = len / 2, st = n / len, i = 0; i < n; i += len) for (int k = 0; k < h; k++) {
            int p = i + k, q = p + h; double wr = c[k * st], wi = s[k * st], xr = a[q] * wr - b[q] * wi, xi = a[q] * wi + b[q] * wr;
            a[q] = a[p] - xr; b[q] = b[p] - xi; a[p] += xr; b[p] += xi;
        }
        if (back) for (int i = 0; i < n; i++) { a[i] /= n; b[i] /= n; }
    }
    /** 16-bit sound of any rate as RATE Hz mono (mean of what falls into each step). */
    static final class Mono {
        private float[] o = new float[RATE * 40]; int n; private double sum; private int k; private long in;
        void add(java.nio.ShortBuffer b, int rate, int ch) {
            while (b.remaining() >= ch) {
                int v = 0; for (int i = 0; i < ch; i++) v += b.get();
                sum += v / (double) ch; k++; in++;
                if (in * RATE / rate > n) { if (n == o.length) o = Arrays.copyOf(o, n * 2); o[n++] = (float) (sum / k / 32768); sum = 0; k = 0; }
            }
        }
        float[] all() { return Arrays.copyOf(o, n); }
    }
}
