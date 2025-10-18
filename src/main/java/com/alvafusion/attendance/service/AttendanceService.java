package com.alvafusion.attendance.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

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

public List<FacialRecognition> getByAttendaceStatus(LocalDate localDate,String status){

    return faceRecognitionRepository.findByDateRecordedAndTimeStatus(localDate, status);

}

public List<FacialRecognition> getByMemberAndAttendace(long memberId,String status){
OrganisationMember member = organisationMemberRepository.findById(memberId).get();
Sort sort = Sort.by("dateRecorded");
    return faceRecognitionRepository.findByOrganisationMember(member, sort.descending());

}



public List<Number> getByMemberAndAttendaceStatTotal(long memberId){
    Object[] data = faceRecognitionRepository.findMemberAttendanceStat(memberId);
return Arrays.stream(data).map(obj -> obj != null ? (Number) obj : 0)
                             .collect(Collectors.toList());

}



public List<OrganisationMember> getTopLatecomers(int count){
    List<MemberLateSat> stats  = faceRecognitionRepository.findTop(PageRequest.of(0, count)) ;
return stats.stream().map(obj -> organisationMemberRepository.findById(obj.getMemberId()).get())
                             .collect(Collectors.toList());

}


public List<OrganisationMember> getTopLatecomersMonth(int count,int month,int year){
    List<MemberLateSat> stats  = faceRecognitionRepository.findTop(month, year, PageRequest.of(month, count)) ;
return stats.stream().map(obj -> organisationMemberRepository.findById(obj.getMemberId()).get())
                             .collect(Collectors.toList());

}


public List<Number> getByMemberAndAttendaceStatMonth(long memberId,int year,int month){
    Object[] data = faceRecognitionRepository.findMemberAttendanceStatBYMonth(memberId, month, year);
return Arrays.stream(data).map(obj -> obj != null ? (Number) obj : 0)
                             .collect(Collectors.toList());

}

    
}





