package gbc.sa.warehouse.printer

import android.os.Binder
import android.os.IBinder
import android.os.IInterface
import android.os.Parcel
import android.os.RemoteException

interface ILinePrintListener : IInterface {

    @Throws(RemoteException::class)
    fun handleEvent(aJSONStr: String)

    abstract class Stub : Binder(), ILinePrintListener {
        companion object {
            private const val DESCRIPTOR = "com.intermec.print.service.ILinePrintListener"
            const val TRANSACTION_handleEvent = 1

            fun asInterface(obj: IBinder): ILinePrintListener? {
                if (obj == null) return null
                val iin = obj.queryLocalInterface(DESCRIPTOR)
                return if (iin == null || iin !is ILinePrintListener) {
                    Proxy(obj)
                } else iin
            }
        }

        init {
            attachInterface(this, DESCRIPTOR)
        }

        override fun asBinder(): IBinder = this

//        override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
//            return super.onTransact(code, data, reply, flags)
//        }
        @Throws(RemoteException::class)
        override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
            when (code) {
                TRANSACTION_handleEvent -> {
                    data.enforceInterface(DESCRIPTOR)
                    handleEvent(data.readString() ?: "")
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

        private class Proxy(private val mRemote: IBinder) : ILinePrintListener {
            override fun asBinder(): IBinder = mRemote

            private fun getInterfaceDescriptor(): String = Stub.DESCRIPTOR

            @Throws(RemoteException::class)
            override fun handleEvent(aJSONStr: String) {
                val _data = Parcel.obtain()
                val _reply = Parcel.obtain()
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR)
                    _data.writeString(aJSONStr)
                    mRemote.transact(Stub.TRANSACTION_handleEvent, _data, _reply, 0)
                    _reply.readException()
                } finally {
                    _reply.recycle()
                    _data.recycle()
                }
            }
        }
    }
}
