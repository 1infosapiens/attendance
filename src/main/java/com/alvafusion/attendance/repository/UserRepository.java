package com.alvafusion.attendance.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.alvafusion.attendance.model.User;

@Repository
public interface UserRepository extends JpaRepository<User,Long>{

    public Optional<User> findByEmail(String email);
}
