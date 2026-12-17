package com.littlecodesauce.oplusroot;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import java.io.ByteArrayInputStream;
import java.math.BigInteger;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.Principal;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAKeyGenParameterSpec;
import javax.crypto.Cipher;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.X509ExtendedKeyManager;
import javax.net.ssl.X509ExtendedTrustManager;

/**
 * Minimal ADB RSA key: generates the key pair + self-signed X.509 certificate
 * (no BouncyCastle dependency), stores them in SharedPreferences, and exposes
 * the TLS context / ADB public key format the wireless ADB protocol needs.
 */
public final class AdbKey {
    private static final String PREF = "adbkey_material";
    private static final String KEY_PRIV = "priv";
    private static final String KEY_CERT = "cert";

    public final RSAPrivateKey privateKey;
    public final RSAPublicKey publicKey;
    public final X509Certificate certificate;
    private final String name;

    private AdbKey(RSAPrivateKey priv, X509Certificate cert, String name) throws Exception {
        this.privateKey = priv;
        this.publicKey = (RSAPublicKey) KeyFactory.getInstance("RSA")
                .generatePublic(new java.security.spec.RSAPublicKeySpec(
                        priv.getModulus(), RSAKeyGenParameterSpec.F4));
        this.certificate = cert;
        this.name = name;
    }

    public static synchronized AdbKey load(Context ctx, String name) throws Exception {
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        String privB64 = sp.getString(KEY_PRIV, null);
        String certB64 = sp.getString(KEY_CERT, null);
        if (privB64 != null && certB64 != null) {
            try {
                byte[] pkcs8 = Base64.decode(privB64, Base64.NO_WRAP);
                RSAPrivateKey priv = (RSAPrivateKey) KeyFactory.getInstance("RSA")
                        .generatePrivate(new PKCS8EncodedKeySpec(pkcs8));
                byte[] certDer = Base64.decode(certB64, Base64.NO_WRAP);
                X509Certificate cert = (X509Certificate) CertificateFactory
                        .getInstance("X.509")
                        .generateCertificate(new ByteArrayInputStream(certDer));
                return new AdbKey(priv, cert, name);
            } catch (Throwable ignored) {
                // fall through and regenerate
            }
        }
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(new RSAKeyGenParameterSpec(2048, RSAKeyGenParameterSpec.F4));
        KeyPair kp = kpg.generateKeyPair();
        RSAPrivateKey priv = (RSAPrivateKey) kp.getPrivate();
        X509Certificate cert = selfSigned((RSAPublicKey) kp.getPublic(), priv);
        sp.edit()
                .putString(KEY_PRIV, Base64.encodeToString(priv.getEncoded(), Base64.NO_WRAP))
                .putString(KEY_CERT, Base64.encodeToString(cert.getEncoded(), Base64.NO_WRAP))
                .apply();
        return new AdbKey(priv, cert, name);
    }

