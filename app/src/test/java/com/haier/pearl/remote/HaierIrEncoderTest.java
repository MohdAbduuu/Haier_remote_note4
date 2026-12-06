package com.haier.pearl.remote;

/**
 * Pure-Java zero-dependency unit tests for HaierIrEncoder and HaierState.
 * Run via: ./gradlew test (or ./gradlew :app:runPureJavaTests)
 */
public final class HaierIrEncoderTest {

    private static int passed = 0;

    public static void main(String[] args) {
        testAc176Cool16PowerOnAutoFan();
        testAc176ExtendedFlagsAndChecksum();
        testYrw02Frame();
        testAc160Frame();
        testTempClampingAndSwingAndTimer();
        testTimingPatternMsbFirst();
        System.out.println("ALL " + passed + " HAIER IR ENCODER TESTS PASSED.");
    }

    private static void testAc176Cool16PowerOnAutoFan() {
        HaierState s = new HaierState();
        s.protocol = HaierState.PROTOCOL_AC176;
        s.power = true;
        s.tempC = 16;
        s.mode = HaierState.MODE_COOL;
        s.fan = HaierState.FAN_AUTO;
        s.boost = HaierState.BOOST_NORMAL;
        s.swingV = HaierState.SWING_V_OFF;
        s.swingH = HaierState.SWING_H_OFF;
        s.sleep = false;
        s.healthClean = false;
        s.offTimerHours = 0;
        s.ledOff = false;

        // Power button (0x05): sum(0xA6 + 0x40 + 0xA0 + 0x20 + 0x05) & 0xFF = 0xAB
        byte[] pktPower = HaierIrEncoder.buildPacket(s, HaierState.BTN_POWER);
        assertEquals("AC176 length", 22, pktPower.length);
        assertByte("Byte 0 prefix", 0xA6, pktPower[0]);
        assertByte("Byte 1 temp=16 swingV=Off", 0x00, pktPower[1]);
        assertByte("Byte 2 swingH=Off", 0x00, pktPower[2]);
        assertByte("Byte 3 timer=0 clean=0", 0x00, pktPower[3]);
        assertByte("Byte 4 power=On", 0x40, pktPower[4]);
        assertByte("Byte 5 fan=Auto(5) timer=0", 0xA0, pktPower[5]);
        assertByte("Byte 6 boost=Normal", 0x00, pktPower[6]);
        assertByte("Byte 7 mode=Cool(1)", 0x20, pktPower[7]);
        assertByte("Byte 8 sleep=Off", 0x00, pktPower[8]);
        assertByte("Byte 12 button=Power", 0x05, pktPower[12]);
        assertByte("Byte 13 checksum1 (Power)", 0xAB, pktPower[13]);
        assertByte("Byte 14 AC176 ext prefix", 0xB7, pktPower[14]);
        assertByte("Byte 15 ext flags=0", 0x00, pktPower[15]);
        assertByte("Byte 21 AC176 checksum2", 0xB7, pktPower[21]);

        // Sleep button (0x0B) on same base state: sum & 0xFF = 0xB1, checksum2 = 0xB7
        byte[] pktSleepBtn = HaierIrEncoder.buildPacket(s, HaierState.BTN_SLEEP);
        assertByte("Byte 13 checksum1 (button 0x0B)", 0xB1, pktSleepBtn[13]);
        assertByte("Byte 21 AC176 checksum2", 0xB7, pktSleepBtn[21]);
        passed++;
    }

