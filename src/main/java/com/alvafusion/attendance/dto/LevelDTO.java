package com.alvafusion.attendance.dto;

import com.alvafusion.attendance.model.Level;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;



@Getter
@Setter
public class LevelDTO {

    public LevelDTO(Level level2) {
        //TODO Auto-generated constructor stb
        id=level2.getId();
        this.level=level2.getLevel();
        this.supervisor = level2.getSupervisor().getOtherNames()+" "+level2.getSupervisor().getSurname();
    }

    private String level;

    private long id;
  
    private String supervisor;

}
