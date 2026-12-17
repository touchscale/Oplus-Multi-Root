package com.littlecodesauce.oplusroot;

import android.net.ssl.SSLSockets;

import roro.stellar.manager.adb.PairingContext;

import java.io.Closeable;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import javax.net.ssl.SSLSocket;

/** ADB wireless-debugging pairing client (SPAKE2 via libadb.so). */
public class AdbPairingClient implements Closeable {
    private static final int MAX_PEER_INFO_SIZE = 8192;
    private static final int MAX_PAYLOAD_SIZE = MAX_PEER_INFO_SIZE * 2;
    private static final String EXPORT_LABEL = "adb-label\u0000";
    private static final int EXPORT_SIZE = 64;

    private final String host;
    private final int port;
    private final String code;
    private final AdbKey key;
    private final int connectTimeoutMs;
    private final int readTimeoutMs;

    private Socket socket;
    private DataInputStream in;
    private DataOutputStream out;
    private PairingContext ctx;

    public AdbPairingClient(String host, int port, String code, AdbKey key) {
        this(host, port, code, key, 10000, 30000);
    }

    public AdbPairingClient(String host, int port, String code, AdbKey key,
                            int connectTimeoutMs, int readTimeoutMs) {
        this.host = host;
        this.port = port;
        this.code = code;
        this.key = key;
        this.connectTimeoutMs = connectTimeoutMs;
        this.readTimeoutMs = readTimeoutMs;
    }

    public boolean start() throws Exception {
        setupTls();
        return exchangeMsgs() && exchangePeerInfo();
    }

    private void setupTls() throws Exception {
        socket = new Socket();
        socket.setTcpNoDelay(true);
        socket.setSoTimeout(readTimeoutMs);
        socket.connect(new InetSocketAddress(host, port), connectTimeoutMs);
        SSLSocket ssl = (SSLSocket) key.sslContext().getSocketFactory()
                .createSocket(socket, host, port, true);
        ssl.setSoTimeout(readTimeoutMs);
        ssl.startHandshake();
        in = new DataInputStream(ssl.getInputStream());
        out = new DataOutputStream(ssl.getOutputStream());

        byte[] material = SSLSockets.exportKeyingMaterial(ssl, EXPORT_LABEL, null, EXPORT_SIZE);
        if (material == null) throw new IOException("no keying material");
        byte[] codeBytes = code.getBytes("UTF-8");
        byte[] password = new byte[codeBytes.length + material.length];
        System.arraycopy(codeBytes, 0, password, 0, codeBytes.length);
        System.arraycopy(material, 0, password, codeBytes.length, material.length);
        ctx = PairingContext.create(password);
        if (ctx == null) throw new IOException("unable to create PairingContext");
    }

    private void writePacket(int type, byte[] payload) throws Exception {
        ByteBuffer h = ByteBuffer.allocate(6).order(ByteOrder.BIG_ENDIAN);
        h.put((byte) 1);
        h.put((byte) type);
        h.putInt(payload.length);
        out.write(h.array());
        out.write(payload);
        out.flush();
    }

    private byte[] readPacket(int expectType) throws Exception {
        byte[] hb = new byte[6];
        in.readFully(hb);
        ByteBuffer h = ByteBuffer.wrap(hb).order(ByteOrder.BIG_ENDIAN);
        byte version = h.get();
        byte type = h.get();
        int size = h.getInt();
        if (version != 1 || type != expectType || size < 1 || size > MAX_PAYLOAD_SIZE) {
            throw new IOException("bad pairing packet version=" + version + " type=" + type
                    + " size=" + size);
        }
        byte[] payload = new byte[size];
        in.readFully(payload);
        return payload;
    }

    private boolean exchangeMsgs() throws Exception {
        byte[] msg = ctx.msg();
        writePacket(0, msg);
        byte[] their = readPacket(0);
        return ctx.initCipher(their);
    }

    private boolean exchangePeerInfo() throws Exception {
        byte[] info = new byte[MAX_PEER_INFO_SIZE];
        info[0] = 0; // ADB_RSA_PUB_KEY
        byte[] pub = key.adbPublicKey();
        System.arraycopy(pub, 0, info, 1, Math.min(pub.length, MAX_PEER_INFO_SIZE - 1));
        byte[] encrypted = ctx.encrypt(info);
        if (encrypted == null) return false;
        writePacket(1, encrypted);
        byte[] their = readPacket(1);
        byte[] decrypted = ctx.decrypt(their);
        return decrypted != null && decrypted.length == MAX_PEER_INFO_SIZE;
    }

    @Override public void close() {
        try { if (in != null) in.close(); } catch (Throwable ignored) {}
        try { if (out != null) out.close(); } catch (Throwable ignored) {}
        try { if (socket != null) socket.close(); } catch (Throwable ignored) {}
        if (ctx != null) {
            try { ctx.destroy(); } catch (Throwable ignored) {}
        }
    }
}