package com.littlecodesauce.oplusroot;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** One ADB transport packet. */
public final class AdbMessage {
    public static final int HEADER_LENGTH = 24;
    public static final int A_SYNC = 0x434e5953;
    public static final int A_CNXN = 0x4e584e43;
    public static final int A_AUTH = 0x48545541;
    public static final int A_OPEN = 0x4e45504f;
    public static final int A_OKAY = 0x59414b4f;
    public static final int A_CLSE = 0x45534c43;
    public static final int A_WRTE = 0x45545257;
    public static final int A_STLS = 0x534c5453;

    public static final int A_VERSION = 0x01000000;
    public static final int A_MAXDATA = 4096;
    public static final int A_STLS_VERSION = 0x01000000;

    public static final int ADB_AUTH_TOKEN = 1;
    public static final int ADB_AUTH_SIGNATURE = 2;
    public static final int ADB_AUTH_RSAPUBLICKEY = 3;

    public final int command, arg0, arg1, dataLength, dataCrc32, magic;
    public final byte[] data;

    public AdbMessage(int command, int arg0, int arg1, byte[] data) {
        this.command = command;
        this.arg0 = arg0;
        this.arg1 = arg1;
        this.data = data;
        this.dataLength = data == null ? 0 : data.length;
        this.dataCrc32 = crc32(data);
        this.magic = ~command;
    }

    public AdbMessage(int command, int arg0, int arg1, int dataLength, int dataCrc32,
                      int magic, byte[] data) {
        this.command = command;
        this.arg0 = arg0;
        this.arg1 = arg1;
        this.dataLength = dataLength;
        this.dataCrc32 = dataCrc32;
        this.magic = magic;
        this.data = data;
    }

    public static AdbMessage text(int command, int arg0, int arg1, String text) {
        byte[] b = (text + "\u0000").getBytes();
        return new AdbMessage(command, arg0, arg1, b);
    }

    private static int crc32(byte[] data) {
        if (data == null) return 0;
        int s = 0;
        for (byte b : data) s += (b & 0xff);
        return s;
    }

    public boolean validate() {
        return command == ~magic && (dataLength == 0 || crc32(data) == dataCrc32);
    }

    public byte[] toByteArray() {
        ByteBuffer bb = ByteBuffer.allocate(HEADER_LENGTH + (data == null ? 0 : data.length))
                .order(ByteOrder.LITTLE_ENDIAN);
        bb.putInt(command);
        bb.putInt(arg0);
        bb.putInt(arg1);
        bb.putInt(dataLength);
        bb.putInt(dataCrc32);
        bb.putInt(magic);
        if (data != null) bb.put(data);
        return bb.array();
    }
}