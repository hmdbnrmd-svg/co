package supremedev.v2ray

import android.content.Context
import android.util.Log
import com.tencent.mmkv.MMKV
import com.v2ray.ang.util.AngConfigManager
import com.v2ray.ang.util.MmkvManager
import com.v2ray.ang.util.MmkvManager.KEY_SELECTED_SERVER
import com.v2ray.ang.util.Utils


object V2ray2Json {
    private val mainStorage by lazy {
        MMKV.mmkvWithID(
            MmkvManager.ID_MAIN,
            MMKV.MULTI_PROCESS_MODE
        )
    }

    @JvmStatic
    fun convert(context: Context, v2ray: String): String {
        if (v2ray.isEmpty()) {
            return ""
        }
        if (!(v2ray.startsWith("vmess://") || v2ray.startsWith("vless://") || v2ray.startsWith("trojan://") ||
                    v2ray.startsWith("ss://") || v2ray.startsWith("socks://") || v2ray.startsWith("wireguard://"))
        ) {
            return v2ray
        }

        try {
            MmkvManager.removeServer(mainStorage?.decodeString(KEY_SELECTED_SERVER).toString())
            importBatchConfig(v2ray)
            val guid = mainStorage?.decodeString(MmkvManager.KEY_SELECTED_SERVER) ?: return ""
            return AngConfigManager.shareFullContent2Clipboard(context, guid)
        } catch (e: Exception) {
            Log.e("Supreme", e.toString())
        }
        return ""
    }

    private fun importBatchConfig(server: String?, subid: String = "") {
        var count = AngConfigManager.importBatchConfig(server, subid)
        if (count <= 0) {
            count = AngConfigManager.importBatchConfig(Utils.decode(server!!), subid)
        }
        if (count > 0) {
            // toast(R.string.toast_success)
//            mainViewModel.reloadServerList()
        } else {

        }
    }
}
