package com.exam.student.service;

import com.exam.common.entity.*;
import com.exam.common.repository.*;
import com.exam.student.vo.StudentExamInfoVO;
import com.exam.student.vo.ExamScheduleVO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final ExamDepartureRepository examDepartureRepository;
    private final ExamReturnRepository examReturnRepository;
    private final BusRouteRepository busRouteRepository;

    public StudentService(StudentRepository studentRepository,
                          ExamDepartureRepository examDepartureRepository,
                          ExamReturnRepository examReturnRepository,
                          BusRouteRepository busRouteRepository) {
        this.studentRepository = studentRepository;
        this.examDepartureRepository = examDepartureRepository;
        this.examReturnRepository = examReturnRepository;
        this.busRouteRepository = busRouteRepository;
    }

    // 获取学生考试信息
    public StudentExamInfoVO getStudentExamInfo(String examNumber) {
        Student student = studentRepository.findByExamNumber(examNumber)
                .orElseThrow(() -> new RuntimeException("未找到准考证号: " + examNumber));

        // 使用 JOIN FETCH 避免 N+1 查询
        List<ExamDeparture> departures = examDepartureRepository.findByStudentIdWithDetails(student.getId());
        List<ExamReturn> returns = examReturnRepository.findByStudentIdWithDetails(student.getId());

        List<ExamScheduleVO> schedules = new ArrayList<>();

        // 处理送考安排
        for (ExamDeparture departure : departures) {
            ExamScheduleVO schedule = createExamScheduleVO(departure, "送考");
            schedules.add(schedule);
        }

        // 处理返程安排
        for (ExamReturn returnArr : returns) {
            ExamScheduleVO schedule = createExamScheduleVO(returnArr, "返程");
            schedules.add(schedule);
        }

        return StudentExamInfoVO.builder()
                .student(student)
                .schedules(schedules)
                .build();
    }

    // 学生管理 - 分页查询
    public Page<Student> getAllStudents(int page, int size, String className) {
        Pageable pageable = PageRequest.of(page, size);
        if (className != null && !className.isEmpty()) {
            return studentRepository.findByClassName(className, pageable);
        }
        return studentRepository.findAll(pageable);
    }

    // 获取所有班级
    public List<String> getAllClasses() {
        return studentRepository.findAllDistinctClassNames();
    }

    // 根据班级获取学生
    public List<Student> getStudentsByClass(String className) {
        return studentRepository.findByClassName(className);
    }

    // 添加学生
    public Student addStudent(Student student) {
        // 检查准考证号是否重复
        if (studentRepository.findByExamNumber(student.getExamNumber()).isPresent()) {
            throw new RuntimeException("准考证号已存在: " + student.getExamNumber());
        }
        // 检查学号是否重复
        if (studentRepository.findByStudentId(student.getStudentId()).isPresent()) {
            throw new RuntimeException("学号已存在: " + student.getStudentId());
        }
        return studentRepository.save(student);
    }

    // 更新学生
    public Student updateStudent(Long id, Student studentDetails) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("学生不存在: " + id));

        // 如果修改了准考证号，检查是否重复
        if (!student.getExamNumber().equals(studentDetails.getExamNumber())) {
            if (studentRepository.findByExamNumber(studentDetails.getExamNumber()).isPresent()) {
                throw new RuntimeException("准考证号已存在: " + studentDetails.getExamNumber());
            }
        }

        // 如果修改了学号，检查是否重复
        if (!student.getStudentId().equals(studentDetails.getStudentId())) {
            if (studentRepository.findByStudentId(studentDetails.getStudentId()).isPresent()) {
                throw new RuntimeException("学号已存在: " + studentDetails.getStudentId());
            }
        }

        student.setExamNumber(studentDetails.getExamNumber());
        student.setStudentId(studentDetails.getStudentId());
        student.setName(studentDetails.getName());
        student.setClassName(studentDetails.getClassName());
        student.setPhone(studentDetails.getPhone());

        return studentRepository.save(student);
    }

    // 删除学生
    public void deleteStudent(Long id) {
        // 检查学生是否有考试安排
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("学生不存在: " + id));

        // 检查是否有送考安排
        List<ExamDeparture> departures = examDepartureRepository.findByStudentId(student.getId());
        if (!departures.isEmpty()) {
            throw new RuntimeException("该学生有送考安排，无法删除");
        }

        // 检查是否有返程安排
        List<ExamReturn> returns = examReturnRepository.findByStudentId(student.getId());
        if (!returns.isEmpty()) {
            throw new RuntimeException("该学生有返程安排，无法删除");
        }

        studentRepository.delete(student);
    }

    // 批量删除学生
    public void batchDeleteStudents(List<Long> studentIds) {
        for (Long studentId : studentIds) {
            deleteStudent(studentId);
        }
    }

    private ExamScheduleVO createExamScheduleVO(ExamDeparture departure, String type) {
        BusRoute route = departure.getRoute();
        ExamSession session = departure.getExamSession();

        String busNumbers = extractBusNumbers(route);
        String teacherNames = extractTeacherNames(route);

        return ExamScheduleVO.builder()
                .examDate(session != null ? session.getExamDate() : null)
                .timePeriod(session != null ? session.getTimePeriod() : null)
                .location(session != null ? session.getLocation() : "")
                .subject(session != null ? session.getSubject() : "")
                .busNumbers(busNumbers)
                .teacherInfo(teacherNames)
                .departureTime(route != null ? route.getDepartureTime() : null)
                .returnTime(route != null ? route.getReturnTime() : null)
                .routeName(route != null ? route.getRouteName() : "")
                .type(type)
                .build();
    }

    private ExamScheduleVO createExamScheduleVO(ExamReturn returnArr, String type) {
        BusRoute route = returnArr.getRoute();
        ExamSession session = returnArr.getExamSession();

        String busNumbers = extractBusNumbers(route);
        String teacherNames = extractTeacherNames(route);

        return ExamScheduleVO.builder()
                .examDate(session != null ? session.getExamDate() : null)
                .timePeriod(session != null ? session.getTimePeriod() : null)
                .location(session != null ? session.getLocation() : "")
                .subject(session != null ? session.getSubject() : "")
                .busNumbers(busNumbers)
                .teacherInfo(teacherNames)
                .departureTime(route != null ? route.getDepartureTime() : null)
                .returnTime(route != null ? route.getReturnTime() : null)
                .routeName(route != null ? route.getRouteName() : "")
                .type(type)
                .build();
    }

    private String extractBusNumbers(BusRoute route) {
        if (route != null && route.getBuses() != null) {
            return route.getBuses().stream()
                    .map(routeBus -> routeBus.getBus() != null ? routeBus.getBus().getBusNumber() : "")
                    .filter(busNumber -> !busNumber.isEmpty())
                    .collect(Collectors.joining(", "));
        }
        return "";
    }

    private String extractTeacherNames(BusRoute route) {
        if (route != null && route.getTeachers() != null) {
            return route.getTeachers().stream()
                    .map(routeTeacher -> {
                        if (routeTeacher.getTeacher() != null) {
                            return routeTeacher.getTeacher().getName() + "(" + routeTeacher.getTeacher().getPhone() + ")";
                        }
                        return "";
                    })
                    .filter(teacherInfo -> !teacherInfo.isEmpty())
                    .collect(Collectors.joining(", "));
        }
        return "";
    }
}