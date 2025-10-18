package com.alvafusion.attendance.controller;

import com.alvafusion.attendance.model.FacialRecognition;
import com.alvafusion.attendance.model.OrganisationMember;
import com.alvafusion.attendance.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @GetMapping("/status")
    public List<FacialRecognition> getByAttendanceStatus(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam("status") String status) {
        return attendanceService.getByAttendaceStatus(date, status);
    }

    @GetMapping("/member/{memberId}/records")
    public List<FacialRecognition> getByMemberAndAttendance(
            @PathVariable long memberId,
            @RequestParam(value = "status", required = false) String status) {
        return attendanceService.getByMemberAndAttendace(memberId, status);
    }

    @GetMapping("/member/{memberId}/stats/total")
    public List<Number> getByMemberAttendanceStatTotal(@PathVariable long memberId) {
        return attendanceService.getByMemberAndAttendaceStatTotal(memberId);
    }

    @GetMapping("/latecomers/top")
    public List<OrganisationMember> getTopLatecomers(@RequestParam("count") int count) {
        return attendanceService.getTopLatecomers(count);
    }

    @GetMapping("/latecomers/monthly")
    public List<OrganisationMember> getTopLatecomersMonth(
            @RequestParam("count") int count,
            @RequestParam("month") int month,
            @RequestParam("year") int year) {
        return attendanceService.getTopLatecomersMonth(count, month, year);
    }

    @GetMapping("/member/{memberId}/stats/monthly")
    public List<Number> getByMemberAttendanceStatMonth(
            @PathVariable long memberId,
            @RequestParam("year") int year,
            @RequestParam("month") int month) {
        return attendanceService.getByMemberAndAttendaceStatMonth(memberId, year, month);
    }
}
