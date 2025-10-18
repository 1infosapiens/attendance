package com.alvafusion.attendance.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.alvafusion.attendance.model.Category;
import com.alvafusion.attendance.model.Device;
import com.alvafusion.attendance.model.Level;
import com.alvafusion.attendance.model.Role;
import com.alvafusion.attendance.model.Settings;
import com.alvafusion.attendance.model.User;
import com.alvafusion.attendance.repository.*;

@Service

public class SettingService {
    @Autowired
    RoleRepository roleRepository;

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    @Autowired
    CategoryRepository categoryRepository;

    @Autowired
    LevelRepository levelRepository;

    @Autowired
    UserRepository userRepository;

   @Autowired
    private DeviceRepository deviceRepository;

  
    public Category saveCategory(Category category){
        return categoryRepository.save(category);
    }


     public Settings saveSettings(Settings settings){
        redisTemplate.opsForHash().put("settings", "setting", settings);
        return settings;
    }

     public Settings getSettings(){
        return (Settings) redisTemplate.opsForHash().get("settings", "settings");
    }

    


     public Device saveDevice(Device device){
        return deviceRepository.save(device);
    }
    
      public List<Device> getDevices(){
        return deviceRepository.findAll();
    }

    public Level saveLevel(Level level){
        return levelRepository.save(level);
    }

    public List<Level> getLevels(){
        return levelRepository.findAll();
    }

       
    public List<Category> getCategories(){
        return categoryRepository.findAll();
    }


    public User saveUser(User user){
        return userRepository.save(user);
    }

    public List<User> getUsers(){
        return userRepository.findAll();
    }


        public Role saveRole(Role role){
        return roleRepository.save(role);
    }

    public List<Role> getRoles(){
        return roleRepository.findAll();
    }

}
