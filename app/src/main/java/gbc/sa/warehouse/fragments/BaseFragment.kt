package gbc.sa.warehouse.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment

abstract class BaseFragment : Fragment()
{
    var activity: AppCompatActivity? = null
    abstract override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View?

    abstract fun initView()
    abstract fun onBack()
    fun loadFragmentMain(fragment: Fragment?, tag: String?) {
        val ft = requireFragmentManager().beginTransaction()
    //    ft.replace(R.id.frame_full, fragment!!, tag).commit()
    }

    fun loadFragmentFull(fragment1: Fragment?, tag: String?) {
        val ft = parentFragmentManager.beginTransaction()
//        ft.setCustomAnimations(
//            R.anim.slide_in,
//            R.anim.back_slide_in,
//            R.anim.slide_out,
//            R.anim.back_slide_out
//        )
       // ft.add(R.id.frame_full, fragment1!!, tag).addToBackStack(null).commit()
    }

//    fun loadFragmentFromBottom(fragment: Fragment?, tag: String?) {
//        if (fragmentManager != null) {
//            val transaction = fragmentManager!!.beginTransaction()
////            transaction.setCustomAnimations(
////                R.anim.slide_in_up,
////                R.anim.slide_out_down,
////                R.anim.slide_out_up,
////                R.anim.slide_in_down
////            )
//            transaction.add(R.id.frame_full, fragment!!, tag).addToBackStack(null).commit()
//        }
//    }
//
//    fun loadFragmentFullMain(fragment1: Fragment?, tag: String?) {
//        val ft = parentFragmentManager.beginTransaction()
//        ft.setCustomAnimations(
//            R.anim.slide_in,
//            R.anim.back_slide_in,
//            R.anim.slide_out,
//            R.anim.back_slide_out
//        )
//        ft.add(R.id.frame_main, fragment1!!, tag).addToBackStack(null).commit()
//    }
//
//    fun loadFragmentMainFromBottom(fragment: Fragment?, tag: String?) {
//        if (parentFragmentManager != null) {
//            val transaction = parentFragmentManager.beginTransaction()
//            transaction.setCustomAnimations(
//                R.anim.slide_in_up,
//                R.anim.slide_out_down,
//                R.anim.slide_out_up,
//                R.anim.slide_in_down
//            )
//            transaction.add(R.id.frame_main, fragment!!, tag).addToBackStack(null).commit()
//        }
//    }
//
    override fun onAttach(context: Context) {
        super.onAttach(context)
        activity = context as AppCompatActivity
    }
//
//    override fun onDetach() {
//        super.onDetach()
//        activity = null
//    }
//
//    fun showToast(msg_type: Int, msg: String?) {
//        val fragmentManager = parentFragmentManager
//        val tv = ToastDialogFrag(msg_type, msg)
//        if (fragmentManager != null) tv.show(fragmentManager, "TOAST")
//    }
}