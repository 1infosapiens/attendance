package com.alvafusion.attendance.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.alvafusion.attendance.model.Device;

@Repository
public interface DeviceRepository extends JpaRepository<Device,Long> {

}
