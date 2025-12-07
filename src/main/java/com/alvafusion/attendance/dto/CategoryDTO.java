package com.alvafusion.attendance.dto;

import com.alvafusion.attendance.model.Category;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class CategoryDTO {
    public CategoryDTO(Category category2) {
       category=category2.getCategory();
       closingTime=category2.getClosingTime().toString();
       startTime=category2.getStartTime().toString();
    }
    private long id;
    private String category;
    private String startTime;
    private String closingTime;
    private boolean hasGuardian;

}
