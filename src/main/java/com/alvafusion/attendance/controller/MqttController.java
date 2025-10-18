package com.alvafusion.attendance.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import com.alvafusion.attendance.service.OragnisationMemberService;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.alvafusion.attendance.dto.GenericResponse;
import com.alvafusion.attendance.dto.MemberDTO;
import com.alvafusion.attendance.model.CameraRequest;
import com.alvafusion.attendance.model.Device;
import com.alvafusion.attendance.model.HeartBeat;
import com.alvafusion.attendance.model.LogRequest;
import com.alvafusion.attendance.model.OrganisationMember;
import com.alvafusion.attendance.model.SetTimeRequest;
import com.alvafusion.attendance.model.Settings;
import com.alvafusion.attendance.model.UserEnrolRequest;
import com.alvafusion.attendance.model.UserEnrolRequest.UserInfo;
import com.alvafusion.attendance.repository.DeviceRepository;
import com.alvafusion.attendance.repository.OrganisationMemberRepository;
import com.alvafusion.attendance.repository.SettingRepository;
import com.alvafusion.attendance.service.MqttPublisherService;

@RestController
@CrossOrigin(origins = "*")
public class MqttController {

    private final OragnisationMemberService oragnisationMemberService;
    private final MqttPublisherService publisherService;

    @Autowired
    DeviceRepository deviceRepository;
    @Autowired
    RedisTemplate<String, Object> redisTemplate;
    @Autowired
    OrganisationMemberRepository organisationMemberRepository;
 
    
    @Autowired

    @Value("${file.dir}")
    String fileDirectory;

    @Value("${mqtt.server}")
    String mqttServer;

    SettingRepository settingRepository;

    public MqttController(MqttPublisherService publisherService, OragnisationMemberService oragnisationMemberService) {
        this.publisherService = publisherService;
        this.oragnisationMemberService = oragnisationMemberService;

    }

    String clientId = "demo_clienter";

   

