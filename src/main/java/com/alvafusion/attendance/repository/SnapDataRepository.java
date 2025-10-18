package com.alvafusion.attendance.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.alvafusion.attendance.model.SnapData;

@Repository
public interface SnapDataRepository extends JpaRepository<SnapData,Long> {
    @Query(value = "SELECT * from snap_data WHERE date(snap_time)=?1",nativeQuery = true)
    public List<SnapData> findBySnapTime(String time);

    @Query(value = "SELECT * FROM snap_data sd where date(snap_time) >=?1  AND date(sd.snap_time) <=?2",nativeQuery = true)
    public List<SnapData> findBySnapTime(String from,String to);

  

}
