package com.alvafusion.attendance.configuration;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.support.MessageBuilder;

import com.alvafusion.attendance.dto.FaceRecDTO;
import com.alvafusion.attendance.model.CameraAttendanceRecord;
import com.alvafusion.attendance.model.FaceResponse;
import com.alvafusion.attendance.model.GenericResponse;
import com.alvafusion.attendance.model.HeartBeat;
import com.alvafusion.attendance.model.SnapData;
import com.alvafusion.attendance.repository.DeviceRepository;
import com.alvafusion.attendance.repository.SettingRepository;
import com.alvafusion.attendance.repository.SnapDataRepository;
import com.alvafusion.attendance.service.FacialReconitionService;
import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class MqttConfig {

    private static final String CLIENT_ID = "spring-mqtt-listenerp";

    @Autowired
    private SnapDataRepository snapDataRepository;
    @Autowired
    private SettingRepository settingRepository;
    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    FacialReconitionService facialReconitionService;

    @Value("${mqtt.server}")
    private String mqttServer;

Logger logger = LoggerFactory.getLogger(getClass());
    @Bean
    public MqttPahoClientFactory mqttClientFactory() {
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        MqttConnectOptions options = new MqttConnectOptions();
        options.setServerURIs(new String[] { mqttServer });
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);
        options.setConnectionTimeout(10);
        factory.setConnectionOptions(options);
        return factory;
    }

    @Bean
    public MessageChannel mqttInputChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel mqttOutboundChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageProducer inbound(MqttPahoClientFactory mqttClientFactory) {
        List<String> topics = deviceRepository.findAll().stream()
                .map(device -> "kkk/" + device.getDeviceId())
                .collect(Collectors.toList());

        MqttPahoMessageDrivenChannelAdapter adapter = new MqttPahoMessageDrivenChannelAdapter(
                CLIENT_ID + "-sub", mqttClientFactory, topics.toArray(new String[0]));
        adapter.setOutputChannel(mqttInputChannel());
        adapter.setQos(1);
        return adapter;
    }

    @Bean
    @ServiceActivator(inputChannel = "mqttOutboundChannel")
    public MessageHandler outbound(MqttPahoClientFactory mqttClientFactory) {
        MqttPahoMessageHandler handler = new MqttPahoMessageHandler(CLIENT_ID + "-pub", mqttClientFactory);
        handler.setAsync(true);
        handler.setDefaultQos(1);
        handler.setDefaultTopic("kkk/ack/default");
        return handler;
    }

    @Bean
    @ServiceActivator(inputChannel = "mqttInputChannel")
    public MessageHandler handler() {
        return message -> {
            ObjectMapper objectMapper = new ObjectMapper();
            try {
                GenericResponse request = objectMapper.readValue(message.getPayload().toString(),
                        GenericResponse.class);

                if (request.getRespType() != null) {
                    if ("getSnapPicList".equals(request.getRespType())) {
                        Set<Integer> userIds = snapDataRepository.findBySnapTime(LocalDate.now().toString())
                                .stream().map(SnapData::getUserId).collect(Collectors.toSet());

                        List<SnapData> snapDatatoPut = new ArrayList<>();
                        CameraAttendanceRecord record = objectMapper.readValue(message.getPayload().toString(),
                                CameraAttendanceRecord.class);

                        record.getSnapList().forEach(e -> {
                            if (!userIds.contains(e.getUserId()) && e.getUserId() > 0) {
                                snapDatatoPut.add(e);
                                userIds.add(e.getUserId());
                            }
                        });

                        snapDataRepository.saveAll(snapDatatoPut);
                    } else if (request.getRespType().equalsIgnoreCase("faceRecognition")) {
                        System.err.println((message.getPayload()));

                    }
                } else {
                    HeartBeat response = new HeartBeat();
                    response.setCode(0);
                    response.setDeviceId(request.getDeviceID());

                    switch (request.getRequestType()) {
                        case "deviceOnline":
                            response.setResponseType("deviceOnline");
                            response.setLog("'deviceOnline' success");

                            String topic = "kkk/ack/" + request.getDeviceID();
                            String jsonPayload = objectMapper.writeValueAsString(response);
                            System.err.println(message.getPayload());
                            heartBeatSend(jsonPayload, topic);
                            break;
                        case "heartbeat":
                            response.setResponseType("heartbeat");
                            response.setLog("'heartbeat' success");
                            String topic2 = "kkk/ack/" + request.getDeviceID();
                            String jsonPayload2 = objectMapper.writeValueAsString(response);
                            logger.info(message.getPayload().toString());
                            heartBeatSend(jsonPayload2, topic2);
                            break;

                        case "faceRecognition":
                         FaceResponse fresponse = new FaceResponse();
                    fresponse.setCode(0);
                  
                    fresponse.setDeviceID(request.getDeviceID());

                            response.setResponseType("faceRecognition");
                            response.setLog("faceRecognition'success");
                            FaceRecDTO requestFace = objectMapper.readValue(message.getPayload().toString(),FaceRecDTO.class);
                            fresponse.setFrPicName(requestFace.getFrpicName());
                            facialReconitionService.saveFace(requestFace);

                            String topic3 = "kkk/ack/" + request.getDeviceID();
                            String jsonPayload3 = objectMapper.writeValueAsString(fresponse);
                            logger.info("received facial recognition");
                            heartBeatSend(jsonPayload3, topic3);
                            break;

                        default:
                            System.err.println("Unhandled request type: " + request.getRequestType());
                            return;
                    }

                }

            } catch (Exception e) {
                System.err.println("❌ Error processing inbound message: " + e.getMessage());
                e.printStackTrace();
            }
        };
    }

    public void heartBeatSend(String jsonPayload, String topic) {
        Message<String> outboundMessage = MessageBuilder.withPayload(jsonPayload)
                .setHeader(MqttHeaders.TOPIC, topic)
                .build();

        try {
            mqttOutboundChannel().send(outboundMessage);
        } catch (Exception ex) {
            System.err.println("❌ MQTT publish failed: " + ex.getMessage());
            ex.printStackTrace();
        }

    }
}
