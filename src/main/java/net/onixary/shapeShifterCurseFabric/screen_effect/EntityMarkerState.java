package net.onixary.shapeShifterCurseFabric.screen_effect;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static net.onixary.shapeShifterCurseFabric.additional_power.EntityMarkerAction.MAX_SLOT;

/** Each marker counts client world ticks from its own reveal, regardless of frame rate. */
final class EntityMarkerState {
    private final Timers global = new Timers();
    private final Map<UUID, Timers> targets = new HashMap<>();

    void show(int slot, int ticks) {
        global.start(1 << (slot - 1), ticks);
    }

    void showTarget(UUID target, int mask, int ticks) {
        targets.computeIfAbsent(target, id -> new Timers()).start(mask, ticks);
    }

    boolean active() {
        return global.mask != 0 || !targets.isEmpty();
    }

    int matches(UUID id, int paletteSlots) {
        Timers local = targets.get(id);
        return paletteSlots & (global.mask | (local == null ? 0 : local.mask));
    }

    void tick() {
        global.advance();
        targets.values().removeIf(Timers::advance);
    }

    void clear() {
        global.mask = 0;
        targets.clear();
    }

    private static final class Timers {
        private final int[] remaining = new int[MAX_SLOT];
        private int mask;

        void start(int slots, int ticks) {
            mask |= slots;
            for (int bits = slots; bits != 0; bits &= bits - 1) {
                remaining[Integer.numberOfTrailingZeros(bits)] = ticks;
            }
        }

        boolean advance() {
            for (int bits = mask; bits != 0; bits &= bits - 1) {
                int i = Integer.numberOfTrailingZeros(bits);
                if (--remaining[i] == 0) mask &= ~(1 << i);
            }
            return mask == 0;
        }
    }
}
