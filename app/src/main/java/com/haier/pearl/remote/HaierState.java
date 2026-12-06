package com.haier.pearl.remote;

/**
 * Immutable-friendly mutable state container for a Haier Pearl Inverter AC unit.
 * Pure Java (no Android dependencies) so it can be unit-tested directly on the JVM.
 */
public final class HaierState {

    public static final int MIN_TEMP_C = 16;
    public static final int MAX_TEMP_C = 30;

    // Protocol indices
    public static final int PROTOCOL_AC176 = 0;
    public static final int PROTOCOL_YRW02 = 1;
    public static final int PROTOCOL_AC160 = 2;

    // Mode indices (UI cycle order: Cool / Heat / Dry / Fan / Auto)
    public static final int MODE_COOL = 0;
    public static final int MODE_HEAT = 1;
    public static final int MODE_DRY = 2;
    public static final int MODE_FAN = 3;
    public static final int MODE_AUTO = 4;

    // Fan indices (UI cycle order: Auto / Low / Med / High)
    public static final int FAN_AUTO = 0;
    public static final int FAN_LOW = 1;
    public static final int FAN_MED = 2;
    public static final int FAN_HIGH = 3;

    // Boost indices (UI cycle order: Normal / Turbo / Quiet)
    public static final int BOOST_NORMAL = 0;
    public static final int BOOST_TURBO = 1;
    public static final int BOOST_QUIET = 2;

    // Vertical Swing indices (UI cycle order: Auto / Top / Mid / Low / Off)
    public static final int SWING_V_AUTO = 0;
    public static final int SWING_V_TOP = 1;
    public static final int SWING_V_MID = 2;
    public static final int SWING_V_LOW = 3;
    public static final int SWING_V_OFF = 4;

    // Horizontal Swing indices (UI cycle order: Auto / Left / Mid / Right / Off)
    public static final int SWING_H_AUTO = 0;
    public static final int SWING_H_LEFT = 1;
    public static final int SWING_H_MID = 2;
    public static final int SWING_H_RIGHT = 3;
    public static final int SWING_H_OFF = 4;

    // Off Timer discrete options in hours
    public static final int[] OFF_TIMER_OPTIONS = {0, 1, 2, 3, 4, 6, 8};

    // Button IDs for Byte 12
    public static final int BTN_TEMP_UP = 0x00;
    public static final int BTN_TEMP_DOWN = 0x01;
    public static final int BTN_SWING_V = 0x02;
    public static final int BTN_SWING_H = 0x03;
    public static final int BTN_FAN = 0x04;
    public static final int BTN_POWER = 0x05;
    public static final int BTN_MODE = 0x06;
    public static final int BTN_HEALTH_CLEAN = 0x07;
    public static final int BTN_TURBO = 0x08;
    public static final int BTN_TIMER = 0x0A;
    public static final int BTN_SLEEP = 0x0B;
    public static final int BTN_LIGHT = 0x0D;

    public int protocol = PROTOCOL_AC176;
    public boolean power = false;
    public int tempC = 24;
    public int mode = MODE_COOL;
    public int fan = FAN_AUTO;
    public int boost = BOOST_NORMAL;
    public int swingV = SWING_V_OFF;
    public int swingH = SWING_H_OFF;
    public boolean sleep = false;
    public boolean healthClean = false;
    public int offTimerHours = 0;
    public boolean ledOff = false;

    public HaierState() {
    }

    public HaierState copy() {
        HaierState c = new HaierState();
        c.protocol = this.protocol;
        c.power = this.power;
        c.tempC = this.tempC;
        c.mode = this.mode;
        c.fan = this.fan;
        c.boost = this.boost;
        c.swingV = this.swingV;
        c.swingH = this.swingH;
        c.sleep = this.sleep;
        c.healthClean = this.healthClean;
        c.offTimerHours = this.offTimerHours;
        c.ledOff = this.ledOff;
        return c;
    }

    public int getProtocolModeCode() {
        switch (mode) {
            case MODE_AUTO:
                return 0;
            case MODE_COOL:
                return 1;
            case MODE_DRY:
                return 2;
            case MODE_HEAT:
                return 4;
            case MODE_FAN:
                return 6;
            default:
                return 1;
        }
    }

