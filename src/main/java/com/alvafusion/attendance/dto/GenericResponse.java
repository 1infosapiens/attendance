package com.alvafusion.attendance.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class GenericResponse {
private int code;
private String message;
private Object data;
}
