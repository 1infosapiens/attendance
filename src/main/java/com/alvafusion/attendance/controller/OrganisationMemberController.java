package com.alvafusion.attendance.controller;

import com.alvafusion.attendance.dto.ApiResponse;
import com.alvafusion.attendance.model.Category;
import com.alvafusion.attendance.model.Level;
import com.alvafusion.attendance.model.OrganisationMember;

import com.alvafusion.attendance.repository.DeviceRepository;
import com.alvafusion.attendance.service.MqttPublisherService;
import com.alvafusion.attendance.service.OragnisationMemberService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/api/members")
public class OrganisationMemberController {
 @Autowired
    DeviceRepository deviceRepository;
    @Autowired
    private OragnisationMemberService organisationMemberService;
    @Autowired
    MqttPublisherService publisherService;
    @GetMapping
    public Page<OrganisationMember> getAllMembers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return organisationMemberService.getMembers(page, size);
    }


    @PostMapping(value = "/enrol/data")
    public ApiResponse saverganisationMember(@RequestBody OrganisationMember organisationMember) {
            
        return organisationMemberService.saveMember(organisationMember);
    }


    @GetMapping("/level")
    public Page<OrganisationMember> getMembersByLevel(
            @RequestBody Level level,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return organisationMemberService.findByLevel(level, page, size);
    }

    @GetMapping("/category")
    public Page<OrganisationMember> getMembersByCategory(
            @RequestBody Category category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return organisationMemberService.findByCategory(category, page, size);
    }
}
