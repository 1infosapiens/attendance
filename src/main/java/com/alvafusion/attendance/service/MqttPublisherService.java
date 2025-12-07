package com.alvafusion.attendance.service;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.List;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.alvafusion.attendance.model.Device;
import com.alvafusion.attendance.model.GenericRequest;
import com.alvafusion.attendance.model.HeartBeat;
import com.alvafusion.attendance.model.OrganisationMember;
import com.alvafusion.attendance.model.UserEnrolRequest;
import com.alvafusion.attendance.model.UserEnrolRequest.UserInfo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service

public class MqttPublisherService {

    @Autowired
    @Value("${mqtt.server}")
        String mqttServer;

    @Autowired
    @Value("${file.upload-dir}")

    String uploadDir;
    private final MessageChannel mqttOutboundChannel;

    public MqttPublisherService(MessageChannel mqttOutboundChannel) {
        this.mqttOutboundChannel = mqttOutboundChannel;
    }

    public void publish(String topic, GenericRequest payloads) {
        ObjectMapper objectMapper = new ObjectMapper();
        String payload;

        try {
            payload = objectMapper.writeValueAsString(payloads);
            Message<String> message = MessageBuilder.withPayload(payload)
                    .setHeader("mqtt_topic", topic)
                    .build();
            mqttOutboundChannel.send(message);
            System.err.println(payload);

        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    public void publish(String topic, HeartBeat payloads) {
        ObjectMapper objectMapper = new ObjectMapper();
        String payload;

        try {
            payload = objectMapper.writeValueAsString(payloads);
            Message<String> message = MessageBuilder.withPayload(payload)
                    .setHeader("mqtt_topic", topic)
                    .build();
            mqttOutboundChannel.send(message);
            System.err.println(payload);

        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    public static String hashWithMD5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error initializing MD5 algorithm", e);
        }
    }

    public static String convertToBase64(MultipartFile file) throws IOException {
        byte[] fileContent = file.getBytes();
        return Base64.getEncoder().encodeToString(fileContent);
    }

    public String write(MultipartFile file) {
        String fileName = System.currentTimeMillis() + ".jpeg" ;
        Path filepath = Paths.get(uploadDir, fileName);

        try (OutputStream os = Files.newOutputStream(filepath)) {
            os.write(file.getBytes());
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return fileName;
    }



      public  String convertBase64ToFile(String base64String) throws IOException {
        // Decode the Base64 string into bytes"data:image/jpeg;base64,"+
        byte[] decodedBytes = Base64.getDecoder().decode(base64String);
        String fileName = System.currentTimeMillis() + ".jpeg";

        // Write the decoded bytes to the file
        try (FileOutputStream fos = new FileOutputStream(uploadDir+fileName)) {
            fos.write(decodedBytes);
        }
        return fileName;
    }


    public  String convertBase64ToFile(OrganisationMember member) throws IOException {
        // Decode the Base64 string into bytes"data:image/jpeg;base64,"+
        byte[] decodedBytes = Base64.getDecoder().decode(member.getFile64());
        String fileName = member.getOtherNames().replaceAll(" ", "-")+"-" + System.currentTimeMillis() + ".jpeg";

        // Write the decoded bytes to the file
        try (FileOutputStream fos = new FileOutputStream(uploadDir+fileName)) {
            fos.write(decodedBytes);
        }
        member.setImageToStore(fileName);
        return fileName;
    }

    public void publishToAllDevices(List<Device> devices, OrganisationMember organisationMember)
            throws MqttException, JsonProcessingException {
        try (MqttClient client = new MqttClient(mqttServer, MqttClient.generateClientId())) {

            for (Device device : devices) {
                client.connect();
                UserEnrolRequest userEnrolRequest = new UserEnrolRequest(organisationMember); // clone or build new
                                                                                              // instance
               // userEnrolRequest.setDeviceId(device.getDeviceId());
                userEnrolRequest.setRequestType("addUser");
                userEnrolRequest.setUserId(String.valueOf(organisationMember.getId()));
                userEnrolRequest.setUserSex(0);
                userEnrolRequest
                        .setUserName(organisationMember.getOtherNames() + " " + organisationMember.getSurname());
                UserEnrolRequest.UserInfo info = new UserInfo();
                info.setName(organisationMember.getOtherNames() + " " + organisationMember.getSurname());
                userEnrolRequest.setImageContent("data:image/jpeg;base64,"+organisationMember.getFile64());
                userEnrolRequest.setUserInfo(info);
                userEnrolRequest.setPass(MqttPublisherService.hashWithMD5(device.getPassword()));
                userEnrolRequest.setRequestId(System.currentTimeMillis());
                userEnrolRequest.setImageType("image");
                MqttMessage message = new MqttMessage(
                        new ObjectMapper().writeValueAsString(userEnrolRequest).getBytes());

                client.publish("kkk/ack/" + device.getDeviceId(), message);

                System.out.println("[MQTT PUBLISH] Sent successfully to topic: " + "kkk/ack/" + device.getDeviceId());
                client.disconnect();

            }
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

}
