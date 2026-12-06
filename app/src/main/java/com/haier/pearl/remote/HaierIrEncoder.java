package com.haier.pearl.remote;

/**
 * Full-state Haier IR packet encoder at 38,000 Hz supporting AC176 (22 bytes),
 * YRW02 (14 bytes), and AC160 (20 bytes) protocols.
 *
 * Outputs alternating mark/space durations in microseconds suitable for
 * android.hardware.ConsumerIrManager.transmit(CARRIER_FREQ_HZ, int[]).
 */
public final class HaierIrEncoder {

    public static final int CARRIER_FREQ_HZ = 38000;

    // Protocol frame sizes
    public static final int LENGTH_YRW02 = 14;
    public static final int LENGTH_AC160 = 20;
    public static final int LENGTH_AC176 = 22;

    // Header / Footer / Bit timings in microseconds
    private static final int HDR_MARK_1 = 3000;
    private static final int HDR_SPACE_1 = 3000;
    private static final int HDR_MARK_2 = 3000;
    private static final int HDR_SPACE_2 = 4300;

    private static final int BIT_MARK = 520;
    private static final int ONE_SPACE = 1650;
    private static final int ZERO_SPACE = 650;

    private static final int FOOTER_MARK = 520;
    private static final int FOOTER_SPACE = 10000;

    private HaierIrEncoder() {
    }

    /**
     * Builds the raw Haier IR byte frame for the given state and pressed button ID.
     */
    public static byte[] buildPacket(HaierState state, int buttonId) {
        int length;
        if (state.protocol == HaierState.PROTOCOL_YRW02) {
            length = LENGTH_YRW02;
        } else if (state.protocol == HaierState.PROTOCOL_AC160) {
            length = LENGTH_AC160;
        } else {
            length = LENGTH_AC176;
        }

        byte[] frame = new byte[length];

        int clampedTemp = state.tempC;
        if (clampedTemp < HaierState.MIN_TEMP_C) {
            clampedTemp = HaierState.MIN_TEMP_C;
        } else if (clampedTemp > HaierState.MAX_TEMP_C) {
            clampedTemp = HaierState.MAX_TEMP_C;
        }

        int swingVCode = state.getProtocolSwingVCode() & 0x0F;
        int swingHCode = state.getProtocolSwingHCode() & 0x07;
        int timerMode = (state.offTimerHours > 0) ? 1 : 0;
        int offTimer = state.offTimerHours & 0x1F;
        int fanCode = state.getProtocolFanCode() & 0x07;
        int modeCode = state.getProtocolModeCode() & 0x07;

        // Base 14-byte frame layout (shared by AC176, YRW02, AC160)
        frame[0] = (byte) 0xA6;
        frame[1] = (byte) (((clampedTemp - 16) << 4) | swingVCode);
        frame[2] = (byte) (swingHCode << 5);
        frame[3] = (byte) ((timerMode << 5) | (state.healthClean ? 0x02 : 0x00));
        frame[4] = (byte) (state.power ? 0x40 : 0x00);
        frame[5] = (byte) ((fanCode << 5) | offTimer);
        frame[6] = (byte) state.getProtocolBoostByte();
        frame[7] = (byte) (modeCode << 5);
        frame[8] = (byte) (state.sleep ? 0x80 : 0x00);
        frame[9] = 0x00;
        frame[10] = 0x00;
        frame[11] = 0x00;
        frame[12] = (byte) (buttonId & 0xFF);
        frame[13] = computeChecksum(frame, 0, 12);

        // Extended section for AC176 (22 bytes) and AC160 (20 bytes)
        if (state.protocol == HaierState.PROTOCOL_AC176) {
            frame[14] = (byte) 0xB7;
            frame[15] = (byte) ((state.healthClean ? 0x40 : 0x00) | (state.ledOff ? 0x10 : 0x00));
            // Bytes 16..20 remain 0x00
            frame[21] = computeChecksum(frame, 14, 20);
        } else if (state.protocol == HaierState.PROTOCOL_AC160) {
            frame[14] = (byte) 0xB5;
            frame[15] = (byte) ((state.healthClean ? 0x40 : 0x00) | (state.ledOff ? 0x10 : 0x00));
            // Bytes 16..18 remain 0x00
            frame[19] = computeChecksum(frame, 14, 18);
        }

        return frame;
    }

    /**
     * Converts a raw Haier byte frame into an alternating mark/space microsecond
     * pattern (MSB-first per byte) for ConsumerIrManager.transmit().
     */
    public static int[] encodeToPattern(byte[] frame) {
        int totalBits = frame.length * 8;
        int[] pattern = new int[4 + (totalBits * 2) + 2];
        int idx = 0;

        // Header: 3000, 3000, 3000, 4300
        pattern[idx++] = HDR_MARK_1;
        pattern[idx++] = HDR_SPACE_1;
        pattern[idx++] = HDR_MARK_2;
        pattern[idx++] = HDR_SPACE_2;

        // Data bits (MSB-first per byte)
        for (int b = 0; b < frame.length; b++) {
            int val = frame[b] & 0xFF;
            for (int bit = 7; bit >= 0; bit--) {
                pattern[idx++] = BIT_MARK;
                if (((val >> bit) & 1) != 0) {
                    pattern[idx++] = ONE_SPACE;
                } else {
                    pattern[idx++] = ZERO_SPACE;
                }
            }
        }

        // Footer: 520, 10000
        pattern[idx++] = FOOTER_MARK;
        pattern[idx] = FOOTER_SPACE;

        return pattern;
    }

    /**
     * Convenience helper to build and encode a complete IR pattern in one call.
     */
    public static int[] buildPattern(HaierState state, int buttonId) {
        return encodeToPattern(buildPacket(state, buttonId));
    }

    private static byte computeChecksum(byte[] data, int fromInclusive, int toInclusive) {
        int sum = 0;
        for (int i = fromInclusive; i <= toInclusive; i++) {
            sum += (data[i] & 0xFF);
        }
        return (byte) (sum & 0xFF);
    }
}
