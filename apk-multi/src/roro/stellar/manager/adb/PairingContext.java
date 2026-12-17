package roro.stellar.manager.adb;

/**
 * JNI bridge to libadb.so (SPAKE2 pairing context from the ADB wireless
 * debugging protocol).  Mirrors the class/method layout the library registers
 * in JNI_OnLoad, so the same class name is required.
 */
public final class PairingContext {
    static {
        System.loadLibrary("adb");
    }

    private final long nativePtr;

    private PairingContext(long ptr) {
        this.nativePtr = ptr;
    }

    public static PairingContext create(byte[] password) {
        long p = nativeConstructor(true, password);
        return p == 0L ? null : new PairingContext(p);
    }

    public byte[] msg() {
        return nativeMsg(nativePtr);
    }

    public boolean initCipher(byte[] theirMsg) {
        return nativeInitCipher(nativePtr, theirMsg);
    }

    public byte[] encrypt(byte[] in) {
        return nativeEncrypt(nativePtr, in);
    }

    public byte[] decrypt(byte[] in) {
        return nativeDecrypt(nativePtr, in);
    }

    public void destroy() {
        nativeDestroy(nativePtr);
    }

    private static native long nativeConstructor(boolean isClient, byte[] password);
    private native byte[] nativeMsg(long node);
    private native boolean nativeInitCipher(long node, byte[] theirMsg);
    private native byte[] nativeEncrypt(long node, byte[] in);
    private native byte[] nativeDecrypt(long node, byte[] in);
    private native void nativeDestroy(long node);
}