package org.example.ue1;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;


//mit chatGPT 5 gelöst
public class Ex3 {

    // Feldgrößen
    private static final int HEADER_BYTES   = 2; // 16 Bit
    private static final int SEQ_BYTES      = 2; // 16 Bit
    private static final int LENGTH_BYTES   = 4; // 32 Bit
    private static final int VERSION        = 2; // 5-Bit

    /**
     *
     * [Header:16] [Seq:16] [Len:32] [Payload:n]
     */
    public static byte[] createMsg(boolean isData,
                                   boolean isUrgent,
                                   int sequenceNumber,
                                   byte[] payload) throws IllegalArgumentException {

        //  eingabe prüfen
        if (sequenceNumber < 0 || sequenceNumber > 0xFFFF) {
            throw new IllegalArgumentException("sequenceNumber must be in [0, 65535]");
        }
        if (payload == null || payload.length == 0) {
            throw new IllegalArgumentException("payload must not be null or empty");
        }


        // Header: [ V(5) R(9)=0 D(1) U(1) ]
        int header = (VERSION << 11);             // Version + R + H +U
        header |= (isData ? 1 : 0) << 1;          // D-Bit (Bit 1)
        header |= (isUrgent ? 1 : 0);             // U-Bit (Bit 0)



        // ByteBuffer in Network Byte Order (Big Endian)
        int total = HEADER_BYTES + SEQ_BYTES + LENGTH_BYTES + payload.length;
        ByteBuffer buf = ByteBuffer.allocate(total).order(ByteOrder.BIG_ENDIAN);

        // Felder schreiben
        buf.putShort((short) header);             // 2 B
        buf.putShort((short) sequenceNumber);     // 2 B
        buf.putInt(payload.length);               // 4 B
        buf.put(payload);                         // n B

        // ) fertiges Byte-Array
        return buf.array();
    }

    // Test
    public static void main(String[] args) {
        byte[] payload = "Hello".getBytes(StandardCharsets.UTF_8);
        byte[] msg = createMsg(true, false, 42, payload);
        System.out.println(toHex(msg)); // erwartet: 10 02 00 2A 00 00 00 05 48 65 6C 6C 6F
    }

    private static String toHex(byte[] data) {
        StringBuilder sb = new StringBuilder();
        for (byte b : data) sb.append(String.format("%02X ", b));
        return sb.toString().trim();
    }
}
