package com.nur.tunnel.utils;

import android.os.AsyncTask;

import com.nur.tunnel.activities.OpenVPNClient;

public class SpinnerLoadingAsync extends AsyncTask<Void, Void, Boolean> {

    private SpinnerLoadingAsync.OnSpinnerLoadingListener Listener;

    private OpenVPNClient context;

    public SpinnerLoadingAsync(OpenVPNClient context) {
        this.context = context;
    }

    public void setSpinnerLoadingListener(OnSpinnerLoadingListener OnSpinnerLoadingListener) {
        Listener = OnSpinnerLoadingListener;
    }

    @Override
    protected Boolean doInBackground(Void[] p1) {
        ;
        // TODO: Implement this method
        return true;
    }

    @Override
    protected void onPostExecute(Boolean result) {
        if (result) {
            Listener.onSpinnerLoaded();
        }
        // TODO: Implement this method
        super.onPostExecute(result);
    }

    public interface OnSpinnerLoadingListener {
        void onSpinnerLoaded();
    }
}
