package com.example.schoolattendancesystem.controller;

import com.example.schoolattendancesystem.model.Attendance;
import com.example.schoolattendancesystem.service.AttendanceService;
import com.example.schoolattendancesystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    @Autowired
    private UserService userService;

    @Autowired
    private AttendanceService attendanceService;

    public TeacherController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/attendance")
    public String showAttendancePage(Model model) {
        model.addAttribute("students", userService.getAllStudents());
        return "teacher/attendance";
    }

    @PostMapping("/mark-attendance")
    public String markAttendance(Authentication authentication, @RequestParam Map<String, String> params) {
        String username = authentication.getName();
        userService.loadUserByUsername(username); // Get teacher
        Long teacherId = userService.findByUsername(username).get().getId();

        params.entrySet().stream()
                .filter(entry -> entry.getKey().startsWith("status_"))
                .forEach(entry -> {
                    Long studentId = Long.parseLong(entry.getKey().replace("status_", ""));
                    Attendance.AttendanceStatus status = Attendance.AttendanceStatus.valueOf(entry.getValue());
                    attendanceService.markAttendance(teacherId, studentId, status);
                });

        return "redirect:/teacher/attendance?success";
    }
}