package com.alvafusion.attendance.model;

import java.io.Serializable;
import java.time.LocalTime;

import org.springframework.data.redis.core.RedisHash;

import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@RedisHash("settings")
public class Settings implements Serializable {
    @Id
    private long id;
    private int conserVativeAbsencePeriod;
    private boolean includingSunday;
    private String systemUUid;
    private long lastLogPush;
    private LocalTime reportSendTime;
}