    public int getProtocolFanCode() {
        switch (fan) {
            case FAN_AUTO:
                return 5;
            case FAN_LOW:
                return 3;
            case FAN_MED:
                return 2;
            case FAN_HIGH:
                return 1;
            default:
                return 5;
        }
    }

    public int getProtocolSwingVCode() {
        switch (swingV) {
            case SWING_V_AUTO:
                return 0x0C;
            case SWING_V_TOP:
                return 0x01;
            case SWING_V_MID:
                return 0x02;
            case SWING_V_LOW:
                return 0x03;
            case SWING_V_OFF:
            default:
                return 0x00;
        }
    }

    public int getProtocolSwingHCode() {
        switch (swingH) {
            case SWING_H_AUTO:
                return 0x07;
            case SWING_H_LEFT:
                return 0x03;
            case SWING_H_RIGHT:
                return 0x05;
            case SWING_H_MID:
            case SWING_H_OFF:
            default:
                return 0x00;
        }
    }

    public int getProtocolBoostByte() {
        switch (boost) {
            case BOOST_TURBO:
                return 0x40;
            case BOOST_QUIET:
                return 0x80;
            case BOOST_NORMAL:
            default:
                return 0x00;
        }
    }

    public String getProtocolName() {
        switch (protocol) {
            case PROTOCOL_YRW02:
                return "YRW02";
            case PROTOCOL_AC160:
                return "AC160";
            case PROTOCOL_AC176:
            default:
                return "AC176";
        }
    }

    public String getModeLabel() {
        switch (mode) {
            case MODE_COOL:
                return "COOL";
            case MODE_HEAT:
                return "HEAT";
            case MODE_DRY:
                return "DRY";
            case MODE_FAN:
                return "FAN";
            case MODE_AUTO:
                return "AUTO";
            default:
                return "COOL";
        }
    }

    public String getFanLabel() {
        switch (fan) {
            case FAN_AUTO:
                return "AUTO";
            case FAN_LOW:
                return "LOW";
            case FAN_MED:
                return "MED";
            case FAN_HIGH:
                return "HIGH";
            default:
                return "AUTO";
        }
    }

    public String getBoostLabel() {
        switch (boost) {
            case BOOST_TURBO:
                return "TURBO";
            case BOOST_QUIET:
                return "QUIET";
            case BOOST_NORMAL:
            default:
                return "NORMAL";
        }
    }

    public String getSwingVLabel() {
        switch (swingV) {
            case SWING_V_AUTO:
                return "AUTO";
            case SWING_V_TOP:
                return "TOP";
            case SWING_V_MID:
                return "MID";
            case SWING_V_LOW:
                return "LOW";
            case SWING_V_OFF:
            default:
                return "OFF";
        }
    }

    public String getSwingHLabel() {
        switch (swingH) {
            case SWING_H_AUTO:
                return "AUTO";
            case SWING_H_LEFT:
                return "LEFT";
            case SWING_H_MID:
                return "MID";
            case SWING_H_RIGHT:
                return "RIGHT";
            case SWING_H_OFF:
            default:
                return "OFF";
        }
    }

    public void cycleProtocol() {
        protocol = (protocol + 1) % 3;
    }

    public void cycleMode() {
        mode = (mode + 1) % 5;
    }

    public void cycleFan() {
        fan = (fan + 1) % 4;
    }

    public void cycleBoost() {
        boost = (boost + 1) % 3;
    }

    public void cycleSwingV() {
        swingV = (swingV + 1) % 5;
    }

    public void cycleSwingH() {
        swingH = (swingH + 1) % 5;
    }

    public void cycleOffTimer() {
        for (int i = 0; i < OFF_TIMER_OPTIONS.length; i++) {
            if (OFF_TIMER_OPTIONS[i] == offTimerHours) {
                offTimerHours = OFF_TIMER_OPTIONS[(i + 1) % OFF_TIMER_OPTIONS.length];
                return;
            }
        }
        offTimerHours = OFF_TIMER_OPTIONS[0];
    }

    public boolean incrementTemp() {
        if (tempC < MAX_TEMP_C) {
            tempC++;
            return true;
        }
        return false;
    }

    public boolean decrementTemp() {
        if (tempC > MIN_TEMP_C) {
            tempC--;
            return true;
        }
        return false;
    }
}
