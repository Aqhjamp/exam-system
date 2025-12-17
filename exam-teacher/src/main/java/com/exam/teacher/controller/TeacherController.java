package com.exam.teacher.controller;

import com.exam.teacher.service.TeacherService;
import com.exam.teacher.vo.*;
import com.exam.common.entity.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    private final TeacherService teacherService;
    private static final Logger logger = LoggerFactory.getLogger(TeacherController.class);

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping({"", "/", "/index"})
    public String index(Model model) {
        logger.info("=== 收到首页请求 ===");
        return "teacher/index";
    }

    @GetMapping("/test")
    @ResponseBody
    public String test() {
        return "Teacher应用运行正常！";
    }

    // 班级管理
    @GetMapping("/classes")
    public String classManagement(Model model) {
        List<String> classes = teacherService.getAllClasses();
        model.addAttribute("classes", classes);
        return "teacher/class/management";
    }

    // 班级详情 - 查看学生考试统计
    @GetMapping("/classes/{className}")
    public String classDetail(@PathVariable String className, Model model) {
        Map<String, Object> stats = teacherService.getStudentExamStats(className);
        model.addAttribute("className", className);
        model.addAttribute("stats", stats);
        return "teacher/class/detail";
    }

    // 学生管理 - 列表
    @GetMapping("/students")
    public String studentManagement(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String keyword,
            Model model) {
        Page<Student> students = teacherService.getStudentsByClass(className, page, size);
        List<String> classes = teacherService.getAllClasses();

        model.addAttribute("students", students);
        model.addAttribute("classes", classes);
        model.addAttribute("className", className);
        model.addAttribute("keyword", keyword);
        return "teacher/student/management";
    }

    // 查看学生详情
    @GetMapping("/students/{id}")
    public String studentDetail(@PathVariable Long id, Model model) {
        StudentDetailVO studentDetail = teacherService.getStudentDetail(id);
        model.addAttribute("studentDetail", studentDetail);
        return "teacher/student/detail";
    }

    // 添加学生页面
    @GetMapping("/students/add")
    public String addStudentPage(Model model) {
        model.addAttribute("student", new Student());
        return "teacher/student/add";
    }

    // 添加学生
    @PostMapping("/students")
    public String addStudent(@ModelAttribute Student student, RedirectAttributes redirectAttributes) {
        try {
            teacherService.addStudent(student);
            redirectAttributes.addFlashAttribute("success", "学生添加成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/students";
    }

    // 编辑学生页面
    @GetMapping("/students/{id}/edit")
    public String editStudentPage(@PathVariable Long id, Model model) {
        Student student = teacherService.getStudentDetail(id).getStudent();
        model.addAttribute("student", student);
        return "teacher/student/edit";
    }

    // 更新学生
    @PostMapping("/students/{id}")
    public String updateStudent(@PathVariable Long id, @ModelAttribute Student student,
                                RedirectAttributes redirectAttributes) {
        try {
            teacherService.updateStudent(id, student);
            redirectAttributes.addFlashAttribute("success", "学生更新成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/students";
    }

    // 删除学生
    @PostMapping("/students/{id}/delete")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            teacherService.deleteStudent(id);
            redirectAttributes.addFlashAttribute("success", "学生删除成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/students";
    }

    // 批量删除学生（需要先在 TeacherService 中实现此方法）
    @PostMapping("/students/batch-delete")
    public String batchDeleteStudents(@RequestParam List<Long> studentIds,
                                      RedirectAttributes redirectAttributes) {
        try {
            // 先实现简单的循环删除
            int successCount = 0;
            for (Long studentId : studentIds) {
                try {
                    teacherService.deleteStudent(studentId);
                    successCount++;
                } catch (Exception e) {
                    logger.error("删除学生失败 ID: {}", studentId, e);
                }
            }

            if (successCount > 0) {
                redirectAttributes.addFlashAttribute("success",
                        "成功删除 " + successCount + " 名学生");
            }
            if (successCount < studentIds.size()) {
                redirectAttributes.addFlashAttribute("error",
                        "部分删除失败，成功删除 " + successCount + "/" + studentIds.size() + " 名学生");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "批量删除失败: " + e.getMessage());
        }
        return "redirect:/teacher/students";
    }

    // 批量导入学生页面
    @GetMapping("/students/batch-import")
    public String batchImportPage() {
        return "teacher/student/batch-import";
    }

    // 处理批量导入
    @PostMapping("/students/batch-import")
    public String batchImport(@RequestParam String studentData, Model model) {
        BatchImportResult result = teacherService.batchImportStudents(studentData);
        model.addAttribute("result", result);
        return "teacher/student/batch-import-result";
    }

    // 检查学生安排状态
    @GetMapping("/arrangements/check")
    @ResponseBody
    public Map<Long, Boolean> checkArrangements(
            @RequestParam List<Long> studentIds,
            @RequestParam Long examSessionId,
            @RequestParam String type) {
        return teacherService.checkStudentArrangements(studentIds, examSessionId, type);
    }

    // 获取路线详情
    @GetMapping("/routes/{id}/detail")
    @ResponseBody
    public RouteDetailVO getRouteDetail(@PathVariable Long id) {
        return teacherService.getRouteDetail(id);
    }

    // 获取带状态的学生列表
    @GetMapping("/students/with-status")
    @ResponseBody
    public List<StudentWithStatusVO> getStudentsWithStatus(
            @RequestParam String className,
            @RequestParam(required = false) Long examSessionId) {
        return teacherService.getStudentsWithStatus(className, examSessionId);
    }

    // 考试场次管理
    @GetMapping("/exam-sessions")
    public String examSessionManagement(Model model) {
        List<ExamSession> sessions = teacherService.getAllExamSessions();
        model.addAttribute("sessions", sessions);
        return "teacher/exam-session/management";
    }

    // 添加考试场次页面
    @GetMapping("/exam-sessions/add")
    public String addExamSessionPage(Model model) {
        model.addAttribute("examSession", new ExamSession());
        return "teacher/exam-session/add";
    }

    // 添加考试场次
    @PostMapping("/exam-sessions")
    public String addExamSession(@ModelAttribute ExamSession examSession,
                                 RedirectAttributes redirectAttributes) {
        try {
            teacherService.addExamSession(examSession);
            redirectAttributes.addFlashAttribute("success", "考试场次添加成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/exam-sessions";
    }

    // 编辑考试场次页面
    @GetMapping("/exam-sessions/{id}/edit")
    public String editExamSessionPage(@PathVariable Long id, Model model) {
        ExamSession examSession = teacherService.getExamSessionById(id);
        model.addAttribute("examSession", examSession);
        return "teacher/exam-session/edit";
    }

    // 更新考试场次
    @PostMapping("/exam-sessions/{id}")
    public String updateExamSession(@PathVariable Long id, @ModelAttribute ExamSession examSession,
                                    RedirectAttributes redirectAttributes) {
        try {
            teacherService.updateExamSession(id, examSession);
            redirectAttributes.addFlashAttribute("success", "考试场次更新成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/exam-sessions";
    }

    // 删除考试场次
    @PostMapping("/exam-sessions/{id}/delete")
    public String deleteExamSession(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            teacherService.deleteExamSession(id);
            redirectAttributes.addFlashAttribute("success", "考试场次删除成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/exam-sessions";
    }

    // 车辆管理
    @GetMapping("/buses")
    public String busManagement(Model model) {
        List<Bus> buses = teacherService.getAllBuses();
        model.addAttribute("buses", buses);
        return "teacher/bus/management";
    }

    // 添加车辆页面
    @GetMapping("/buses/add")
    public String addBusPage(Model model) {
        model.addAttribute("bus", new Bus());
        return "teacher/bus/add";
    }

    // 添加车辆
    @PostMapping("/buses")
    public String addBus(@ModelAttribute Bus bus, RedirectAttributes redirectAttributes) {
        try {
            teacherService.addBus(bus);
            redirectAttributes.addFlashAttribute("success", "车辆添加成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/buses";
    }

    // 编辑车辆页面
    @GetMapping("/buses/{id}/edit")
    public String editBusPage(@PathVariable Long id, Model model) {
        Bus bus = teacherService.getBusById(id);
        model.addAttribute("bus", bus);
        return "teacher/bus/edit";
    }

    // 更新车辆
    @PostMapping("/buses/{id}")
    public String updateBus(@PathVariable Long id, @ModelAttribute Bus bus,
                            RedirectAttributes redirectAttributes) {
        try {
            teacherService.updateBus(id, bus);
            redirectAttributes.addFlashAttribute("success", "车辆更新成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/buses";
    }

    // 删除车辆
    @PostMapping("/buses/{id}/delete")
    public String deleteBus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            teacherService.deleteBus(id);
            redirectAttributes.addFlashAttribute("success", "车辆删除成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/buses";
    }

    // 教师管理
    @GetMapping("/teachers")
    public String teacherManagement(Model model) {
        List<Teacher> teachers = teacherService.getAllTeachers();
        model.addAttribute("teachers", teachers);
        return "teacher/teacher/management";
    }

    // 添加教师页面
    @GetMapping("/teachers/add")
    public String addTeacherPage(Model model) {
        model.addAttribute("teacher", new Teacher());
        return "teacher/teacher/add";
    }

    // 添加教师
    @PostMapping("/teachers")
    public String addTeacher(@ModelAttribute Teacher teacher, RedirectAttributes redirectAttributes) {
        try {
            teacherService.addTeacher(teacher);
            redirectAttributes.addFlashAttribute("success", "教师添加成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/teachers";
    }

    // 编辑教师页面
    @GetMapping("/teachers/{id}/edit")
    public String editTeacherPage(@PathVariable Long id, Model model) {
        Teacher teacher = teacherService.getTeacherById(id);
        model.addAttribute("teacher", teacher);
        return "teacher/teacher/edit";
    }

    // 更新教师
    @PostMapping("/teachers/{id}")
    public String updateTeacher(@PathVariable Long id, @ModelAttribute Teacher teacher,
                                RedirectAttributes redirectAttributes) {
        try {
            teacherService.updateTeacher(id, teacher);
            redirectAttributes.addFlashAttribute("success", "教师更新成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/teachers";
    }

    // 删除教师
    @PostMapping("/teachers/{id}/delete")
    public String deleteTeacher(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            teacherService.deleteTeacher(id);
            redirectAttributes.addFlashAttribute("success", "教师删除成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/teachers";
    }

    // 路线管理
    @GetMapping("/routes")
    public String routeManagement(Model model) {
        List<BusRoute> routes = teacherService.getAllRoutes();
        model.addAttribute("routes", routes);
        return "teacher/route/management";
    }

    // 添加路线页面
    @GetMapping("/routes/add")
    public String addRoutePage(Model model) {
        model.addAttribute("route", new BusRoute());
        List<Bus> buses = teacherService.getAllBuses();
        List<Teacher> teachers = teacherService.getAllTeachers();
        model.addAttribute("buses", buses);
        model.addAttribute("teachers", teachers);
        return "teacher/route/add";
    }

    // 添加路线
    @PostMapping("/routes")
    public String addRoute(@ModelAttribute BusRoute route,
                           @RequestParam(required = false) List<Long> busIds,
                           @RequestParam(required = false) List<Long> teacherIds,
                           RedirectAttributes redirectAttributes) {
        try {
            teacherService.addRoute(route, busIds != null ? busIds : List.of(),
                    teacherIds != null ? teacherIds : List.of());
            redirectAttributes.addFlashAttribute("success", "路线添加成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/routes";
    }

    // 编辑路线页面
    @GetMapping("/routes/{id}/edit")
    public String editRoutePage(@PathVariable Long id, Model model) {
        BusRoute route = teacherService.getRouteById(id);
        List<Bus> buses = teacherService.getAllBuses();
        List<Teacher> teachers = teacherService.getAllTeachers();
        model.addAttribute("route", route);
        model.addAttribute("buses", buses);
        model.addAttribute("teachers", teachers);
        return "teacher/route/edit";
    }

    // 更新路线
    @PostMapping("/routes/{id}")
    public String updateRoute(@PathVariable Long id, @ModelAttribute BusRoute route,
                              @RequestParam(required = false) List<Long> busIds,
                              @RequestParam(required = false) List<Long> teacherIds,
                              RedirectAttributes redirectAttributes) {
        try {
            teacherService.updateRoute(id, route, busIds != null ? busIds : List.of(),
                    teacherIds != null ? teacherIds : List.of());
            redirectAttributes.addFlashAttribute("success", "路线更新成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/routes";
    }

    // 删除路线
    @PostMapping("/routes/{id}/delete")
    public String deleteRoute(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            teacherService.deleteRoute(id);
            redirectAttributes.addFlashAttribute("success", "路线删除成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/routes";
    }

    @GetMapping("/arrangements/departure")
    public String departureArrangementPage(
            @RequestParam(required = false) Long examSessionId,
            @RequestParam(required = false) String className,
            Model model) {
        List<ExamSession> examSessions = teacherService.getAllExamSessions();
        List<String> classes = teacherService.getAllClasses();
        List<BusRoute> routes = teacherService.getAllRoutes();
        List<Bus> buses = teacherService.getAllBuses();
        List<Teacher> teachers = teacherService.getAllTeachers();

        model.addAttribute("examSessions", examSessions);
        model.addAttribute("classes", classes);
        model.addAttribute("routes", routes);
        model.addAttribute("buses", buses);
        model.addAttribute("teachers", teachers);
        model.addAttribute("examSessionId", examSessionId);
        model.addAttribute("className", className);

        if (examSessionId != null && className != null) {
            List<Student> students = teacherService.getStudentsByClass(className);
            model.addAttribute("students", students);
        }

        return "teacher/arrangement/departure";
    }

    // 批量安排送考
    @PostMapping("/arrangements/departure/batch")
    @ResponseBody
    public BatchArrangementResult batchArrangeDeparture(@RequestBody BatchArrangementRequest request) {
        return teacherService.batchArrangeDeparture(request);
    }

    // 返程安排页面
    @GetMapping("/arrangements/return")
    public String returnArrangementPage(
            @RequestParam(required = false) Long examSessionId,
            @RequestParam(required = false) String className,
            Model model) {
        List<ExamSession> sessions = teacherService.getAllExamSessions();
        List<String> classes = teacherService.getAllClasses();
        List<BusRoute> routes = teacherService.getAllRoutes();
        List<Bus> buses = teacherService.getAllBuses();
        List<Teacher> teachers = teacherService.getAllTeachers();

        model.addAttribute("sessions", sessions);
        model.addAttribute("classes", classes);
        model.addAttribute("routes", routes);
        model.addAttribute("buses", buses);
        model.addAttribute("teachers", teachers);
        model.addAttribute("examSessionId", examSessionId);
        model.addAttribute("className", className);

        if (examSessionId != null && className != null) {
            List<Student> students = teacherService.getStudentsByClass(className);
            model.addAttribute("students", students);
        }

        return "teacher/arrangement/return";
    }

    // 批量安排返程
    @PostMapping("/arrangements/return/batch")
    @ResponseBody
    public BatchArrangementResult batchArrangeReturn(@RequestBody BatchArrangementRequest request) {
        return teacherService.batchArrangeReturn(request);
    }
}