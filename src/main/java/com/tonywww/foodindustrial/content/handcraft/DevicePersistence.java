package com.tonywww.foodindustrial.content.handcraft;

import com.tonywww.foodindustrial.core.data.DataReader;
import com.tonywww.foodindustrial.core.data.DataWriter;

/**
 * How a placed T0 device is saved and loaded: its contents, each unit's process ({@code Unit<n>}) and the fumigation
 * box's running time; the client gets the contents. A part of {@link T0DeviceBlockEntity}.
 */
final class DevicePersistence {
    private final T0DeviceBlockEntity device;

    DevicePersistence(T0DeviceBlockEntity device) {
        this.device = device;
    }

    void save(DataWriter out) {
        device.contents.save(out);
        for (int i = 0; i < device.units.length; i++) {
            device.units[i].save(out, "Unit" + i);
        }
        if (device.processing.fumigation > 0) {
            out.putInt("Fumigation", device.processing.fumigation);
        }
    }

    void load(DataReader in) {
        device.contents.load(in);
        for (int i = 0; i < device.units.length; i++) {
            device.units[i].load(in, "Unit" + i);
        }
        device.processing.fumigation = in.getInt("Fumigation", 0);
    }

    /** What the client gets: the contents only. */
    void saveSync(DataWriter out) {
        device.contents.save(out);
    }

    void loadSync(DataReader in) {
        device.contents.load(in);
    }
}