    private static void testAc176ExtendedFlagsAndChecksum() {
        HaierState s = new HaierState();
        s.protocol = HaierState.PROTOCOL_AC176;
        s.power = true;
        s.tempC = 24;
        s.mode = HaierState.MODE_HEAT;
        s.fan = HaierState.FAN_HIGH;
        s.boost = HaierState.BOOST_TURBO;
        s.swingV = HaierState.SWING_V_AUTO;
        s.swingH = HaierState.SWING_H_AUTO;
        s.sleep = true;
        s.healthClean = true;
        s.offTimerHours = 4;
        s.ledOff = true;

        byte[] pkt = HaierIrEncoder.buildPacket(s, HaierState.BTN_LIGHT);
        assertEquals("AC176 length", 22, pkt.length);
        assertByte("Byte 1 temp=24(8<<4) swingV=Auto(0x0C)", 0x8C, pkt[1]);
        assertByte("Byte 2 swingH=Auto(7<<5)", 0xE0, pkt[2]);
        assertByte("Byte 3 timerMode=1(0x20) | clean(0x02)", 0x22, pkt[3]);
        assertByte("Byte 4 power=On", 0x40, pkt[4]);
        assertByte("Byte 5 fan=High(1<<5=0x20) | 4h", 0x24, pkt[5]);
        assertByte("Byte 6 boost=Turbo", 0x40, pkt[6]);
        assertByte("Byte 7 mode=Heat(4<<5)", 0x80, pkt[7]);
        assertByte("Byte 8 sleep=On", 0x80, pkt[8]);
        assertByte("Byte 12 button=Light", 0x0D, pkt[12]);
        assertChecksum("AC176 checksum1", pkt, 0, 12, 13);
        assertByte("Byte 14 ext prefix", 0xB7, pkt[14]);
        assertByte("Byte 15 clean(0x40)|ledOff(0x10)", 0x50, pkt[15]);
        assertByte("Byte 21 checksum2 (0xB7+0x50=0x07)", 0x07, pkt[21]);
        assertChecksum("AC176 checksum2 formula", pkt, 14, 20, 21);
        passed++;
    }

    private static void testYrw02Frame() {
        HaierState s = new HaierState();
        s.protocol = HaierState.PROTOCOL_YRW02;
        s.power = false;
        s.tempC = 22;
        s.mode = HaierState.MODE_DRY;
        s.fan = HaierState.FAN_LOW;
        s.boost = HaierState.BOOST_QUIET;

        byte[] pkt = HaierIrEncoder.buildPacket(s, HaierState.BTN_MODE);
        assertEquals("YRW02 length", 14, pkt.length);
        assertByte("Byte 0 prefix", 0xA6, pkt[0]);
        assertByte("Byte 1 temp=22(6<<4)", 0x60, pkt[1]);
        assertByte("Byte 4 power=Off", 0x00, pkt[4]);
        assertByte("Byte 5 fan=Low(3<<5)", 0x60, pkt[5]);
        assertByte("Byte 6 boost=Quiet", 0x80, pkt[6]);
        assertByte("Byte 7 mode=Dry(2<<5)", 0x40, pkt[7]);
        assertByte("Byte 12 button=Mode", 0x06, pkt[12]);
        assertChecksum("YRW02 checksum1", pkt, 0, 12, 13);
        passed++;
    }

    private static void testAc160Frame() {
        HaierState s = new HaierState();
        s.protocol = HaierState.PROTOCOL_AC160;
        s.power = true;
        s.tempC = 30;
        s.mode = HaierState.MODE_FAN;
        s.fan = HaierState.FAN_MED;
        s.healthClean = true;
        s.ledOff = false;

        byte[] pkt = HaierIrEncoder.buildPacket(s, HaierState.BTN_HEALTH_CLEAN);
        assertEquals("AC160 length", 20, pkt.length);
        assertByte("Byte 1 temp=30(14<<4)", 0xE0, pkt[1]);
        assertByte("Byte 5 fan=Med(2<<5)", 0x40, pkt[5]);
        assertByte("Byte 7 mode=Fan(6<<5)", 0xC0, pkt[7]);
        assertChecksum("AC160 checksum1", pkt, 0, 12, 13);
        assertByte("Byte 14 AC160 ext prefix", 0xB5, pkt[14]);
        assertByte("Byte 15 clean(0x40)", 0x40, pkt[15]);
        assertByte("Byte 19 AC160 checksum2 (0xB5+0x40=0xF5)", 0xF5, pkt[19]);
        assertChecksum("AC160 checksum2 formula", pkt, 14, 18, 19);
        passed++;
    }

