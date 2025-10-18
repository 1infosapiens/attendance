package com.alvafusion.attendance.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ApiResponse {
private String message;
private int code;
private Object data;
}
