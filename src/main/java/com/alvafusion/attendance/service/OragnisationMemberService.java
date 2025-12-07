package com.alvafusion.attendance.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.alvafusion.attendance.dto.ApiResponse;
import com.alvafusion.attendance.dto.AttendantDTO;
import com.alvafusion.attendance.dto.OrganisationMemberDTO;
import com.alvafusion.attendance.model.Category;
import com.alvafusion.attendance.model.Device;
import com.alvafusion.attendance.model.Level;
import com.alvafusion.attendance.model.OrganisationMember;
import com.alvafusion.attendance.model.UserEnrolRequest;
import com.alvafusion.attendance.repository.CategoryRepository;
import com.alvafusion.attendance.repository.DeviceRepository;
import com.alvafusion.attendance.repository.LevelRepository;
import com.alvafusion.attendance.repository.OrganisationMemberRepository;

@Service
public class OragnisationMemberService {

    @Autowired
    OrganisationMemberRepository organisationMemberRepository;
    @Autowired
    LevelRepository levelRepository;

    @Autowired
    CategoryRepository categoryRepository;
    @Autowired
    DeviceRepository deviceRepository;
    @Autowired
MqttPublisherService publisherService;


    public List<OrganisationMemberDTO> getMembers(int page,int size){
        return organisationMemberRepository.findAll(PageRequest.of(page, size)).stream().map(e -> new OrganisationMemberDTO(e)).toList();

    }

    
    public  ApiResponse  saveMember(OrganisationMember organisationMember){
     ApiResponse apiResponse = new ApiResponse();
        try {
           // organisationMember.setFile64(organisationMember.getFile64());
            publisherService.convertBase64ToFile(organisationMember);
           
            organisationMember = organisationMemberRepository.save(organisationMember);

            publisherService.publishToAllDevices(deviceRepository.findAll(), organisationMember);
            apiResponse.setCode(200);
            apiResponse.setData(organisationMember);
            apiResponse.setMessage("Data Sent Succesffuly No error");
        } catch (Exception e) {
            e.printStackTrace();
                        apiResponse.setCode(0);

            apiResponse.setMessage("Data error");        }

        return apiResponse;
       

    }

     public List<OrganisationMemberDTO> findByLevel(long id){
        return organisationMemberRepository.findByLevel(levelRepository.findById(id).get()).stream().map(e -> new OrganisationMemberDTO(e)).toList();
    
    }

         public List<OrganisationMemberDTO> findByCategory(long id){
        return organisationMemberRepository.findByCategory(categoryRepository.findById(id).get()).stream().map(e -> new OrganisationMemberDTO(e)).toList();

    }
}
