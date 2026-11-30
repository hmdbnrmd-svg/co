package com.nur.tunnel.thread;


import android.content.Context;

import com.nur.tunnel.service.SocksDNSService;
import com.nur.tunnel.service.vpn.TunnelManagerHelper;
import com.nur.tunnel.utils.ConfigUtil;
import com.nur.tunnel.utils.VPNUtil;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;

import io.michaelrocks.paranoid.Obfuscate;

@Obfuscate
public class DNSTunnelThread extends Thread {

    private static final String DNS_BIN = "liboglangyan";
    public static SocksListener socksListener;
    private Context mContext;
    private Process dnsProcess;
    private File filedns;

    public DNSTunnelThread(Context context) {
        mContext = context;
    }

    public static void setSocksListener(SocksListener socksListener2) {
        socksListener = socksListener2;
    }

    @Override
    public void run() {
        try {


            StringBuilder cmd1 = new StringBuilder();
            String a = mContext.getApplicationInfo().nativeLibraryDir;
            filedns = new File(a, DNS_BIN + ".so");
            ConfigUtil config = new ConfigUtil(mContext);
            String content = config.getUDPConfig();
            JSONObject jo = new JSONObject(content);
            String server = jo.getString("server").replace("[host]", config.getSSHHost()).split(":")[0];
            InetAddress[] inetAddressArr = new InetAddress[0];
            try {
                inetAddressArr = InetAddress.getAllByName(server);
            } catch (UnknownHostException e2) {
                e2.printStackTrace();
            }
            try {
                server = getIPv4Addresses(inetAddressArr).getHostAddress();
            } catch (Exception e) {
            }
            jo.put("server", server + ":" + jo.getString("server").split(":")[1]);
            content = jo.toString();
            config.setSSHHost(server);
            File fileConf = makeConfig(mContext.getFilesDir(), content);
            cmd1.append(filedns.getCanonicalPath());
            cmd1.append(" -c " + fileConf.getPath() + " client");
            dnsProcess = Runtime.getRuntime().exec(cmd1.toString());
            socksListener.addStatus("Waiting for UDP response");
            StreamGobbler.OnLineListener onLineListener = new StreamGobbler.OnLineListener() {
                @Override
                public void onLine(String log) {

                    // socksListener.addStatus(log);
                    if (log.contains("Connected")) {

                        //  VpnStatus.logInfo("Connection Established");
                        socksListener.startSocksOpenVPN();
                        SocksDNSService.startmanager();
                    }
                    if (log.contains("UDP running")) {
                        socksListener.addStatus("UDP is running");
                        //   VpnStatus.logInfo("UDP running");
                    }
                    if (log.contains("auth error")) {
                        //    VpnStatus.logInfo("Invalid authentication!");
                        socksListener.addStatus("Invalid Authentication!");
                        socksListener.stopSocksOpenVPN();
                        TunnelManagerHelper.stopSocksHttp(mContext);
                    }
                    if (log.contains("exiting")) {
                        socksListener.stopSocksOpenVPN();
                        TunnelManagerHelper.stopSocksHttp(mContext);
                    }
                    if (log.contains("unknown command")) {
                        socksListener.stopSocksOpenVPN();
                        TunnelManagerHelper.stopSocksHttp(mContext);
                    }
                }
            };
            StreamGobbler stdoutGobbler = new StreamGobbler(dnsProcess.getInputStream(), onLineListener);
            StreamGobbler stderrGobbler = new StreamGobbler(dnsProcess.getErrorStream(), onLineListener);
            stdoutGobbler.start();
            stderrGobbler.start();

            dnsProcess.waitFor();
        } catch (IOException | InterruptedException e) {
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void interrupt() {
        if (dnsProcess != null) {
            socksListener.addStatus("Disconnected");
            dnsProcess.destroy();
        }


        try {
            if (filedns != null)
                VPNUtil.killProcess(filedns);
        } catch (Exception e) {
        }

        dnsProcess = null;
        filedns = null;
        super.interrupt();
    }

    private Inet4Address getIPv4Addresses(InetAddress[] inetAddressArr) {
        for (InetAddress inetAddress : inetAddressArr) {
            if (inetAddress instanceof Inet4Address) {
                return (Inet4Address) inetAddress;
            }
        }
        return null;
    }

    private File makeConfig(File fileDir, String content) throws FileNotFoundException, IOException {
        File f = new File(fileDir, "udpconfig.json");
        if (f.exists()) {
            f.delete();
        }
        VPNUtil.saveTextFile(f, content);
        File cache = new File(fileDir, "udpconfig.json");
        if (!cache.exists()) {
            try {
                cache.createNewFile();
            } catch (Exception e) {
            }
        }
        return f;
    }

    public interface SocksListener {
        void startSocksOpenVPN();

        void addStatus(String log);

        void stopSocksOpenVPN();

    }

}