    /** ADB auth signature: RSA PKCS#1 v1.5 over SHA-1(token), digest info prefix included. */
    public byte[] sign(byte[] token) throws Exception {
        byte[] hash = MessageDigest.getInstance("SHA-1").digest(token);
        byte[] digestInfo = {
                0x30, 0x21, 0x30, 0x09, 0x06, 0x05, 0x2b, 0x0e, 0x03, 0x02, 0x1a, 0x05, 0x00,
                0x04, 0x14
        };
        int len = (privateKey.getModulus().bitLength() + 7) / 8;
        byte[] block = new byte[len];
        block[0] = 0x00;
        block[1] = 0x01;
        int psEnd = len - 3 - digestInfo.length - hash.length;
        for (int i = 2; i < psEnd; i++) block[i] = (byte) 0xff;
        block[psEnd] = 0;
        System.arraycopy(digestInfo, 0, block, psEnd + 1, digestInfo.length);
        System.arraycopy(hash, 0, block, psEnd + 1 + digestInfo.length, hash.length);
        Cipher c = Cipher.getInstance("RSA/ECB/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, privateKey);
        return c.doFinal(block);
    }

    /** Android adb public key blob (base64 + ' name\\0'). */
    public byte[] adbPublicKey() {
        try {
            BigInteger n = publicKey.getModulus();
            BigInteger r32 = BigInteger.ONE.shiftLeft(32);
            BigInteger n0inv = r32.subtract(n.mod(r32).modInverse(r32)).mod(r32);
            BigInteger r = BigInteger.ONE.shiftLeft(2048);
            BigInteger rr = r.multiply(r).mod(n);
            ByteBuffer bb = ByteBuffer.allocate(524).order(ByteOrder.LITTLE_ENDIAN);
            bb.putInt(64);
            bb.putInt(n0inv.intValue());
            putWords(bb, n);
            putWords(bb, rr);
            bb.putInt(publicKey.getPublicExponent().intValue());
            byte[] b64 = Base64.encode(bb.array(), Base64.NO_WRAP);
            byte[] suffix = (" " + name + "\u0000").getBytes("UTF-8");
            byte[] out = new byte[b64.length + suffix.length];
            System.arraycopy(b64, 0, out, 0, b64.length);
            System.arraycopy(suffix, 0, out, b64.length, suffix.length);
            return out;
        } catch (Throwable t) {
            throw new RuntimeException("adb public key encode failed", t);
        }
    }

    private static void putWords(ByteBuffer bb, BigInteger v) {
        BigInteger t = v;
        BigInteger mask = BigInteger.ONE.shiftLeft(32);
        for (int i = 0; i < 64; i++) {
            BigInteger[] qr = t.divideAndRemainder(mask);
            t = qr[0];
            bb.putInt(qr[1].intValue());
        }
    }

    public SSLContext sslContext() throws Exception {
        KeyManagerImpl km = new KeyManagerImpl();
        TrustAllImpl tm = new TrustAllImpl();
        SSLContext ctx = SSLContext.getInstance("TLSv1.3");
        ctx.init(new javax.net.ssl.KeyManager[]{km}, new javax.net.ssl.TrustManager[]{tm},
                new SecureRandom());
        return ctx;
    }

    private final class KeyManagerImpl extends X509ExtendedKeyManager {
        private static final String ALIAS = "key";

        @Override public String chooseClientAlias(String[] keyTypes, Principal[] issuers, Socket socket) {
            if (keyTypes == null) return null;
            for (String t : keyTypes) if ("RSA".equals(t)) return ALIAS;
            return null;
        }
        @Override public String[] getClientAliases(String keyType, Principal[] issuers) { return null; }
        @Override public String chooseServerAlias(String keyType, Principal[] issuers, Socket socket) { return null; }
        @Override public String[] getServerAliases(String keyType, Principal[] issuers) { return null; }
        @Override public X509Certificate[] getCertificateChain(String alias) {
            return ALIAS.equals(alias) ? new X509Certificate[]{certificate} : null;
        }
        @Override public PrivateKey getPrivateKey(String alias) {
            return ALIAS.equals(alias) ? privateKey : null;
        }
    }

    private static final class TrustAllImpl extends X509ExtendedTrustManager {
        @Override public void checkClientTrusted(X509Certificate[] chain, String authType) {}
        @Override public void checkServerTrusted(X509Certificate[] chain, String authType) {}
        @Override public void checkClientTrusted(X509Certificate[] chain, String authType, Socket socket) {}
        @Override public void checkServerTrusted(X509Certificate[] chain, String authType, Socket socket) {}
        @Override public void checkClientTrusted(X509Certificate[] chain, String authType, SSLEngine engine) {}
        @Override public void checkServerTrusted(X509Certificate[] chain, String authType, SSLEngine engine) {}
        @Override public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
    }

    // ---- minimal DER X.509 self-signed certificate -------------------------

    private static X509Certificate selfSigned(RSAPublicKey pub, RSAPrivateKey priv) throws Exception {
        byte[] algId = seq(oid(new int[]{1, 2, 840, 113549, 1, 1, 11}), tag(0x05, new byte[0]));
        byte[] cn = seq(oid(new int[]{2, 5, 4, 3}), tag(0x0c, "AdbKey".getBytes("UTF-8")));
        byte[] name = seq(tag(0x31, cn));
        byte[] validity = seq(tag(0x17, "700101000000Z".getBytes("US-ASCII")),
                tag(0x17, "491231235959Z".getBytes("US-ASCII")));
        byte[] serial = tag(0x02, new byte[]{0x01});
        byte[] version = tag(0xA0, tag(0x02, new byte[]{0x02}));
        byte[] tbs = seq(version, serial, algId, name, validity, name, pub.getEncoded());
        Signature signer = Signature.getInstance("SHA256withRSA");
        signer.initSign(priv);
        signer.update(tbs);
        byte[] sig = signer.sign();
        byte[] sigBits = tag(0x03, concat(new byte[]{0x00}, sig));
        byte[] cert = seq(tbs, algId, sigBits);
        return (X509Certificate) CertificateFactory.getInstance("X.509")
                .generateCertificate(new ByteArrayInputStream(cert));
    }

    private static byte[] seq(byte[]... parts) { return tag(0x30, concat(parts)); }
    private static byte[] tag(int t, byte[] content) {
        byte[] l = len(content.length);
        byte[] out = new byte[1 + l.length + content.length];
        out[0] = (byte) t;
        System.arraycopy(l, 0, out, 1, l.length);
        System.arraycopy(content, 0, out, 1 + l.length, content.length);
        return out;
    }
    private static byte[] len(int n) {
        if (n < 128) return new byte[]{(byte) n};
        int bytes = 0;
        int v = n;
        while (v > 0) { bytes++; v >>= 8; }
        byte[] out = new byte[1 + bytes];
        out[0] = (byte) (0x80 | bytes);
        for (int i = 0; i < bytes; i++) out[1 + i] = (byte) ((n >> (8 * (bytes - 1 - i))) & 0xff);
        return out;
    }
    private static byte[] oid(int[] arcs) {
        byte[] out = new byte[arcs.length * 5];
        out[0] = (byte) (arcs[0] * 40 + arcs[1]);
        int n = 1;
        for (int i = 2; i < arcs.length; i++) {
            int v = arcs[i];
            byte[] tmp = new byte[5];
            int k = 0;
            tmp[k++] = (byte) (v & 0x7f);
            v >>= 7;
            while (v > 0) { tmp[k++] = (byte) ((v & 0x7f) | 0x80); v >>= 7; }
            for (int j = k - 1; j >= 0; j--) out[n++] = tmp[j];
        }
        byte[] r = new byte[n];
        System.arraycopy(out, 0, r, 0, n);
        return tag(0x06, r);
    }
    private static byte[] concat(byte[]... parts) {
        int n = 0;
        for (byte[] p : parts) n += p.length;
        byte[] r = new byte[n];
        int o = 0;
        for (byte[] p : parts) { System.arraycopy(p, 0, r, o, p.length); o += p.length; }
        return r;
    }
}
