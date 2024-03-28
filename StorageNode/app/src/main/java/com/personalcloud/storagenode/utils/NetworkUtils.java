package com.personalcloud.storagenode.utils;

import java.net.Inet4Address;
import java.net.NetworkInterface;
import java.util.Collections;

public class NetworkUtils {

    public static String getIPAddress() {

        try {

            for (NetworkInterface networkInterface :
                    Collections.list(NetworkInterface.getNetworkInterfaces())) {

                for (java.net.InetAddress inetAddress :
                        Collections.list(networkInterface.getInetAddresses())) {

                    if (!inetAddress.isLoopbackAddress()
                            && inetAddress instanceof Inet4Address) {

                        return inetAddress.getHostAddress();
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "Not Connected";
    }

}