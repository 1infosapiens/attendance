package com.alvafusion.attendance.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.alvafusion.attendance.model.Category;
import com.alvafusion.attendance.model.Level;
import com.alvafusion.attendance.model.OrganisationMember;

@Repository
public interface OrganisationMemberRepository extends JpaRepository<OrganisationMember,Long>{

    @Query(value = "SELECT * from organisation_member om WHERE om.id NOT  IN (SELECT user_id from facial_recognition sd where date(sd.date_recorded) >=(SELECT DATE_SUB(?1, INTERVAL ?2 DAY)) AND date(sd.date_recorded) <=?1)",nativeQuery = true)
    public List<OrganisationMember> findAbstenteesBySetting(String date,int days);

 @Query(value = "SELECT * from organisation_member om WHERE om.id NOT  IN (SELECT member_id from facial_recognition sd where date(sd.date_recorded)=?)",nativeQuery = true)
    public List<OrganisationMember> findAbstenteesByDate(String date);
    

    @Query(value = "SELECT * from organisation_member om WHERE om.category_id=?1 AND om.id NOT  IN (SELECT member_id from facial_recognition sd where date(sd.date_recorded)=?2)",nativeQuery = true)
    public List<OrganisationMember> findAbstenteesByCategory(long category,String date);


    @Query(value = "SELECT * from organisation_member om WHERE om.level_id=?1 AND om.id NOT  IN (SELECT member_id from facial_recognition sd where date(sd.date_recorded)=?2)",nativeQuery = true)
    public List<OrganisationMember> findAbstenteesByLevel(long leve,String date);

    Page<OrganisationMember> findByLevel(Level level,Pageable pag);
    List<OrganisationMember> findByLevel(Level level);

    public List<OrganisationMember> findByCategory(Category category);
}
