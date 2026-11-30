package com.nur.tunnel.activities;

import android.app.Application;
import android.content.Context;

import com.nur.tunnel.interfaces.OnByteCountListener;
import com.tencent.mmkv.MMKV;

import org.mvpntunneldup.ovpnv2ray.R;

import supremedev.v2ray.V2rayController;

public class OpenVPNApplication extends Application {
    public static Context context;

    private static OnByteCountListener mOnByCountListener;

    public static void setByteCountListener(OnByteCountListener OnByCountListener) {
        mOnByCountListener = OnByCountListener;
    }

    public static void updateByteCount(long in, long out) {
        mOnByCountListener.onByteCount(in, out);
    }

    public static String resString(int res_id) {
        return context.getString(res_id);
    }

    public void onCreate() {
        super.onCreate();
        context = getApplicationContext();
        V2rayController.init(this, R.drawable.ic_app_icona, "5G SUPER NET");
        MMKV.initialize(this);
    }


}
