// Modified for MonetSU by MonetCarlos. See NOTICE.
package com.monetcarlos.monetsu;

import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;


import java.io.FileDescriptor;
import java.util.Objects;

/**
 * Binder wrapper to use MonetSUService#transactRemote more conveniently.
 * <p>
 * example:
 * <br><code>IPackageManager pm = IPackageManager.Stub.asInterface(new MonetSUBinder(SystemServiceHelper.getSystemService("package")));
 * <br>pm.getInstalledPackages(0, 0);</code>
 */
public class MonetSUBinderWrapper implements IBinder {

    private final IBinder original;

    public MonetSUBinderWrapper(IBinder original) {
        this.original = Objects.requireNonNull(original);
    }

    @Override
    public boolean transact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        boolean atLeast13 = !MonetSU.isPreV11() && MonetSU.getVersion() >= 13;

        Parcel newData = Parcel.obtain();
        try {
            newData.writeInterfaceToken(MonetSUApiConstants.BINDER_DESCRIPTOR);
            newData.writeStrongBinder(original);
            newData.writeInt(code);
            if (atLeast13) {
                newData.writeInt(flags);
            }
            newData.appendFrom(data, 0, data.dataSize());
            if (atLeast13) {
                MonetSU.transactRemote(newData, reply, 0);
            } else {
                MonetSU.transactRemote(newData, reply, flags);
            }
        } finally {
            newData.recycle();
        }
        return true;
    }

    @Override
    public String getInterfaceDescriptor() throws RemoteException {
        return original.getInterfaceDescriptor();
    }

    @Override
    public boolean pingBinder() {
        return original.pingBinder();
    }

    @Override
    public boolean isBinderAlive() {
        return original.isBinderAlive();
    }

    @Override
    public IInterface queryLocalInterface(String descriptor) {
        return null;
    }

    @Override
    public void dump(FileDescriptor fd, String[] args) throws RemoteException {
        original.dump(fd, args);
    }

    @Override
    public void dumpAsync(FileDescriptor fd, String[] args) throws RemoteException {
        original.dumpAsync(fd, args);
    }

    @Override
    public void linkToDeath(DeathRecipient recipient, int flags) throws RemoteException {
        original.linkToDeath(recipient, flags);
    }

    @Override
    public boolean unlinkToDeath(DeathRecipient recipient, int flags) {
        return original.unlinkToDeath(recipient, flags);
    }
}
