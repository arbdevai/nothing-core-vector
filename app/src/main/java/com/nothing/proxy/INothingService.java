package com.nothing.proxy;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/**
 * Hand-written Binder interface for the Nothing proxy service
 * ({@code com.nothing.proxy.INothingService}).
 *
 * Wire format verified against the launcher's own client proxy
 * ({@code smali_classes2/i5/a.smali} + {@code i5/a$a$a.smali}):
 * interface token {@code "com.nothing.proxy.INothingService"}, transact
 * code 1 = {@code deviceGoToSleep(long)}, transact code 2 =
 * {@code isUninstallableSystemApp(String)} returning a boolean.
 * Transact code 3 = {@code uninstallSystemApp(String, int)} completes the
 * three-method AIDL the service exposes; the launcher never calls it, but
 * the service must answer it.
 *
 * This is a hand-written equivalent of what the AIDL compiler would
 * generate — no AIDL file is needed.
 */
public interface INothingService extends IInterface {

    String DESCRIPTOR = "com.nothing.proxy.INothingService";

    int TRANSACTION_deviceGoToSleep = 1;
    int TRANSACTION_isUninstallableSystemApp = 2;
    int TRANSACTION_uninstallSystemApp = 3;

    void deviceGoToSleep(long time) throws RemoteException;

    boolean isUninstallableSystemApp(String packageName) throws RemoteException;

    void uninstallSystemApp(String packageName, int flags) throws RemoteException;

    abstract class Stub extends Binder implements INothingService {

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static INothingService asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin instanceof INothingService) {
                return (INothingService) iin;
            }
            return new Proxy(obj);
        }

        @Override
        public IBinder asBinder() {
            return this;
        }

        @Override
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags)
                throws RemoteException {
            switch (code) {
                case INTERFACE_TRANSACTION: {
                    reply.writeString(DESCRIPTOR);
                    return true;
                }
                case TRANSACTION_deviceGoToSleep: {
                    data.enforceInterface(DESCRIPTOR);
                    long time = data.readLong();
                    deviceGoToSleep(time);
                    reply.writeNoException();
                    return true;
                }
                case TRANSACTION_isUninstallableSystemApp: {
                    data.enforceInterface(DESCRIPTOR);
                    String packageName = data.readString();
                    boolean result = isUninstallableSystemApp(packageName);
                    reply.writeNoException();
                    reply.writeBoolean(result);
                    return true;
                }
                case TRANSACTION_uninstallSystemApp: {
                    data.enforceInterface(DESCRIPTOR);
                    String packageName = data.readString();
                    int uninstallFlags = data.readInt();
                    uninstallSystemApp(packageName, uninstallFlags);
                    reply.writeNoException();
                    return true;
                }
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements INothingService {
            private final IBinder mRemote;

            Proxy(IBinder remote) {
                mRemote = remote;
            }

            @Override
            public IBinder asBinder() {
                return mRemote;
            }

            @Override
            public void deviceGoToSleep(long time) throws RemoteException {
                Parcel data = Parcel.obtain();
                Parcel reply = Parcel.obtain();
                try {
                    data.writeInterfaceToken(DESCRIPTOR);
                    data.writeLong(time);
                    mRemote.transact(TRANSACTION_deviceGoToSleep, data, reply, 0);
                    reply.readException();
                } finally {
                    reply.recycle();
                    data.recycle();
                }
            }

            @Override
            public boolean isUninstallableSystemApp(String packageName) throws RemoteException {
                Parcel data = Parcel.obtain();
                Parcel reply = Parcel.obtain();
                try {
                    data.writeInterfaceToken(DESCRIPTOR);
                    data.writeString(packageName);
                    mRemote.transact(TRANSACTION_isUninstallableSystemApp, data, reply, 0);
                    reply.readException();
                    return reply.readBoolean();
                } finally {
                    reply.recycle();
                    data.recycle();
                }
            }

            @Override
            public void uninstallSystemApp(String packageName, int flags) throws RemoteException {
                Parcel data = Parcel.obtain();
                Parcel reply = Parcel.obtain();
                try {
                    data.writeInterfaceToken(DESCRIPTOR);
                    data.writeString(packageName);
                    data.writeInt(flags);
                    mRemote.transact(TRANSACTION_uninstallSystemApp, data, reply, 0);
                    reply.readException();
                } finally {
                    reply.recycle();
                    data.recycle();
                }
            }
        }
    }
}
