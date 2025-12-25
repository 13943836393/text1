package com.dorm.controller;

import com.dorm.model.*;
import com.dorm.repository.AccommodationRepository;
import com.dorm.repository.DormitoryRepository;
import com.dorm.repository.StudentRepository;
import com.dorm.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.sql.ResultSet;
import java.sql.SQLException;

@Controller
public class MainController {

    @Autowired
    private DormitoryService dormitoryService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private AccommodationService accommodationService;

    @Autowired
    private EntryExitService entryExitService;

    // 首页
    @GetMapping("/")
    public String index(HttpSession session) {
        // 检查用户是否已登录
        if (session.getAttribute("loggedIn") == null) {
            return "redirect:/login";
        }
        return "index";
    }

    // ==================== 宿舍管理 ====================

    // 宿舍列表页面
    @GetMapping("/dormitories")
    public String dormitoryList(Model model) {
        List<Dormitory> dormitories = dormitoryService.getAllDormitories();
        model.addAttribute("dormitories", dormitories);
        return "dormitory/list";
    }

    // 添加宿舍页面
    @GetMapping("/dormitories/add")
    public String addDormitoryForm(Model model) {
        model.addAttribute("dormitory", new Dormitory());
        return "dormitory/add";
    }

    // 保存宿舍信息
    @PostMapping("/dormitories/add")
    public String addDormitory(@ModelAttribute Dormitory dormitory, Model model) {
        boolean result = dormitoryService.addDormitory(dormitory);
        model.addAttribute("message", result ? "添加成功" : "添加失败");
        return "redirect:/dormitories";
    }

    // 编辑宿舍页面
    @GetMapping("/dormitories/edit/{dormId}")
    public String editDormitoryForm(@PathVariable String dormId, Model model) {
        Dormitory dormitory = dormitoryService.getDormitoryById(dormId);
        model.addAttribute("dormitory", dormitory);
        return "dormitory/edit";
    }

    // 更新宿舍信息
    @PostMapping("/dormitories/edit")
    public String editDormitory(@ModelAttribute Dormitory dormitory, Model model) {
        boolean result = dormitoryService.updateDormitory(dormitory);
        model.addAttribute("message", result ? "更新成功" : "更新失败");
        return "redirect:/dormitories";
    }

    // 删除宿舍
    @GetMapping("/dormitories/delete/{dormId}")
    public String deleteDormitory(@PathVariable String dormId, Model model) {
        boolean result = dormitoryService.deleteDormitory(dormId);
        model.addAttribute("message", result ? "删除成功" : "删除失败");
        return "redirect:/dormitories";
    }

    // ==================== 学生管理 ====================

