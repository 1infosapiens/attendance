package com.alvafusion.attendance.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.alvafusion.attendance.dto.MemberAttendanceStat;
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
        COALESCE(SUM(minutes_late), 0) AS totalMinutesLate,
        (
            SELECT COUNT(*) 
            FROM facial_recognition fr2
            WHERE fr2.member_id = :memberId 
              AND fr2.time_status = 'late'
        ) AS totalLateDays,
        (
            SELECT COUNT(DISTINCT fr3.date_recorded)
            FROM facial_recognition fr3
            WHERE fr3.date_recorded NOT IN (
                SELECT fr4.date_recorded 
                FROM facial_recognition fr4 
                WHERE fr4.member_id = :memberId
            )
        ) AS totalAbsentDays,
        COALESCE(AVG(minutes_late), 0) AS averageMinutesLate
    FROM facial_recognition fr
    WHERE fr.member_id = :memberId
    """, nativeQuery = true)
MemberAttendanceStat findMemberAttendanceStat(@Param("memberId") long memberId);


@Query(value = """
    SELECT 
        COALESCE(SUM(fr.minutes_late), 0) AS totalMinutesLate,
        (
            SELECT COUNT(*) 
            FROM facial_recognition fr2
            WHERE fr2.member_id = :memberId 
              AND fr2.time_status = 'late' 
              AND MONTH(fr2.date_recorded) = :month 
              AND YEAR(fr2.date_recorded) = :year
        ) AS totalLateDays,
        (
            SELECT COUNT(DISTINCT fr3.date_recorded)
            FROM facial_recognition fr3
            WHERE MONTH(fr3.date_recorded) = :month 
              AND YEAR(fr3.date_recorded) = :year
              AND fr3.date_recorded NOT IN (
                  SELECT fr4.date_recorded 
                  FROM facial_recognition fr4
                  WHERE fr4.member_id = :memberId
                    AND MONTH(fr4.date_recorded) = :month 
                    AND YEAR(fr4.date_recorded) = :year
              )
        ) AS totalAbsentDays,
        COALESCE(AVG(fr.minutes_late), 0) AS averageMinutesLate
    FROM facial_recognition fr
    WHERE fr.member_id = :memberId 
      AND MONTH(fr.date_recorded) = :month 
      AND YEAR(fr.date_recorded) = :year
    """, nativeQuery = true)
MemberAttendanceStat findMemberAttendanceStatByMonth(
        @Param("memberId") long memberId,
        @Param("month") int month,
        @Param("year") int year
);

    public List<FacialRecognition> findByOrganisationMember(OrganisationMember member,Sort sort);
    public List<FacialRecognition> findByDateRecordedAndTimeStatus(LocalDate date,String status);

    @Query(value = "SELECT member_id,count(*) as tot from facial_recognition where time_status= 'late' AND month(date_recorded)=?1 AND year(date_recorded)=?2 GROUP BY member_id ORDER BY tot DESC",nativeQuery = true)
    public List<MemberLateSat> findTop(int month,int year,Pageable pageable);

    
    @Query(value = "SELECT member_id,count(*) as tot from facial_recognition where time_status= 'late' GROUP BY member_id ORDER BY tot DESC",nativeQuery = true)
    public List<MemberLateSat> findTop(Pageable pageable);





}
