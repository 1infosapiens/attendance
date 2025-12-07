package com.alvafusion.attendance.service;

import java.time.Instant;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

import org.eclipse.paho.mqttv5.client.IMqttToken;
import org.eclipse.paho.mqttv5.client.MqttCallback;
import org.eclipse.paho.mqttv5.client.MqttClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.client.MqttDisconnectResponse;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.eclipse.paho.mqttv5.common.MqttMessage;
import org.eclipse.paho.mqttv5.common.packet.MqttProperties;

import com.alvafusion.attendance.model.Gabby;
import com.alvafusion.attendance.model.SetTimeRequest;
import com.google.gson.Gson;

public class JavaDemoMQTTV3 {

public static void main(String[] args) {
    String ga ="09:00";
    System.err.println(LocalTime.parse(ga));
        String broker = "tcp://192.168.1.2:1883";
        String clientId = "demo_client";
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
         String messages = String.format("""
         {"pass":"e10adc3949ba59abbe56e057f20f883e","request_type":"addUser","request_id":17544336,"deviceid":"H010001190E0100010555","user_id":"19","user_name":"Gabby","image_content":%s,"image_type":"image","user_info":{"name":"Gabby","phone_number":"025666"},"user_sex":0}
         """,Gabby.getGabby());
         String messages2 = String.format("""
         {"pass":"e10adc3949ba59abbe56e057f20f883e","request_type":"addUser","request_id":9999,"deviceid":"H010001172B0100010208","user_id":"19","user_name":"Gabby","image_content":%s,"image_type":"image","user_info":{"name":"Gabby","phone_number":"025666"},"user_sex":0}
         """,Gabby.getGabby());
              MqttMessage message = new MqttMessage(messages.getBytes());
            MqttMessage message2 = new MqttMessage(messages2.getBytes());
            message.setQos(pubQos);
            client.publish("kkk/ack/H010001190E0100010555", message);
            client.publish("kkk/ack/H010001172B0100010208", message2);

      //     client.disconnect();
        //client.close();

        } catch (MqttException e) {
            e.printStackTrace();
        }
    }


    
}
