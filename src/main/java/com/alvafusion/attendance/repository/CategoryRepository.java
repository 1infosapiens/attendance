package com.alvafusion.attendance.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.alvafusion.attendance.model.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category,Long>{
    Optional<Category> findByCategory(String category);

}
