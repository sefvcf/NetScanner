
package com.droid.netscanner;

import android.app.Activity;
import android.content.Context;
import android.net.wifi.WifiManager;
import android.net.wifi.ScanResult;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.*;

public class MainActivity extends Activity {
    private TextView tv;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle("NetScanner");
        tv = new TextView(this);
        tv.setPadding(20,20,20,20); tv.setTextSize(11);
        tv.setBackgroundColor(0xFF0D1117); tv.setTextColor(0xFFE6EDF3);
        setContentView(tv);
        loadNetInfo();
    }

    private void loadNetInfo() {
        StringBuilder sb = new StringBuilder("===== 网络信息 =====\n\n");
        try {
            Enumeration<NetworkInterface> nis = NetworkInterface.getNetworkInterfaces();
            while (nis.hasMoreElements()) {
                NetworkInterface ni = nis.nextElement();
                sb.append("接口: ").append(ni.getName()).append("\n");
                sb.append("  MAC: ");
                byte[] mac = ni.getHardwareAddress();
                if (mac != null) {
                    for (byte b : mac) sb.append(String.format("%02X:", b));
                    sb.setLength(sb.length()-1);
                } else sb.append("N/A");
                sb.append("\n  IP: ");
                Enumeration<InetAddress> addrs = ni.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    sb.append(addr.getHostAddress()).append(" ");
                }
                sb.append("\n\n");
            }
        } catch (Exception e) {
            sb.append("错误: ").append(e.getMessage());
        }

        try {
            WifiManager wm = (WifiManager) getApplicationContext()
                .getSystemService(Context.WIFI_SERVICE);
            if (wm != null && wm.isWifiEnabled()) {
                sb.append("WiFi: ").append(wm.getConnectionInfo().getSSID()).append("\n");
                sb.append("信号: ").append(wm.getConnectionInfo().getRssi()).append(" dBm\n");
                if (Build.VERSION.SDK_INT >= 23) {
                    List<ScanResult> results = wm.getScanResults();
                    sb.append("\n附近网络 (").append(results.size()).append("):\n");
                    int count = 0;
                    for (ScanResult r : results) {
                        if (count++ > 20) break;
                        sb.append("  ").append(r.SSID)
                          .append(" (").append(r.BSSID).append(")")
                          .append(" ").append(r.level).append("dBm\n");
                    }
                }
            }
        } catch (Exception e) {
            sb.append("\nWiFi错误: ").append(e.getMessage());
        }
        tv.setText(sb.toString());
    }
}