    // 学生列表及查询页面
    @GetMapping("/students/management")
    public String studentManagement(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "department", required = false) String department,
            @RequestParam(value = "grade", required = false) String grade,
            Model model) {
        List<Student> students = studentService.getStudentsWithConditions(name, department, grade);
        model.addAttribute("students", students);
        model.addAttribute("searchName", name);
        model.addAttribute("searchDepartment", department);
        model.addAttribute("searchGrade", grade);
        return "student/management";
    }

    // 添加学生页面
    @GetMapping("/students/add")
    public String addStudentForm(Model model) {
        model.addAttribute("student", new Student());
        return "student/add";
    }

    // 保存学生信息
    @PostMapping("/students/add")
    public String addStudent(@ModelAttribute Student student) {
        studentService.addStudent(student);
        return "redirect:/students/management";
    }

    // 编辑学生页面
    @GetMapping("/students/edit/{studentId}")
    public String editStudentForm(@PathVariable String studentId, Model model) {
        Student student = studentService.getStudentById(studentId);
        model.addAttribute("student", student);
        return "student/edit";
    }

    // 更新学生信息
    @PostMapping("/students/edit")
    public String editStudent(@ModelAttribute Student student) {
        studentService.updateStudent(student);
        return "redirect:/students/management";
    }

    // 删除学生
    @GetMapping("/students/delete/{studentId}")
    public String deleteStudent(@PathVariable String studentId) {
        studentService.deleteStudent(studentId);
        return "redirect:/students/management";
    }

    // ==================== 住宿管理 ====================

    // 住宿列表页面
    @GetMapping("/accommodations")
    public String accommodationList(Model model) {
        List<AccommodationRepository.AccommodationDetail> accommodations = accommodationService.getAllAccommodationsWithDetails();
        model.addAttribute("accommodations", accommodations);
        return "accommodation/list";
    }

    // 入住登记页面
    @GetMapping("/accommodations/checkin")
    public String checkinForm(Model model) {
        model.addAttribute("accommodation", new Accommodation());
        model.addAttribute("dormitories", dormitoryService.getAllDormitories());
        model.addAttribute("students", studentService.getAllStudents());
        return "accommodation/checkin";
    }

    // 办理入住登记
    @PostMapping("/accommodations/checkin")
    public String checkin(@ModelAttribute Accommodation accommodation, Model model) {
        String result = accommodationService.addAccommodation(accommodation);
        model.addAttribute("message", result);
        return "redirect:/accommodations";
    }

    // 退宿页面
    @GetMapping("/accommodations/checkout/{id}")
    public String checkoutForm(@PathVariable Long id, Model model) {
        Accommodation accommodation = accommodationService.getAccommodationById(id);
        model.addAttribute("accommodation", accommodation);
        return "accommodation/checkout";
    }

    // 退宿处理
    @PostMapping("/accommodations/checkout")
    public String checkout(@RequestParam Long id, 
                           @RequestParam String checkoutDate, 
                           Model model) {
        LocalDate date = LocalDate.parse(checkoutDate);
        String result = accommodationService.checkoutAccommodation(id, date);
        model.addAttribute("message", result);
        return "redirect:/accommodations";
    }

    // 换宿舍页面
    @GetMapping("/accommodations/change")
    public String changeDormitoryForm(Model model) {
        model.addAttribute("students", studentService.getAllStudents());
        model.addAttribute("dormitories", dormitoryService.getAllDormitories());
        return "accommodation/change";
    }

    // 办理换宿舍
    @PostMapping("/accommodations/change")
    public String changeDormitory(
            @RequestParam String studentId,
            @RequestParam String oldDormId,
            @RequestParam String newDormId,
            @RequestParam LocalDate checkoutDate,
            @RequestParam LocalDate checkinDate,
            @RequestParam String paymentStatus,
            RedirectAttributes redirectAttributes,
            Model model) {
        String result = accommodationService.changeDormitory(studentId, oldDormId, newDormId, checkoutDate, checkinDate, paymentStatus);
        redirectAttributes.addFlashAttribute("message", result);
        return "redirect:/accommodations";
    }

    // ==================== 查询统计 ====================

    // 统计报表首页
    @GetMapping("/statistics")
    public String statisticsIndex(HttpSession session, Model model) {
        List<DormitoryRepository.DormitoryStats> dormitoryStats = dormitoryService.getDormitoryStats();
        List<StudentRepository.DepartmentStats> departmentStats = studentService.getDepartmentStats();
        List<StudentRepository.GradeStats> gradeStats = studentService.getGradeStatsByDepartment();
        
        model.addAttribute("dormitoryStats", dormitoryStats);
        model.addAttribute("departmentStats", departmentStats);
        model.addAttribute("gradeStats", gradeStats);
        return "statistics/index";
    }

    // 详细统计报表
    @GetMapping("/statistics/detail")
    public String statisticsDetail(Model model) {
        List<DormitoryRepository.DormitoryStats> dormitoryStats = dormitoryService.getDormitoryStats();
        List<StudentRepository.DepartmentStats> departmentStats = studentService.getDepartmentStats();
        List<StudentRepository.GradeStats> gradeStats = studentService.getGradeStatsByDepartment();
        model.addAttribute("dormitoryStats", dormitoryStats);
        model.addAttribute("departmentStats", departmentStats);
        model.addAttribute("gradeStats", gradeStats);
        return "statistics";
    }
    
    // ==================== 存储过程调用示例 ====================
    
    // 调用存储过程获取宿舍入住人数
    @GetMapping("/stored-procedures/dormitory-occupancy")
    @ResponseBody
    public String getDormitoryOccupancy(@RequestParam String dormId) {
        int occupancy = accommodationService.getDormitoryOccupancy(dormId);
        if (occupancy >= 0) {
            return "宿舍 " + dormId + " 当前入住人数: " + occupancy;
        } else {
            return "获取宿舍入住人数失败";
        }
    }
    
    // 使用存储过程的楼栋入住详情页面
    @GetMapping("/stored-procedures/building-details")
    public String buildingDetailsWithProcedures(
            @RequestParam String buildingNumber, 
            Model model) {
        
        List<Map<String, Object>> details = new ArrayList<>();
        try (ResultSet resultSet = accommodationService.getBuildingOccupancyDetails(buildingNumber)) {
            if (resultSet != null) {
                while (resultSet.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("dormId", resultSet.getString("dorm_id"));
                    row.put("floorNumber", resultSet.getInt("floor_number"));
                    row.put("bedCount", resultSet.getInt("bed_count"));
                    row.put("currentOccupancy", resultSet.getInt("current_occupancy"));
                    row.put("freeBeds", resultSet.getInt("free_beds"));
                    details.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        model.addAttribute("details", details);
        model.addAttribute("buildingNumber", buildingNumber);
        return "stored_procedures/building_details";
    }

    // ==================== 出入登记 ====================

    // 出入登记列表页面
    @GetMapping("/entries")
    public String entryList(Model model) {
        List<EntryExit> entries = entryExitService.getAllEntries();
        model.addAttribute("entries", entries);
        return "entry/list";
    }

    // 添加出入登记页面
    @GetMapping("/entries/add")
    public String addEntryForm(Model model) {
        model.addAttribute("entry", new EntryExit());
        model.addAttribute("students", studentService.getAllStudents());
        return "entry/add";
    }

    // 添加出入登记处理
    @PostMapping("/entries/add")
    public String addEntry(@ModelAttribute EntryExit entry, Model model) {
        entry.setRecordTime(LocalDateTime.now());
        entry.setRecorder("管理员"); // 简单实现，实际应该从登录信息中获取
        boolean result = entryExitService.addEntry(entry);
        if (result) {
            model.addAttribute("message", "出入登记成功");
        } else {
            model.addAttribute("message", "出入登记失败");
        }
        return "redirect:/entries";
    }

    // 登录页面
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // 登录处理
    @PostMapping("/login")
    public String login(@RequestParam String username, 
                        @RequestParam String password, 
                        HttpSession session,
                        Model model) {
        // 简单验证，实际应该使用Spring Security
        if ("admin".equals(username) && "admin123".equals(password)) {
            // 设置登录状态
            session.setAttribute("loggedIn", true);
            session.setAttribute("username", username);
            return "redirect:/";
        } else {
            model.addAttribute("error", "用户名或密码错误");
            return "login";
        }
    }

    // 登出处理
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}