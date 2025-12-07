package com.alvafusion.attendance.controller;

import com.alvafusion.attendance.dto.ApiResponse;
import com.alvafusion.attendance.dto.AttendantDTO;
import com.alvafusion.attendance.dto.OrganisationMemberDTO;
import com.alvafusion.attendance.model.Category;
import com.alvafusion.attendance.model.Level;
import com.alvafusion.attendance.model.OrganisationMember;

import com.alvafusion.attendance.repository.DeviceRepository;
import com.alvafusion.attendance.service.MqttPublisherService;
import com.alvafusion.attendance.service.OragnisationMemberService;

import java.util.List;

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
    public List<OrganisationMemberDTO> getAllMembers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return organisationMemberService.getMembers(page, size);
    }


    @PostMapping(value = "/enrol/data")
    public ApiResponse saverganisationMember(@RequestBody OrganisationMember organisationMember) {
            
        return organisationMemberService.saveMember(organisationMember);
    }


    @GetMapping("/level")
    public List<OrganisationMemberDTO> getMembersByLevel(
            @RequestParam long id) {
        return organisationMemberService.findByLevel(id);
    }

    @GetMapping("/category")
    public List<OrganisationMemberDTO> getMembersByCategory(
            @RequestParam  long category) {
        return organisationMemberService.findByCategory(category);
    }
}
