package fi.trailer;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

/** A camera path for live shots: the spectating player is placed on every frame, not on every tick. */
final class Fly {
    final List<double[]> keys = new ArrayList<>();
    private long start;

    void start() {
        start = System.nanoTime();
    }

    double last() {
        return keys.get(keys.size() - 1)[0];
    }

    /** @return whether the path has ended */
    boolean frame(Minecraft mc) {
        double t = start == 0 ? 0 : (System.nanoTime() - start) / 1e6;
        double[] at = at(Math.min(t, last()));
        mc.f_91074_.m_20334_(0, 0, 0);
        mc.f_91074_.m_19890_(at[1], at[2], at[3], (float) at[4], (float) at[5]);
        return t >= last();
    }

    private double[] at(double t) {
        int i = 0;
        while (i < keys.size() - 2 && t > keys.get(i + 1)[0]) {
            i++;
        }
        double[] b = keys.get(i);
        double[] c = keys.get(Math.min(i + 1, keys.size() - 1));
        double[] a = keys.get(Math.max(i - 1, 0));
        double[] d = keys.get(Math.min(i + 2, keys.size() - 1));
        double span = c[0] - b[0];
        double u = span <= 0 ? 1 : (t - b[0]) / span;
        double[] out = new double[6];
        for (int k = 1; k < 6; k++) {
            double mb = c[0] == a[0] ? 0 : (c[k] - a[k]) / (c[0] - a[0]) * span;
            double mc = d[0] == b[0] ? 0 : (d[k] - b[k]) / (d[0] - b[0]) * span;
            // the camera eases in and out at the ends
            if (i == 0) {
                mb = 0;
            }
            if (i >= keys.size() - 2) {
                mc = 0;
            }
            double u2 = u * u;
            double u3 = u2 * u;
            out[k] = (2 * u3 - 3 * u2 + 1) * b[k] + (u3 - 2 * u2 + u) * mb + (-2 * u3 + 3 * u2) * c[k] + (u3 - u2) * mc;
        }
        return out;
    }
}
