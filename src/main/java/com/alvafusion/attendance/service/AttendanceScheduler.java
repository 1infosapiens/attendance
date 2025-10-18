package com.alvafusion.attendance.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.alvafusion.attendance.model.Device;
import com.alvafusion.attendance.model.LogRequest;
import com.alvafusion.attendance.model.OrganisationMember;
import com.alvafusion.attendance.model.Settings;
import com.alvafusion.attendance.repository.DeviceRepository;
import com.alvafusion.attendance.repository.OrganisationMemberRepository;
import com.alvafusion.attendance.repository.SettingRepository;

@Service
@EnableScheduling
public class AttendanceScheduler {
    Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    DeviceRepository deviceRepository;

    @Autowired
    OrganisationMemberRepository organisationMemberRepository;
    @Autowired
    SettingRepository settingRepository;
    @Autowired
    RedisTemplate<String, Object> redisTemplate;
    @Autowired

    MqttPublisherService publisherService;

   //@Scheduled(cron = "0 * * * * *")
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

   // @Scheduled(cron = "50 * * * * *")
    public String getAbsentees() {
        Settings settings = settingRepository.findById(0l).get();
        List<OrganisationMember> absentees = organisationMemberRepository
                .findAbstenteesBySetting(LocalDate.now().toString(), settings.getConserVativeAbsencePeriod());

        for (OrganisationMember organisationMember : absentees) {
        logger.info(organisationMember.getOtherNames());
        }
        return "✅ Published to topic: ";
    }
}
