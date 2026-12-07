package gbc.sa.warehouse.printer

import android.os.Binder
import android.os.IBinder
import android.os.IInterface
import android.os.Parcel
import android.os.RemoteException

interface ILinePrintService : IInterface {

    @Throws(RemoteException::class)
    fun execute(aInputStr: String): String

    @Throws(RemoteException::class)
    fun addLinePrintListener(aListener: ILinePrintListener?)

    @Throws(RemoteException::class)
    fun removeLinePrintListener(aListener: ILinePrintListener?)

    abstract class Stub : Binder(), ILinePrintService {
        companion object {
            private const val DESCRIPTOR = "com.intermec.print.service.ILinePrintService"
            const val TRANSACTION_execute = 1
            const val TRANSACTION_addLinePrintListener = 2
            const val TRANSACTION_removeLinePrintListener = 3

            fun asInterface(obj: IBinder): ILinePrintService? {
                if (obj == null) return null
                val iin = obj.queryLocalInterface(DESCRIPTOR)
                return if (iin == null || iin !is ILinePrintService) {
                    Proxy(obj)
                } else iin
            }
        }

        init {
            attachInterface(this, DESCRIPTOR)
        }

        override fun asBinder(): IBinder = this

        @Throws(RemoteException::class)
        override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
            when (code) {
                TRANSACTION_execute -> {
                    data.enforceInterface(DESCRIPTOR)
                    val _result = execute(data.readString() ?: "")
                    reply?.writeNoException()
                    reply?.writeString(_result)
                    return true
                }
                TRANSACTION_addLinePrintListener -> {
                    data.enforceInterface(DESCRIPTOR)
                    addLinePrintListener(ILinePrintListener.Stub.asInterface(data.readStrongBinder()))
                    reply?.writeNoException()
                    return true
                }
                TRANSACTION_removeLinePrintListener -> {
                    data.enforceInterface(DESCRIPTOR)
                    removeLinePrintListener(ILinePrintListener.Stub.asInterface(data.readStrongBinder()))
                    reply?.writeNoException()
                    return true
                }
                INTERFACE_TRANSACTION -> {
                    reply?.writeString(DESCRIPTOR)
                    return true
                }
                else -> return super.onTransact(code, data, reply, flags)
            }
        }

        private class Proxy(private val mRemote: IBinder) : ILinePrintService {
            override fun asBinder(): IBinder = mRemote

            private fun getInterfaceDescriptor(): String = Stub.DESCRIPTOR

            @Throws(RemoteException::class)
            override fun execute(aInputStr: String): String {
                val _data = Parcel.obtain()
                val _reply = Parcel.obtain()
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR)
                    _data.writeString(aInputStr)
                    mRemote.transact(Stub.TRANSACTION_execute, _data, _reply, 0)
                    _reply.readException()
                    return _reply.readString() ?: ""
                } finally {
                    _reply.recycle()
                    _data.recycle()
                }
            }

            @Throws(RemoteException::class)
            override fun addLinePrintListener(aListener: ILinePrintListener?) {
                val _data = Parcel.obtain()
                val _reply = Parcel.obtain()
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR)
                    _data.writeStrongBinder(aListener?.asBinder())
                    mRemote.transact(Stub.TRANSACTION_addLinePrintListener, _data, _reply, 0)
                    _reply.readException()
                } finally {
                    _reply.recycle()
                    _data.recycle()
                }
            }

            @Throws(RemoteException::class)
            override fun removeLinePrintListener(aListener: ILinePrintListener?) {
                val _data = Parcel.obtain()
                val _reply = Parcel.obtain()
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR)
                    _data.writeStrongBinder(aListener?.asBinder())
                    mRemote.transact(Stub.TRANSACTION_removeLinePrintListener, _data, _reply, 0)
                    _reply.readException()
                } finally {
                    _reply.recycle()
                    _data.recycle()
                }
            }
        }
    }
}
