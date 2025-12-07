package com.alvafusion.attendance.controller;

import com.alvafusion.attendance.dto.CategoryDTO;
import com.alvafusion.attendance.dto.LevelDTO;
import com.alvafusion.attendance.dto.UserDTO;
import com.alvafusion.attendance.model.Category;
import com.alvafusion.attendance.model.Device;
import com.alvafusion.attendance.model.Level;
import com.alvafusion.attendance.model.Role;
import com.alvafusion.attendance.model.Settings;
import com.alvafusion.attendance.model.User;
import com.alvafusion.attendance.service.SettingService;
import com.alvafusion.attendance.service.SettingService.AttendanceResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/settings")
public class SettingController {

    @Autowired
    private SettingService settingService;



    // Category endpoints
    @PostMapping("/category")
    public AttendanceResponse saveCategory(@RequestBody CategoryDTO category) {
        return settingService.saveCategory(category);
    }

    @GetMapping("/categories")
    public List<CategoryDTO> getCategories() {
        return settingService.getCategories();
    }


  @PostMapping("/device")
    public Device saveDevice(@RequestBody Device device) {
        return settingService.saveDevice(device);
    }

    @GetMapping("/devices")
    public List<Device> getDevices() {
        return settingService.getDevices();
    }


    @PostMapping("/setting")
    public Settings saveSetting(@RequestBody Settings settings) {
        return settingService.saveSettings(settings);
    }

    @GetMapping("/setting")
    public Settings getSettings() {
        return settingService.getSettings();
    }


    // Level endpoints
    @PostMapping("/level")
    public Level saveLevel(@RequestBody Level level) {
        return settingService.saveLevel(level);
    }

    @GetMapping("/levels")
    public List<LevelDTO> getLevels() {
        return settingService.getLevels();
    }

    // User endpoints
    @PostMapping("/user")
    public User saveUser(@RequestBody User user) {
        return settingService.saveUser(user);
    }

  /*   @GetMapping("/users")
    public List<UserDTO> getUsers() {
        return settingService.getUsers();
    }
 */
    // Role endpoints
    @PostMapping("/role")
    public Role saveRole(@RequestBody Role role) {
        return settingService.saveRole(role);
    }

    @GetMapping("/roles")
    public List<Role> getRoles() {
        return settingService.getRoles();
    }
}
