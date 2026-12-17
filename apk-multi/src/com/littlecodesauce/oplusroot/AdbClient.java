package com.littlecodesauce.oplusroot;

import java.io.Closeable;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import javax.net.ssl.SSLSocket;

/** Minimal ADB host client (TLS + stream protocol) used for wireless debugging. */
public class AdbClient implements Closeable {
    private static final int CONNECT_TIMEOUT = 3000;
    private static final int AUTH_TIMEOUT = 5000;

    private final String host;
    private final int port;
    private final AdbKey key;

    private Socket socket;
    private DataInputStream plainIn;
    private DataOutputStream plainOut;
    private boolean useTls;
    private SSLSocket tlsSocket;
    private DataInputStream tlsIn;
    private DataOutputStream tlsOut;

    public interface ShellListener {
        void onData(byte[] chunk);
    }

    public AdbClient(String host, int port, AdbKey key) {
        this.host = host;
        this.port = port;
        this.key = key;
    }

    private DataInputStream in() { return useTls ? tlsIn : plainIn; }
    private DataOutputStream out() { return useTls ? tlsOut : plainOut; }

    public void connect() throws Exception {
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT);
        socket.setTcpNoDelay(true);
        socket.setSoTimeout(AUTH_TIMEOUT);
        plainIn = new DataInputStream(socket.getInputStream());
        plainOut = new DataOutputStream(socket.getOutputStream());

        write(AdbMessage.text(AdbMessage.A_CNXN, AdbMessage.A_VERSION, AdbMessage.A_MAXDATA,
                "host::"));

        AdbMessage message = read();
        if (message.command == AdbMessage.A_STLS) {
            write(new AdbMessage(AdbMessage.A_STLS, AdbMessage.A_STLS_VERSION, 0, (byte[]) null));
            tlsSocket = (SSLSocket) key.sslContext().getSocketFactory()
                    .createSocket(socket, host, port, true);
            tlsSocket.setSoTimeout(AUTH_TIMEOUT);
            tlsSocket.startHandshake();
            tlsIn = new DataInputStream(tlsSocket.getInputStream());
            tlsOut = new DataOutputStream(tlsSocket.getOutputStream());
            useTls = true;
            message = read();
        } else if (message.command == AdbMessage.A_AUTH) {
            if (message.command != AdbMessage.A_AUTH && message.arg0 != AdbMessage.ADB_AUTH_TOKEN) {
                throw new IOException("expected A_AUTH / ADB_AUTH_TOKEN");
            }
            write(new AdbMessage(AdbMessage.A_AUTH, AdbMessage.ADB_AUTH_SIGNATURE, 0,
                    key.sign(message.data)));
            message = read();
            if (message.command != AdbMessage.A_CNXN) {
                write(new AdbMessage(AdbMessage.A_AUTH, AdbMessage.ADB_AUTH_RSAPUBLICKEY, 0,
                        key.adbPublicKey()));
                message = read();
            }
        }
        if (message.command != AdbMessage.A_CNXN) {
            throw new IOException("expected A_CNXN, got " + Integer.toHexString(message.command));
        }
        socket.setSoTimeout(0);
        if (useTls) tlsSocket.setSoTimeout(0);
    }

    public void shellCommand(String command, ShellListener listener) throws Exception {
        final int localId = 1;
        write(AdbMessage.text(AdbMessage.A_OPEN, localId, 0, "shell:" + command));
        AdbMessage message = read();
        if (message.command == AdbMessage.A_OKAY) {
            while (true) {
                message = read();
                int remoteId = message.arg0;
                if (message.command == AdbMessage.A_WRTE) {
                    if (message.dataLength > 0 && listener != null && message.data != null) {
                        listener.onData(message.data);
                    }
                    write(new AdbMessage(AdbMessage.A_OKAY, localId, remoteId, (byte[]) null));
                } else if (message.command == AdbMessage.A_CLSE) {
                    write(new AdbMessage(AdbMessage.A_CLSE, localId, remoteId, (byte[]) null));
                    break;
                } else {
                    throw new IOException("expected A_WRTE or A_CLSE");
                }
            }
        } else if (message.command == AdbMessage.A_CLSE) {
            int remoteId = message.arg0;
            write(new AdbMessage(AdbMessage.A_CLSE, localId, remoteId, (byte[]) null));
        } else {
            throw new IOException("expected A_OKAY or A_CLSE");
        }
    }

    private void write(AdbMessage m) throws Exception {
        out().write(m.toByteArray());
        out().flush();
    }

    private AdbMessage read() throws Exception {
        byte[] h = new byte[AdbMessage.HEADER_LENGTH];
        in().readFully(h, 0, 24);
        ByteBuffer bb = ByteBuffer.wrap(h).order(ByteOrder.LITTLE_ENDIAN);
        int command = bb.getInt();
        int arg0 = bb.getInt();
        int arg1 = bb.getInt();
        int dataLength = bb.getInt();
        int checksum = bb.getInt();
        int magic = bb.getInt();
        byte[] data = null;
        if (dataLength >= 0) {
            data = new byte[dataLength];
            in().readFully(data, 0, dataLength);
        }
        AdbMessage m = new AdbMessage(command, arg0, arg1, dataLength, checksum, magic, data);
        if (!m.validate()) throw new IOException("invalid ADB message");
        return m;
    }

    @Override public void close() {
        try { if (plainIn != null) plainIn.close(); } catch (Throwable ignored) {}
        try { if (plainOut != null) plainOut.close(); } catch (Throwable ignored) {}
        try { if (socket != null) socket.close(); } catch (Throwable ignored) {}
        try { if (tlsIn != null) tlsIn.close(); } catch (Throwable ignored) {}
        try { if (tlsOut != null) tlsOut.close(); } catch (Throwable ignored) {}
        try { if (tlsSocket != null) tlsSocket.close(); } catch (Throwable ignored) {}
    }
}