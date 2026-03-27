package com.example.schoolattendancesystem.controller;

import com.example.schoolattendancesystem.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AttendanceService attendanceService;

    @GetMapping("/attendance")
    public String showAttendanceOverview(Model model) {
        model.addAttribute("attendances", attendanceService.getAllAttendanceRecords());
        return "admin/attendance";
    }
}
