package com.alvafusion.attendance.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.alvafusion.attendance.dto.ApiResponse;
import com.alvafusion.attendance.model.Category;
import com.alvafusion.attendance.model.Device;
import com.alvafusion.attendance.model.Level;
import com.alvafusion.attendance.model.OrganisationMember;
import com.alvafusion.attendance.model.UserEnrolRequest;
import com.alvafusion.attendance.model.UserEnrolRequest.UserInfo;
import com.alvafusion.attendance.repository.DeviceRepository;
import com.alvafusion.attendance.repository.OrganisationMemberRepository;

@Service
public class OragnisationMemberService {

    @Autowired
    OrganisationMemberRepository organisationMemberRepository;

    @Autowired
    DeviceRepository deviceRepository;
    @Autowired
MqttPublisherService publisherService;


    public Page<OrganisationMember> getMembers(int page,int size){
        return organisationMemberRepository.findAll(PageRequest.of(page, size));

    }

    
    public  ApiResponse  saveMember(OrganisationMember organisationMember){
     ApiResponse apiResponse = new ApiResponse();
        try {
            organisationMember.setFile64("data:image/jpeg;base64,"+organisationMember.getFile64());
            publisherService.convertBase64ToFile(organisationMember);
           
            organisationMember = organisationMemberRepository.save(organisationMember);

            publisherService.publishToAllDevices(deviceRepository.findAll(), organisationMember);
            apiResponse.setCode(200);
            apiResponse.setData(organisationMember);
            apiResponse.setMessage("Data Sent Succesffuly No error");
        } catch (Exception e) {
                        apiResponse.setCode(0);

            apiResponse.setMessage("Data error");        }

        return apiResponse;
       

    }

     public Page<OrganisationMember> findByLevel(Level level,int page,int size){
        return organisationMemberRepository.findByLevel(level,PageRequest.of(page, size,Sort.by("level").ascending()));

    }

         public Page<OrganisationMember> findByCategory(Category level,int page,int size){
        return organisationMemberRepository.findByCategory(level,PageRequest.of(page, size,Sort.by("category").ascending()));

    }
}
