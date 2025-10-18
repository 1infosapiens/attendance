package com.alvafusion.attendance.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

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
        String broker = "tcp://192.168.1.2:1883";
        String clientId = "demo_client34";
        String[] topic = {"kkk/H010001190E0100010555",
"kkk/H010001172B0100010208"};
        int subQos = 1;
        int pubQos = 1;
        String msg = "Hello MQTT";

        try {
            MqttClient client = new MqttClient(broker, clientId);
            MqttConnectionOptions options = new MqttConnectionOptions();

            client.setCallback(
                new MqttCallback() {
                public void connectComplete(boolean reconnect, String serverURI) {
                    System.out.println("connected to: " + serverURI);
                }

                public void disconnected(MqttDisconnectResponse disconnectResponse) {
                    System.out.println("disconnected: " + disconnectResponse.getReasonString());
                }

                public void deliveryComplete(IMqttToken token) {
                    System.out.println("deliveryComplete: " + token.isComplete());
                }

                public void messageArrived(String topic, MqttMessage message) throws Exception {
                    System.out.println("topic: " + topic);
                    System.out.println("qos: " + message.getQos());
                    System.out.println("message content: " + new String(message.getPayload()));
                }

             

                @Override
                public void mqttErrorOccurred(MqttException exception) {
                    // TODO Auto-generated method stub
                    throw new UnsupportedOperationException("Unimplemented method 'mqttErrorOccurred'");
                }

                @Override
                public void authPacketArrived(int reasonCode, MqttProperties properties) {
                    // TODO Auto-generated method stub
                    throw new UnsupportedOperationException("Unimplemented method 'authPacketArrived'");
                }
            });

            client.connect(options);

            client.subscribe(topic[0], subQos);
            client.subscribe(topic[1], subQos);

       
    SetTimeRequest setTimeRequest = new SetTimeRequest();
            setTimeRequest.setRequestId(System.currentTimeMillis());
            setTimeRequest.setPass(MqttPublisherService.hashWithMD5("123456"));
            setTimeRequest.setSetDevTime(Instant.now().plus(1,ChronoUnit.DAYS).getEpochSecond());
            setTimeRequest.setRequestType("setDevTime");
            
         Gson gson = new Gson();
         String messages = gson.toJson(setTimeRequest);
         System.err.println(messages);
              MqttMessage message = new MqttMessage(messages.getBytes());
            message.setQos(pubQos);
            client.publish("kkk/ack/H010001190E0100010555", message);
            client.publish("kkk/ack/H010001172B0100010208", message);

          // client.disconnect();
            //client.close();

        } catch (MqttException e) {
            e.printStackTrace();
        }
    }

}
