package com.nur.tunnel.fragment;

import android.app.Fragment;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import com.nur.tunnel.adapter.Adapter.LogAdapter;
import com.nur.tunnel.service.OpenVPNService;
import com.nur.tunnel.service.OpenVPNService.LocalBinder;
import com.nur.tunnel.service.OpenVPNService.LogMsg;

import org.mvpntunneldup.ovpnv2ray.R;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;

public class LogFragment extends Fragment implements OpenVPNService.EventReceiver {
    private OpenVPNService mBoundService = null;
    private View v;
    private ListView logView;
    private ArrayList<OpenVPNService.LogMsg> listLog;
    private LogAdapter adapter;
    private ServiceConnection mConnection = new ServiceConnection() {
        public void onServiceConnected(ComponentName className, IBinder service) {
            mBoundService = ((LocalBinder) service).getService();
            mBoundService.client_attach(LogFragment.this);
            post_bind();
        }

        public void onServiceDisconnected(ComponentName className) {
            mBoundService = null;
        }
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        // TODO: Implement this method
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(false);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        v = LayoutInflater.from(getActivity()).inflate(R.layout.log_activity, null);
        logView = (ListView) findViewById(R.id.log_list);
        listLog = new ArrayList<LogMsg>();
        adapter = new LogAdapter(getActivity(), listLog);
        logView.setAdapter(adapter);
        //logView.setOnItemLongClickListener(this);
        doBindService();
        // TODO: Implement this method
        return v;
    }

    @Override
    public void log(LogMsg lm) {

        listLog.add(lm);
        adapter.notifyDataSetChanged();
        logView.post(new Runnable() {

            @Override
            public void run() {
                logView.smoothScrollToPosition(listLog.size() - 1);
                // TODO: Implement this method
            }


        });
        // TODO: Implement this method

    }

    @Override
    public PendingIntent get_configure_intent(int i) {
        // TODO: Implement this method
        return null;
    }

    @Override
    public void event(OpenVPNService.EventMsg eventMsg) {
        // TODO: Implement this method
    }

    protected void post_bind() {
        ArrayDeque<LogMsg> log_hist = mBoundService.log_history();
        if (log_hist != null) {
            Iterator<LogMsg> it = log_hist.iterator();
            while (it.hasNext()) {
                listLog.add(it.next());
                adapter.notifyDataSetChanged();
            }
        }
        // TODO: Implement this method

    }

    @Override
    public void onDestroy() {
        try {
            doUnbindService();
        } catch (Exception e) {

        }
        // TODO: Implement this method
        super.onDestroy();
    }

    protected void doBindService() {
        getActivity().bindService(new Intent(getActivity(), OpenVPNService.class).setAction(OpenVPNService.ACTION_BIND), this.mConnection, 65);
    }

    protected void doUnbindService() {

        if (this.mBoundService != null) {
            this.mBoundService.client_detach(this);
            getActivity().unbindService(this.mConnection);
            this.mBoundService = null;
        }

    }

    private View findViewById(int id) {
        return v.findViewById(id);
    }
}
