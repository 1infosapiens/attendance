package com.alvafusion.attendance.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.alvafusion.attendance.model.Settings;
@Repository
public interface SettingRepository extends CrudRepository<Settings,Long> {

}
