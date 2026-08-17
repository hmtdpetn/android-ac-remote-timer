package app.smartremote.timer.ir;

/** Small no-dependency regression tests for every built-in brand encoder. */
public final class ProtocolSelfTest {
    public static void main(String[] args) {
        Daikin280Protocol protocol = new Daikin280Protocol();
        AcState upstreamResetEquivalent = new AcState(
                true, AcState.Mode.HEAT, 15.0f, AcState.Fan.QUIET,
                false, false, false, false, false, false, false, false);
        IrFrame frame = protocol.encode(upstreamResetEquivalent);

        assertEquals("DAIKIN_280", frame.getProtocolId());
        assertEquals(38000, frame.getCarrierFrequencyHz());
        assertEquals(584, frame.getTimingsMicros().length);
        assertEquals(
                "11 DA 27 00 C5 00 00 D7 11 DA 27 00 42 00 00 54 "
                        + "11 DA 27 00 00 49 1E 00 B0 00 00 06 60 00 00 C0 00 00 4F",
                frame.getStateHex());
        assertTrue(Daikin280Protocol.validChecksum(frame.getStateBytes()));

        int[] timings = frame.getTimingsMicros();
        assertEquals(428, timings[0]);
        assertEquals(428, timings[1]);
        assertEquals(428, timings[10]);
        assertEquals(29428, timings[11]);
        assertEquals(3650, timings[12]);
        assertEquals(1623, timings[13]);
        assertEquals(428, timings[14]);
        assertEquals(1280, timings[15]);

        AcState safeDefault = AcState.defaultDaikin();
        IrFrame defaultFrame = protocol.encode(safeDefault);
        assertTrue(Daikin280Protocol.validChecksum(defaultFrame.getStateBytes()));
        assertEquals(26.0f, (defaultFrame.getStateBytes()[22] & 0xFF) / 2.0f);

        assertProtocol(new GreeProtocol(), safeDefault);
        assertProtocol(new MideaProtocol(), safeDefault);
        assertProtocol(new HaierProtocol(), safeDefault);
        assertProtocol(new Kelon168Protocol(), safeDefault);
        assertProtocol(new ElectraProtocol(), safeDefault);
        assertProtocol(new PanasonicProtocol(), safeDefault);
        assertProtocol(new MitsubishiProtocol(), safeDefault);
        assertProtocol(new Mitsubishi136Protocol(), safeDefault);
        assertProtocol(new Mitsubishi112Protocol(), safeDefault);
        assertProtocol(new HitachiProtocol(), safeDefault);
        assertProtocol(new Tcl112Protocol(), safeDefault);

        assertEquals("00 09 20 50 00 20 00 50",
                new GreeProtocol().encode(new AcState(false, AcState.Mode.AUTO, 25,
                        AcState.Fan.AUTO, false, false, false, false, false,
                        false, false, false)).getStateHex());

        byte[] aux = new ElectraProtocol().encode(safeDefault).getStateBytes();
        int auxSum = 0;
        for (int index = 0; index < aux.length - 1; index++) auxSum += aux[index] & 0xFF;
        assertEquals(auxSum & 0xFF, aux[aux.length - 1] & 0xFF);

        byte[] hisense = new Kelon168Protocol().encode(safeDefault).getStateBytes();
        assertEquals(xor(hisense, 2, 12), hisense[13] & 0xFF);
        assertEquals(xor(hisense, 14, 19), hisense[20] & 0xFF);

        assertEquals(11, BrandProtocolLibrary.forBrand("大金").size());
        assertEquals(3, BrandProtocolLibrary.forBrand("格力").size());
        assertEquals(6, BrandProtocolLibrary.forBrand("松下").size());
        assertEquals(3, BrandProtocolLibrary.forBrand("三菱").size());
        assertEquals(2, BrandProtocolLibrary.forBrand("TCL").size());
        assertTrue(ProtocolBrandAliases.forProtocol("COOLIX").contains("美的"));
        assertTrue(ProtocolBrandAliases.forProtocol("COOLIX").contains("东芝"));
        assertTrue(ProtocolBrandAliases.protocolsForBrand("格力").contains("KELVINATOR"));
        assertTrue(!ProtocolBrandAliases.forProtocol("MITSUBISHI_HEAVY_88").contains("三菱"));

        System.out.println("All built-in protocol self-tests passed");
    }

    private static void assertProtocol(AcProtocol protocol, AcState state) {
        IrFrame frame = protocol.encode(state);
        assertEquals(protocol.getId(), frame.getProtocolId());
        assertTrue(frame.getTimingsMicros().length > 10);
        assertTrue((frame.getTimingsMicros().length & 1) == 0);
        assertTrue(frame.getStateBytes().length > 0);
    }

    private static int xor(byte[] value, int from, int through) {
        int result = 0;
        for (int index = from; index <= through; index++) result ^= value[index] & 0xFF;
        return result;
    }

    private static void assertEquals(Object expected, Object actual) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("expected=" + expected + " actual=" + actual);
        }
    }

    private static void assertTrue(boolean value) {
        if (!value) {
            throw new AssertionError("expected true");
        }
    }
}
