package com.alvafusion.attendance.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.alvafusion.attendance.dto.AttendanceDTO;
import com.alvafusion.attendance.dto.AttendantDTO;
import com.alvafusion.attendance.dto.MemberAttendanceStat;
import com.alvafusion.attendance.model.FacialRecognition;
import com.alvafusion.attendance.model.MemberLateSat;
import com.alvafusion.attendance.model.OrganisationMember;
import com.alvafusion.attendance.repository.CategoryRepository;
import com.alvafusion.attendance.repository.FaceRecognitionRepository;
import com.alvafusion.attendance.repository.LevelRepository;
import com.alvafusion.attendance.repository.OrganisationMemberRepository;

@Service
public class AttendanceService {
@Autowired
OrganisationMemberRepository organisationMemberRepository;

@Autowired
CategoryRepository categoryRepository;

@Autowired
FaceRecognitionRepository faceRecognitionRepository;

@Autowired
LevelRepository levelRepository;

public List<AttendanceDTO> getByAttendaceStatus(LocalDate localDate,String status){

    return faceRecognitionRepository.findByDateRecordedAndTimeStatus(localDate, status).stream()
    .map(f -> new AttendanceDTO(
        f.getId(),
        f.getTimeStatus(),
        f.getFrpicName(),
        f.getTimeIn(),
        f.getCompScore(),
        f.getOrganisationMember() != null
            ? f.getOrganisationMember().getSurname() + " " + f.getOrganisationMember().getOtherNames()
            : null
    ))
    .toList();

}

public List<AttendanceDTO> getByMemberAndAttendace(long memberId){
OrganisationMember member = organisationMemberRepository.findById(memberId).get();
Sort sort = Sort.by("dateRecorded");
    return faceRecognitionRepository.findByOrganisationMember(member, sort.descending()).stream()
    .map(f -> new AttendanceDTO(
        f.getId(),
        f.getTimeStatus(),
        f.getFrpicName(),
        f.getTimeIn(),
        f.getCompScore(),
        f.getOrganisationMember() != null
            ? f.getOrganisationMember().getSurname() + " " + f.getOrganisationMember().getOtherNames()
            : null
    ))
    .toList();

}


public List<AttendanceDTO> getAttendaceByDate(String date) {
    return faceRecognitionRepository.findByDateRecorded(LocalDate.parse(date)).stream()
        .map(f -> new AttendanceDTO(
            f.getId(),
            f.getTimeStatus(),
            f.getFrpicName(),
            f.getTimeIn(),
            f.getCompScore(),
            f.getOrganisationMember() != null
                ? f.getOrganisationMember().getSurname() + " " + f.getOrganisationMember().getOtherNames()
                : null
        ))
        .toList();
}

    public List<AttendanceDTO> getAttendaceByDateAll(){
        System.err.println(faceRecognitionRepository.findAll());
        return faceRecognitionRepository.findAll().stream()
        .map(f -> new AttendanceDTO(
            f.getId(),
            f.getTimeStatus(),
            f.getFrpicName(),
            f.getTimeIn(),
            f.getCompScore(),
            f.getOrganisationMember() != null
                ? f.getOrganisationMember().getSurname() + " " + f.getOrganisationMember().getOtherNames()
                : null
        ))
        .toList();
    
    }
    

public MemberAttendanceStat getByMemberAndAttendaceStatTotal(long memberId){
    System.err.println(memberId +"---------------");
    MemberAttendanceStat data = faceRecognitionRepository.findMemberAttendanceStat(memberId);
   return data;
}



public List<AttendantDTO> getTopLatecomers(int count){
    List<MemberLateSat> stats  = faceRecognitionRepository.findTop(PageRequest.of(0, count)) ;
return stats.stream().map(obj -> new AttendantDTO(organisationMemberRepository.findById(obj.getMemberId()).get()))
                             .collect(Collectors.toList());

}


public List<AttendantDTO> getTopLatecomersMonth(int count,int month,int year){
    List<MemberLateSat> stats  = faceRecognitionRepository.findTop(month, year, PageRequest.of(month, count)) ;
return stats.stream().map(obj -> new AttendantDTO(organisationMemberRepository.findById(obj.getMemberId()).get()))
                             .collect(Collectors.toList());

}


public  MemberAttendanceStat getByMemberAndAttendaceStatMonth(long memberId,int year,int month){
   System.err.println(memberId+"------------------");
    return faceRecognitionRepository.findMemberAttendanceStatByMonth(memberId, month, year);


}

    
}





