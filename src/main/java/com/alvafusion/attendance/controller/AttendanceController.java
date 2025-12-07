package com.alvafusion.attendance.controller;

import com.alvafusion.attendance.dto.AttendanceDTO;
import com.alvafusion.attendance.dto.AttendantDTO;
import com.alvafusion.attendance.dto.MemberAttendanceStat;
import com.alvafusion.attendance.model.OrganisationMember;
import com.alvafusion.attendance.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @GetMapping("/status")
    public List<AttendanceDTO> getByAttendanceStatus(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam("status") String status) {
        return attendanceService.getByAttendaceStatus(date, status);
    }

    @GetMapping("/member/{memberId}/records")
    public List<AttendanceDTO> getByMemberAndAttendance(
            @PathVariable long memberId) {
        return attendanceService.getByMemberAndAttendace(memberId);
    }


    @GetMapping("/{date}/records")
    public ResponseEntity<List<AttendanceDTO>> getByMemberAndAttendance(
            @PathVariable String date) {
        return ResponseEntity.ok(attendanceService.getAttendaceByDate(date));
    }



    @GetMapping("/all/records")
    public ResponseEntity<List<AttendanceDTO>> getByMemberAndAttendance() {
        return  ResponseEntity.ok(attendanceService.getAttendaceByDateAll());
    }

    @GetMapping("/member/{memberId}/stats/total")
    public MemberAttendanceStat getByMemberAttendanceStatTotal(@PathVariable long memberId) {
        return attendanceService.getByMemberAndAttendaceStatTotal(memberId);
    }

    @GetMapping("/latecomers/top")
    public List<AttendantDTO> getTopLatecomers(@RequestParam("count") int count) {
        return attendanceService.getTopLatecomers(count);
    }

    @GetMapping("/latecomers/monthly")
    public List<AttendantDTO> getTopLatecomersMonth(
            @RequestParam("count") int count,
            @RequestParam("month") int month,
            @RequestParam("year") int year) {
        return attendanceService.getTopLatecomersMonth(count, month, year);
    }

    @GetMapping("/member/{memberId}/stats/monthly")
    public MemberAttendanceStat getByMemberAttendanceStatMonth(
            @PathVariable long memberId,
            @RequestParam("year") int year,
            @RequestParam("month") int month) {
                System.out.println(">>> Called getByMemberAttendanceStatMonth: " + memberId + " " + year + "/" + month);

        return attendanceService.getByMemberAndAttendaceStatMonth(memberId, year, month);
    }
}
