package com.alvafusion.attendance.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.paho.mqttv5.client.IMqttToken;
import org.eclipse.paho.mqttv5.client.MqttCallback;
import org.eclipse.paho.mqttv5.client.MqttClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.client.MqttDisconnectResponse;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.eclipse.paho.mqttv5.common.MqttMessage;
import org.eclipse.paho.mqttv5.common.packet.MqttProperties;

import com.alvafusion.attendance.model.SetTimeRequest;
import com.google.gson.Gson;

public class JavaDemoMQTTV {

    public static void main(String[] args) {
    //enableHotspot("SiringAP", "alertIQ121");
    }


    public static List<String> getWifiInterfaces() {
        List<String> wifiInterfaces = new ArrayList<>();
        try {
            // Execute nmcli to list devices
            Process process = Runtime.getRuntime().exec("nmcli -t -f DEVICE,TYPE device status");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

            String line;
            while ((line = reader.readLine()) != null) {
                // nmcli output format: DEVICE:TYPE:STATE:CONNECTION
                // Example: wlan0:wifi:disconnected:--
                String[] parts = line.split(":");
                if (parts.length >= 2 && "wifi".equalsIgnoreCase(parts[1])) {
                    wifiInterfaces.add(parts[0]);
                }
            }
            process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return wifiInterfaces;
    }

   
    public static void enableHotspot(String ssid, String password) {
        String command = String.format(
            "nmcli dev wifi hotspot ssid \"%s\" password \"%s\" ifname wlo1",
            ssid, password
        );

        try {
            Process process = Runtime.getRuntime().exec(new String[]{"bash","-c", command});
            process.waitFor();
            System.out.println("Hotspot started: " + ssid);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
