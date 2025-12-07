package com.alvafusion.attendance;

import java.io.File;
import java.time.Duration;
import java.util.UUID;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration.JedisClientConfigurationBuilder;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.alvafusion.attendance.configuration.FileStorageProperties;

import com.alvafusion.attendance.service.SettingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.module.paramnames.ParameterNamesModule;

@SpringBootApplication
@EntityScan(basePackages = "com.alvafusion.attendance.model")
@EnableSpringDataWebSupport(pageSerializationMode = PageSerializationMode.VIA_DTO)
@EnableJpaRepositories(basePackages = "com.alvafusion.attendance.repository")
public class AttendanceApplication {

    @Value("${file.upload-dir}")
    String UPLOAD_FOLDER;

    public static void main(String[] args) {
        SpringApplication.run(AttendanceApplication.class, args);
    }

    @Bean
    public CommandLineRunner init(SettingService settingService, BCryptPasswordEncoder passwordEncoder) {
        return args -> {
            System.err.println(new BCryptPasswordEncoder().encode("attendance"));
            File file = new File(UPLOAD_FOLDER);
            if (!file.exists()) {
                System.out.println("Does not exist. Creating folder");
                file.mkdir();
            } else {
                System.out.println("Folder already exists.");
            }

           /*  if (settingService.getSettings() == null) {
                User user = new User();
                user.setEmail("attendance");
                user.setPassword(passwordEncoder.encode("attendance"));
                settingService.saveUser(user);

                Settings settings = new Settings();
                settings.setIncludingSunday(false);
                settings.setSystemUUid(UUID.randomUUID().toString());
                settingService.saveSettings(settings);
            } */
        };
    }

    @Bean
    public JedisConnectionFactory jedisConnectionFactory() {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName("173.249.31.101");
        config.setPort(6379);
        config.setDatabase(0);
        config.setPassword(RedisPassword.of("mysecurepassword"));

        JedisClientConfigurationBuilder clientConfig = JedisClientConfiguration.builder();
        clientConfig.connectTimeout(Duration.ofSeconds(60));

        return new JedisConnectionFactory(config, clientConfig.build());
    }

    @Bean
public ObjectMapper objectMapper() {
    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new ParameterNamesModule());
    return mapper;
}

    @Bean
    public RedisTemplate<String, Object> redisTemplate() {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(jedisConnectionFactory());
        return template;
    }

    @Bean
    public FileStorageProperties getFileStorage() {
        return new FileStorageProperties();
    }
}