    private static void testTempClampingAndSwingAndTimer() {
        HaierState s = new HaierState();
        s.protocol = HaierState.PROTOCOL_YRW02;
        s.tempC = 10; // below min -> clamps to 16
        s.swingV = HaierState.SWING_V_LOW; // 0x03
        s.swingH = HaierState.SWING_H_RIGHT; // 0x05
        s.offTimerHours = 8;

        byte[] pktLow = HaierIrEncoder.buildPacket(s, HaierState.BTN_TEMP_DOWN);
        assertByte("Clamped min temp + swingV=Low", 0x03, pktLow[1]);
        assertByte("SwingH=Right(5<<5)", 0xA0, pktLow[2]);
        assertByte("Timer mode=1", 0x20, pktLow[3]);
        assertByte("Timer hours=8", 0xA8, pktLow[5]);

        s.tempC = 40; // above max -> clamps to 30
        s.swingV = HaierState.SWING_V_OFF;
        byte[] pktHigh = HaierIrEncoder.buildPacket(s, HaierState.BTN_TEMP_UP);
        assertByte("Clamped max temp", 0xE0, pktHigh[1]);
        passed++;
    }

    private static void testTimingPatternMsbFirst() {
        HaierState s = new HaierState();
        s.protocol = HaierState.PROTOCOL_AC176;
        int[] pat176 = HaierIrEncoder.buildPattern(s, HaierState.BTN_POWER);
        assertEquals("AC176 pattern length", 358, pat176.length);

        // Header: 3000, 3000, 3000, 4300
        assertEquals("Header[0]", 3000, pat176[0]);
        assertEquals("Header[1]", 3000, pat176[1]);
        assertEquals("Header[2]", 3000, pat176[2]);
        assertEquals("Header[3]", 4300, pat176[3]);

        // Byte 0 is 0xA6 = 10100110 (MSB-first)
        int[] expectedSpaces = {1650, 650, 1650, 650, 650, 1650, 1650, 650};
        for (int i = 0; i < 8; i++) {
            assertEquals("Bit mark " + i, 520, pat176[4 + i * 2]);
            assertEquals("Bit space " + i, expectedSpaces[i], pat176[4 + i * 2 + 1]);
        }

        // Footer: 520, 10000
        assertEquals("Footer mark", 520, pat176[pat176.length - 2]);
        assertEquals("Footer space", 10000, pat176[pat176.length - 1]);

        s.protocol = HaierState.PROTOCOL_YRW02;
        assertEquals("YRW02 pattern length", 230, HaierIrEncoder.buildPattern(s, HaierState.BTN_POWER).length);

        s.protocol = HaierState.PROTOCOL_AC160;
        assertEquals("AC160 pattern length", 326, HaierIrEncoder.buildPattern(s, HaierState.BTN_POWER).length);
        passed++;
    }

    private static void assertChecksum(String label, byte[] pkt, int from, int to, int checksumIdx) {
        int sum = 0;
        for (int i = from; i <= to; i++) {
            sum += (pkt[i] & 0xFF);
        }
        assertByte(label, sum & 0xFF, pkt[checksumIdx]);
    }

    private static void assertByte(String label, int expectedUnsigned, byte actual) {
        int actualUnsigned = actual & 0xFF;
        if (expectedUnsigned != actualUnsigned) {
            throw new AssertionError(label + ": expected 0x"
                    + Integer.toHexString(expectedUnsigned).toUpperCase()
                    + " but got 0x" + Integer.toHexString(actualUnsigned).toUpperCase());
        }
    }

    private static void assertEquals(String label, int expected, int actual) {
        if (expected != actual) {
            throw new AssertionError(label + ": expected " + expected + " but got " + actual);
        }
    }
}