    @PostMapping(value = "/enrol/data", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public OrganisationMember enrol(@ParameterObject @ModelAttribute MemberDTO memberDTO,
            @RequestPart MultipartFile picture) {
        String base64Image;
        OrganisationMember organisationMember = memberDTO.generateMember();
        try {
            base64Image = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(picture.getBytes());
            organisationMember.setFile64(base64Image);
            String fileName = publisherService.write(picture);
            organisationMember.setImageToStore(fileName);
            organisationMember = organisationMemberRepository.save(organisationMember);

            publisherService.publishToAllDevices(deviceRepository.findAll(), organisationMember);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return organisationMember;

    }


    @PostMapping(value = "/enrol/data/json")
    public OrganisationMember enrolJson(@RequestBody MemberDTO memberDTO) {
        OrganisationMember organisationMember = memberDTO.generateMember();
        try {
            organisationMember.setFile64("data:image/jpeg;base64,"+memberDTO.getImageToStore());
            String fileName = publisherService.convertBase64ToFile(memberDTO.getImageToStore());
            organisationMember.setImageToStore(fileName);
           
            organisationMember = organisationMemberRepository.save(organisationMember);

            publisherService.publishToAllDevices(deviceRepository.findAll(), organisationMember);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return organisationMember;

    }
@GetMapping("/da")
 public String query() {
        List<Device> devices = deviceRepository.findAll();

        long earlier = redisTemplate.opsForValue().get("lastUpdate") == null ? 0
                : (Long) redisTemplate.opsForValue().get("lastUpdate");

        Instant instant = Instant.now();

        long now = instant.getEpochSecond();
        System.err.println(now);
        for (Device device : devices) {
            LogRequest logRequest = new LogRequest();
            logRequest.setPass(MqttPublisherService.hashWithMD5("123456"));
            logRequest.setRequestId(LocalTime.now().getSecond());
            logRequest.setRequestType("getSnapPicList");
            logRequest.setNumberOfRecords(10000);
            logRequest.setDeviceId(device.getDeviceId());
            logRequest.setStartTime(earlier);
            logRequest.setEndTime(now);
            publisherService.publish("kkk/ack/" + device.getDeviceId(), logRequest);
        }
        redisTemplate.opsForValue().set("lastUpdate", now);
        return "✅ Published to topic: ";
    }


    @PutMapping(value = "/enrol/data", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public OrganisationMember updaOrganisationMember(@ParameterObject @ModelAttribute MemberDTO memberDTO,
            @RequestPart MultipartFile picture) {
        OrganisationMember organisationMember = null;
        String base64Image;
        try {
            base64Image = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(picture.getBytes());

            memberDTO.setImageToStore(picture.getOriginalFilename());
            organisationMember = organisationMemberRepository.save(memberDTO.generateMember());

            List<Device> devices = deviceRepository.findAll();
            for (Device device : devices) {
                UserEnrolRequest userEnrolRequest = new UserEnrolRequest();
                userEnrolRequest.setRequestType("addUser");
                userEnrolRequest.setUserId(String.valueOf(organisationMember.getId()));
                userEnrolRequest.setUserSex(0);
                userEnrolRequest
                        .setUserName(organisationMember.getOtherNames() + " " + organisationMember.getSurname());
                userEnrolRequest.setImageContent(base64Image);
                UserEnrolRequest.UserInfo info = new UserInfo();
                info.setName(organisationMember.getOtherNames() + " " + organisationMember.getSurname());

                userEnrolRequest.setUserInfo(info);
                userEnrolRequest.setPass(MqttPublisherService.hashWithMD5(device.getPassword()));
                userEnrolRequest.setRequestId(System.currentTimeMillis());
                userEnrolRequest.setImageType("image");
              //  userEnrolRequest.setDeviceId(device.getDeviceId());
                publisherService.publish("kkk/ack/" + device.getDeviceId(), userEnrolRequest);
            }
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return organisationMember;
    }



     @GetMapping(value = "/enrol/data",  produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<OrganisationMember> getOrganisationMember(@RequestParam int size,@RequestParam int page) {
      

        return oragnisationMemberService.getMembers(page, size);
    }

    @PostMapping(value = "/migrate/data", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<GenericResponse> migrateData(@RequestBody Device device) {
        device = deviceRepository.findById(device.getId()).get();
        List<OrganisationMember> members = organisationMemberRepository.findAll();

        for (OrganisationMember member : members) {

           
            try {

               Path p =  Paths.get(fileDirectory + "/" + member.getImageToStore());
               System.err.println(p.toFile().exists());
             String base64Image = "data:image/jpeg;base64," + Base64.getEncoder()
                        .encodeToString(Files.readAllBytes(Paths.get(fileDirectory + "/" + member.getImageToStore())));

                UserEnrolRequest userEnrolRequest = new UserEnrolRequest();
                userEnrolRequest.setRequestType("addUser");
                userEnrolRequest.setUserId(String.valueOf(member.getId()));
                userEnrolRequest.setUserSex(0);
                userEnrolRequest
                        .setUserName(member.getOtherNames() + " " + member.getSurname());
                userEnrolRequest.setImageContent(base64Image);
                UserEnrolRequest.UserInfo info = new UserInfo();
                info.setName(member.getOtherNames() + " " + member.getSurname());
                System.err.println(device.getPassword());
                userEnrolRequest.setUserInfo(info);
                userEnrolRequest.setPass(MqttPublisherService.hashWithMD5(device.getPassword()));
                userEnrolRequest.setRequestId(System.currentTimeMillis());
                userEnrolRequest.setImageType("image");
               // userEnrolRequest.setDeviceId(device.getDeviceId());
                publisherService.publish("kkk/ack/" + device.getDeviceId(), userEnrolRequest);
                   
            } catch (IOException e) {
                e.printStackTrace();
                   GenericResponse response = new GenericResponse();
        response.setCode(1);
        response.setMessage("Data migration Failed");
        return ResponseEntity.ok(response);
            }

        }

     GenericResponse response = new GenericResponse();
        response.setCode(0);
        response.setMessage("Data migrated Successfully");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping(value = "/enrol/data/{id}")
    public GenericResponse delete(@RequestParam long id) {
        OrganisationMember organisationMember = organisationMemberRepository.findById(id).get();
        List<Device> devices = deviceRepository.findAll();
        for (Device device : devices) {
            UserEnrolRequest userEnrolRequest = new UserEnrolRequest();
            userEnrolRequest.setRequestType("deleteUser");
            userEnrolRequest.setUserId(String.valueOf(organisationMember.getId()));
            userEnrolRequest.setPass(MqttPublisherService.hashWithMD5(device.getPassword()));
            userEnrolRequest.setRequestId(System.currentTimeMillis());
            publisherService.publish("kkk/ack/" + device.getDeviceId(), userEnrolRequest);
        }
        organisationMemberRepository.deleteById(id);

        GenericResponse response = new GenericResponse();
        response.setCode(200);
        response.setMessage("User deleted successfully");
        return response;
    }

   

    @PostMapping("set/time")
    public GenericResponse setTime() {
        List<Device> devices = deviceRepository.findAll();
        for (Device device : devices) {
            SetTimeRequest setTimeRequest = new SetTimeRequest();
            setTimeRequest.setRequestId(System.currentTimeMillis());
            setTimeRequest.setPass(MqttPublisherService.hashWithMD5(device.getPassword()));
            setTimeRequest.setSetDevTime(Instant.now().getEpochSecond());
            setTimeRequest.setRequestType("setDevTime");

            publisherService.publish("kkk/ack/" + device.getDeviceId(), setTimeRequest);

        }
        GenericResponse response = new GenericResponse();
        response.setCode(200);
        response.setMessage("Set time successfully");
        return response;
    }

    @GetMapping("last")
    public Object getdatas() {

        return redisTemplate.opsForValue().get("lastUpdate");
    }
}
