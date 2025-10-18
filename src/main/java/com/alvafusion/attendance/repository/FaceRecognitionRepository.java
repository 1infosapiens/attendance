package com.alvafusion.attendance.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.alvafusion.attendance.model.FacialRecognition;
import com.alvafusion.attendance.model.MemberLateSat;
import com.alvafusion.attendance.model.OrganisationMember;

@Repository
public interface FaceRecognitionRepository extends JpaRepository<FacialRecognition,Long>{
    @Query(value = "SELECT * FROM facial_recognition WHERE date_recorded =?1 AND member_id=?2",nativeQuery = true)
    public Optional<FacialRecognition> findAttendanceByDate(String date,long userId);

    public List<FacialRecognition> findByDateRecorded(LocalDate date);
@Query(value = """
    SELECT 
        SUM(minutes_late),
        (SELECT COUNT(*) 
         FROM facial_recognition 
         WHERE member_id = ?1 AND time_status = 'late'),
        (SELECT COUNT(DISTINCT date_recorded) 
         FROM facial_recognition 
         WHERE date_recorded NOT IN (
             SELECT date_recorded 
             FROM facial_recognition 
             WHERE member_id = ?1
         )),
        AVG(minutes_late)
    FROM facial_recognition 
    WHERE member_id = ?1
    """, nativeQuery = true)
    Object[] findMemberAttendanceStat(long memberId);

    @Query(value = """
    SELECT 
        SUM(minutes_late),
        (SELECT COUNT(*) 
         FROM facial_recognition 
         WHERE member_id = ?1 AND time_status = 'late' AND month(date_recorded) =?2 AND year(date_recorded)=?3),
        (SELECT COUNT(DISTINCT date_recorded) 
         FROM facial_recognition 
         WHERE date_recorded NOT IN (
             SELECT date_recorded 
             FROM facial_recognition 
             WHERE member_id = ?1 AND month(date_recorded) =?2 AND year(date_recorded)=?3
         )),
        AVG(minutes_late)
    FROM facial_recognition 
    WHERE member_id = ?1 AND month(date_recorded) =?2 AND year(date_recorded)=?3
    """, nativeQuery = true)
    Object[] findMemberAttendanceStatBYMonth(long memberId,int month,int year);
    public List<FacialRecognition> findByOrganisationMember(OrganisationMember member,Sort sort);
    public List<FacialRecognition> findByDateRecordedAndTimeStatus(LocalDate date,String status);

    @Query(value = "SELECT member_id,count(*) as tot from facial_recognition where time_status= 'late' AND month(date_recorded)=?1 AND year(date_recorded)=?2 GROUP BY member_id ORDER BY tot DESC",nativeQuery = true)
    public List<MemberLateSat> findTop(int month,int year,Pageable pageable);

    
    @Query(value = "SELECT member_id,count(*) as tot from facial_recognition where time_status= 'late' GROUP BY member_id ORDER BY tot DESC",nativeQuery = true)
    public List<MemberLateSat> findTop(Pageable pageable);





}
