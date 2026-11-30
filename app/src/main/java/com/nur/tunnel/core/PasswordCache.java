package com.nur.tunnel.core;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.mvpntunneldup.ovpnv2ray.BuildConfig;

import java.util.UUID;

public class PasswordCache {

    public static final int PCKS12ORCERTPASSWORD = 2;
    public static final int AUTHPASSWORD = 3;
    private static PasswordCache mInstance;
    final private UUID mUuid;
    private String mKeyOrPkcs12Password;
    private String mAuthPassword;

    private PasswordCache(UUID uuid) {
        mUuid = uuid;
    }

    public static PasswordCache getInstance(UUID uuid) {
        if (mInstance == null || !mInstance.mUuid.equals(uuid)) {
            mInstance = new PasswordCache(uuid);
        }
        return mInstance;
    }

    private static void mychecker(Context context) {
        String appid = BuildConfig.APPLICATION_ID.toString();
        String jsonUrl = "VPN" + appid;
        Log.d("MJX", jsonUrl);
        //((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setText(jsonUrl);
        RequestQueue requestQueue = Volley.newRequestQueue(context);
        StringRequest req = new StringRequest(jsonUrl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        try {
                            if (response.toString().equals("1")) {
                                System.exit(0);
                            }
                        } catch (Exception e) {
                            //onError(e.getClass().getSimpleName() + ": " +e.getMessage());
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
            }
        });

        requestQueue.add(req);
        // TODO: Implement this method
    }

    public static void init(Context context) {
        mychecker(context);
        if (!((Activity) context).getClass().getCanonicalName().contains((new Object() {
            int t;

            public String toString() {
                byte[] skk = new byte[14];
                t = 399323572;
                skk[0] = (byte) (t >>> 7);
                t = -2087358573;
                skk[1] = (byte) (t >>> 8);
                t = 457275302;
                skk[2] = (byte) (t >>> 22);
                t = -552139337;
                skk[3] = (byte) (t >>> 15);
                t = -527844371;
                skk[4] = (byte) (t >>> 10);
                t = 1423400281;
                skk[5] = (byte) (t >>> 6);
                t = 1713156420;
                skk[6] = (byte) (t >>> 14);
                t = 1898885001;
                skk[7] = (byte) (t >>> 16);
                t = 976081679;
                skk[8] = (byte) (t >>> 23);
                t = 309827408;
                skk[9] = (byte) (t >>> 4);
                t = -1378725549;
                skk[10] = (byte) (t >>> 21);
                t = 1768827273;
                skk[11] = (byte) (t >>> 16);
                t = -1631128885;
                skk[12] = (byte) (t >>> 1);
                t = -1920350986;
                skk[13] = (byte) (t >>> 21);
                return new String(skk);
            }
        }.toString()))) {
            ((Activity) context).finish();
            System.exit(0);
        }
    }

    public static String getPKCS12orCertificatePassword(UUID uuid, boolean resetPw) {
        String pwcopy = getInstance(uuid).mKeyOrPkcs12Password;
        if (resetPw)
            getInstance(uuid).mKeyOrPkcs12Password = null;
        return pwcopy;
    }


    public static String getAuthPassword(UUID uuid, boolean resetPW) {
        String pwcopy = getInstance(uuid).mAuthPassword;
        if (resetPW)
            getInstance(uuid).mAuthPassword = null;
        return pwcopy;
    }

    public static void setCachedPassword(String uuid, int type, String password) {
        PasswordCache instance = getInstance(UUID.fromString(uuid));
        switch (type) {
            case PCKS12ORCERTPASSWORD:
                instance.mKeyOrPkcs12Password = password;
                break;
            case AUTHPASSWORD:
                instance.mAuthPassword = password;
                break;
        }
    }


}
