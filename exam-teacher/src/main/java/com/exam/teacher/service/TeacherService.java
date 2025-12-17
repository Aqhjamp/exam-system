package com.exam.teacher.service;

import com.exam.common.entity.*;
import com.exam.common.repository.*;
import com.exam.teacher.vo.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

// ... 其他代码

@Service
@Transactional
public class TeacherService {

    private final StudentRepository studentRepository;
    private final ExamSessionRepository examSessionRepository;
    private final BusRepository busRepository;
    private final TeacherRepository teacherRepository;
    private final BusRouteRepository busRouteRepository;
    private final RouteStopRepository routeStopRepository;
    private final RouteBusRepository routeBusRepository;
    private final RouteTeacherRepository routeTeacherRepository;
    private final ExamDepartureRepository examDepartureRepository;
    private final ExamReturnRepository examReturnRepository;

    public TeacherService(StudentRepository studentRepository,
                          ExamSessionRepository examSessionRepository,
                          BusRepository busRepository,
                          TeacherRepository teacherRepository,
                          BusRouteRepository busRouteRepository,
                          RouteStopRepository routeStopRepository,
                          RouteBusRepository routeBusRepository,
                          RouteTeacherRepository routeTeacherRepository,
                          ExamDepartureRepository examDepartureRepository,
                          ExamReturnRepository examReturnRepository) {
        this.studentRepository = studentRepository;
        this.examSessionRepository = examSessionRepository;
        this.busRepository = busRepository;
        this.teacherRepository = teacherRepository;
        this.busRouteRepository = busRouteRepository;
        this.routeStopRepository = routeStopRepository;
        this.routeBusRepository = routeBusRepository;
        this.routeTeacherRepository = routeTeacherRepository;
        this.examDepartureRepository = examDepartureRepository;
        this.examReturnRepository = examReturnRepository;
    }

    // 获取所有班级
    public List<String> getAllClasses() {
        return studentRepository.findAllDistinctClassNames();
    }

    // 分页获取学生
    public Page<Student> getStudentsByClass(String className, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        if (className == null || className.isEmpty()) {
            return studentRepository.findAll(pageable);
        }
        return studentRepository.findByClassName(className, pageable);
    }

    // 根据班级获取学生列表
    public List<Student> getStudentsByClass(String className) {
        return studentRepository.findByClassName(className);
    }

    public StudentDetailVO getStudentDetail(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("学生不存在"));

        // 获取送考安排
        List<ExamDeparture> departures = examDepartureRepository.findByStudentIdWithDetails(studentId);
        // 获取返程安排
        List<ExamReturn> returns = examReturnRepository.findByStudentIdWithDetails(studentId);

        List<StudentExamVO> examList = new ArrayList<>();

        // 处理送考安排
        for (ExamDeparture departure : departures) {
            StudentExamVO examVO = StudentExamVO.builder()
                    .examDate(departure.getExamSession().getExamDate())
                    .timePeriod(departure.getExamSession().getTimePeriod())
                    .subject(departure.getExamSession().getSubject())
                    .location(departure.getExamSession().getLocation())
                    .routeName(departure.getRoute().getRouteName())
                    .departureTime(departure.getRoute().getDepartureTime())
                    .returnTime(departure.getRoute().getReturnTime())
                    .type("送考")
                    .build();
            examList.add(examVO);
        }

        // 处理返程安排
        for (ExamReturn returnArr : returns) {
            StudentExamVO examVO = StudentExamVO.builder()
                    .examDate(returnArr.getExamSession().getExamDate())
                    .timePeriod(returnArr.getExamSession().getTimePeriod())
                    .subject(returnArr.getExamSession().getSubject())
                    .location(returnArr.getExamSession().getLocation())
                    .routeName(returnArr.getRoute().getRouteName())
                    .departureTime(returnArr.getRoute().getDepartureTime())
                    .returnTime(returnArr.getRoute().getReturnTime())
                    .type("返程")
                    .build();
            examList.add(examVO);
        }

        return StudentDetailVO.builder()
                .student(student)
                .exams(examList)
                .build();
    }
    private StudentExamVO createStudentExamVO(ExamDeparture departure, String type) {
        return StudentExamVO.builder()
                .examDate(departure.getExamSession().getExamDate())
                .timePeriod(departure.getExamSession().getTimePeriod())
                .subject(departure.getExamSession().getSubject())
                .location(departure.getExamSession().getLocation())
                .routeName(departure.getRoute().getRouteName())
                .departureTime(departure.getRoute().getDepartureTime())
                .returnTime(departure.getRoute().getReturnTime())
                .type(type)
                .build();
    }

    private StudentExamVO createStudentExamVO(ExamReturn returnArr, String type) {
        return StudentExamVO.builder()
                .examDate(returnArr.getExamSession().getExamDate())
                .timePeriod(returnArr.getExamSession().getTimePeriod())
                .subject(returnArr.getExamSession().getSubject())
                .location(returnArr.getExamSession().getLocation())
                .routeName(returnArr.getRoute().getRouteName())
                .departureTime(returnArr.getRoute().getDepartureTime())
                .returnTime(returnArr.getRoute().getReturnTime())
                .type(type)
                .build();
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
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("学生不存在: " + id));
        studentRepository.delete(student);
    }

    // 批量导入学生
    public BatchImportResult batchImportStudents(String studentData) {
        BatchImportResult result = new BatchImportResult();
        String[] lines = studentData.split("\n");
        Pattern pattern = Pattern.compile(",");

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;

            String[] parts = pattern.split(line);
            if (parts.length < 4) {
                result.addError(i + 1, "格式错误: 每行应包含准考证号,学号,姓名,班级");
                continue;
            }

            try {
                String examNumber = parts[0].trim();

                // 检查准考证号是否重复
                if (studentRepository.findByExamNumber(examNumber).isPresent()) {
                    result.addError(i + 1, "准考证号已存在: " + examNumber);
                    continue;
                }

                Student student = new Student();
                student.setExamNumber(examNumber);
                student.setStudentId(parts[1].trim());
                student.setName(parts[2].trim());
                student.setClassName(parts[3].trim());
                if (parts.length > 4) {
                    student.setPhone(parts[4].trim());
                }

                studentRepository.save(student);
                result.incrementSuccess();
            } catch (Exception e) {
                result.addError(i + 1, e.getMessage());
            }
        }

        return result;
    }

    // 考试场次管理
    public List<ExamSession> getAllExamSessions() {
        return examSessionRepository.findAll();
    }

    public ExamSession getExamSessionById(Long id) {
        return examSessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("考试场次不存在: " + id));
    }

    public ExamSession addExamSession(ExamSession examSession) {
        return examSessionRepository.save(examSession);
    }

    public ExamSession updateExamSession(Long id, ExamSession examSession) {
        ExamSession existing = getExamSessionById(id);
        existing.setExamDate(examSession.getExamDate());
        existing.setTimePeriod(examSession.getTimePeriod());
        existing.setLocation(examSession.getLocation());
        existing.setSubject(examSession.getSubject());
        return examSessionRepository.save(existing);
    }

    public void deleteExamSession(Long id) {
        ExamSession examSession = getExamSessionById(id);
        examSessionRepository.delete(examSession);
    }

    // 车辆管理
    public List<Bus> getAllBuses() {
        return busRepository.findAll();
    }

    public Bus getBusById(Long id) {
        return busRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("车辆不存在: " + id));
    }

    public Bus addBus(Bus bus) {
        // 检查车牌号是否重复
        if (busRepository.findAll().stream()
                .anyMatch(b -> b.getBusNumber().equals(bus.getBusNumber()))) {
            throw new RuntimeException("车牌号已存在: " + bus.getBusNumber());
        }
        return busRepository.save(bus);
    }

    public Bus updateBus(Long id, Bus bus) {
        Bus existing = getBusById(id);
        // 检查车牌号是否重复（排除自己）
        if (!existing.getBusNumber().equals(bus.getBusNumber())) {
            if (busRepository.findAll().stream()
                    .anyMatch(b -> b.getBusNumber().equals(bus.getBusNumber()) && !b.getId().equals(id))) {
                throw new RuntimeException("车牌号已存在: " + bus.getBusNumber());
            }
        }
        existing.setBusNumber(bus.getBusNumber());
        existing.setCapacity(bus.getCapacity());
        return busRepository.save(existing);
    }

    public void deleteBus(Long id) {
        Bus bus = getBusById(id);
        busRepository.delete(bus);
    }
    // 获取带状态的学生列表
    public List<StudentWithStatusVO> getStudentsWithStatus(String className, Long examSessionId) {
        List<Student> students = studentRepository.findByClassName(className);
        return students.stream().map(student -> {
            StudentWithStatusVO vo = new StudentWithStatusVO();
            vo.setId(student.getId());
            vo.setExamNumber(student.getExamNumber());
            vo.setStudentId(student.getStudentId());
            vo.setName(student.getName());
            vo.setClassName(student.getClassName());
            vo.setPhone(student.getPhone());

            // 检查是否有送考安排
            if (examSessionId != null) {
                boolean hasDeparture = examDepartureRepository
                        .findByStudentIdAndExamSessionId(student.getId(), examSessionId)
                        .isPresent();
                vo.setHasDepartureArrangement(hasDeparture);

                // 检查是否有返程安排
                boolean hasReturn = examReturnRepository
                        .findByStudentIdAndExamSessionId(student.getId(), examSessionId)
                        .isPresent();
                vo.setHasReturnArrangement(hasReturn);
            }

            return vo;
        }).collect(Collectors.toList());
    }

    public RouteDetailVO getRouteDetail(Long routeId) {
        BusRoute route = getRouteById(routeId);

        List<String> busNumbers = route.getBuses().stream()
                .map(routeBus -> routeBus.getBus().getBusNumber())
                .collect(Collectors.toList());

        List<String> teacherNames = route.getTeachers().stream()
                .map(routeTeacher -> routeTeacher.getTeacher().getName() + "(" + routeTeacher.getTeacher().getPhone() + ")")
                .collect(Collectors.toList());

        List<RouteStopVO> stops = route.getStops().stream()
                .map(stop -> RouteStopVO.builder()
                        .stopName(stop.getStopName())
                        .stopAddress(stop.getStopAddress())
                        .stopOrder(stop.getStopOrder())
                        .build())
                .collect(Collectors.toList());

        return RouteDetailVO.builder()
                .id(route.getId())
                .routeName(route.getRouteName())
                .description(route.getDescription())
                .departureTime(route.getDepartureTime())
                .returnTime(route.getReturnTime())
                .busNumbers(busNumbers)
                .teacherNames(teacherNames)
                .stops(stops)
                .build();
    }

    // 检查学生是否有安排
    public Map<Long, Boolean> checkStudentArrangements(List<Long> studentIds, Long examSessionId, String type) {
        Map<Long, Boolean> result = new HashMap<>();
        for (Long studentId : studentIds) {
            boolean hasArrangement = false;
            if ("departure".equals(type)) {
                hasArrangement = examDepartureRepository
                        .findByStudentIdAndExamSessionId(studentId, examSessionId)
                        .isPresent();
            } else if ("return".equals(type)) {
                hasArrangement = examReturnRepository
                        .findByStudentIdAndExamSessionId(studentId, examSessionId)
                        .isPresent();
            }
            result.put(studentId, hasArrangement);
        }
        return result;
    }
    // 教师管理
    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    public Teacher getTeacherById(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("教师不存在: " + id));
    }

    public Teacher addTeacher(Teacher teacher) {
        return teacherRepository.save(teacher);
    }

    public Teacher updateTeacher(Long id, Teacher teacher) {
        Teacher existing = getTeacherById(id);
        existing.setName(teacher.getName());
        existing.setPhone(teacher.getPhone());
        return teacherRepository.save(existing);
    }

    public void deleteTeacher(Long id) {
        Teacher teacher = getTeacherById(id);
        teacherRepository.delete(teacher);
    }

    // 路线管理
    public List<BusRoute> getAllRoutes() {
        return busRouteRepository.findAll();
    }

    public BusRoute getRouteById(Long id) {
        return busRouteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("路线不存在: " + id));
    }

    @Transactional
    public BusRoute addRoute(BusRoute route, List<Long> busIds, List<Long> teacherIds) {
        // 保存路线
        BusRoute savedRoute = busRouteRepository.save(route);

        // 保存车辆关联
        for (Long busId : busIds) {
            Bus bus = busRepository.findById(busId)
                    .orElseThrow(() -> new RuntimeException("车辆不存在: " + busId));

            RouteBus routeBus = new RouteBus();
            routeBus.setRoute(savedRoute);
            routeBus.setBus(bus);
            routeBusRepository.save(routeBus);
        }

        // 保存教师关联
        for (Long teacherId : teacherIds) {
            Teacher teacher = teacherRepository.findById(teacherId)
                    .orElseThrow(() -> new RuntimeException("教师不存在: " + teacherId));

            RouteTeacher routeTeacher = new RouteTeacher();
            routeTeacher.setRoute(savedRoute);
            routeTeacher.setTeacher(teacher);
            routeTeacherRepository.save(routeTeacher);
        }

        return savedRoute;
    }

    @Transactional
    public BusRoute updateRoute(Long id, BusRoute route, List<Long> busIds, List<Long> teacherIds) {
        BusRoute existing = getRouteById(id);
        existing.setRouteName(route.getRouteName());
        existing.setDescription(route.getDescription());
        existing.setDepartureTime(route.getDepartureTime());
        existing.setReturnTime(route.getReturnTime());

        BusRoute savedRoute = busRouteRepository.save(existing);

        // 删除原有车辆关联
        List<RouteBus> existingBuses = savedRoute.getBuses();
        routeBusRepository.deleteAll(existingBuses);
        savedRoute.getBuses().clear();

        // 重新添加车辆关联
        for (Long busId : busIds) {
            Bus bus = busRepository.findById(busId)
                    .orElseThrow(() -> new RuntimeException("车辆不存在: " + busId));

            RouteBus routeBus = new RouteBus();
            routeBus.setRoute(savedRoute);
            routeBus.setBus(bus);
            routeBusRepository.save(routeBus);
            savedRoute.getBuses().add(routeBus);
        }

        // 删除原有教师关联
        List<RouteTeacher> existingTeachers = savedRoute.getTeachers();
        routeTeacherRepository.deleteAll(existingTeachers);
        savedRoute.getTeachers().clear();

        // 重新添加教师关联
        for (Long teacherId : teacherIds) {
            Teacher teacher = teacherRepository.findById(teacherId)
                    .orElseThrow(() -> new RuntimeException("教师不存在: " + teacherId));

            RouteTeacher routeTeacher = new RouteTeacher();
            routeTeacher.setRoute(savedRoute);
            routeTeacher.setTeacher(teacher);
            routeTeacherRepository.save(routeTeacher);
            savedRoute.getTeachers().add(routeTeacher);
        }

        return savedRoute;
    }

    public void deleteRoute(Long id) {
        BusRoute route = getRouteById(id);
        busRouteRepository.delete(route);
    }

    // 送考安排
    public BatchArrangementResult batchArrangeDeparture(BatchArrangementRequest request) {
        BatchArrangementResult result = new BatchArrangementResult();

        // 创建新的路线组合
        BusRoute newRoute = createRouteFromRequest(request);
        BusRoute savedRoute = busRouteRepository.save(newRoute);

        for (Long studentId : request.getStudentIds()) {
            try {
                Student student = studentRepository.findById(studentId)
                        .orElseThrow(() -> new RuntimeException("学生不存在: " + studentId));
                ExamSession examSession = examSessionRepository.findById(request.getExamSessionId())
                        .orElseThrow(() -> new RuntimeException("考试场次不存在: " + request.getExamSessionId()));

                // 检查是否已安排
                if (examDepartureRepository.findByStudentIdAndExamSessionId(studentId, request.getExamSessionId()).isPresent()) {
                    result.addFailure(studentId, "该学生在此考试场次已有送考安排");
                    continue;
                }

                ExamDeparture departure = new ExamDeparture();
                departure.setStudent(student);
                departure.setExamSession(examSession);
                departure.setRoute(savedRoute);
                examDepartureRepository.save(departure);
                result.addSuccess(studentId);
            } catch (Exception e) {
                result.addFailure(studentId, e.getMessage());
            }
        }
        return result;
    }

    // 返程安排
    public BatchArrangementResult batchArrangeReturn(BatchArrangementRequest request) {
        BatchArrangementResult result = new BatchArrangementResult();

        // 创建新的路线组合
        BusRoute newRoute = createRouteFromRequest(request);
        BusRoute savedRoute = busRouteRepository.save(newRoute);

        for (Long studentId : request.getStudentIds()) {
            try {
                Student student = studentRepository.findById(studentId)
                        .orElseThrow(() -> new RuntimeException("学生不存在: " + studentId));
                ExamSession examSession = examSessionRepository.findById(request.getExamSessionId())
                        .orElseThrow(() -> new RuntimeException("考试场次不存在: " + request.getExamSessionId()));

                // 检查是否已安排
                if (examReturnRepository.findByStudentIdAndExamSessionId(studentId, request.getExamSessionId()).isPresent()) {
                    result.addFailure(studentId, "该学生在此考试场次已有返程安排");
                    continue;
                }

                ExamReturn examReturn = new ExamReturn();
                examReturn.setStudent(student);
                examReturn.setExamSession(examSession);
                examReturn.setRoute(savedRoute);
                examReturnRepository.save(examReturn);
                result.addSuccess(studentId);
            } catch (Exception e) {
                result.addFailure(studentId, e.getMessage());
            }
        }
        return result;
    }

    // 创建新的路线（根据请求参数）
    private BusRoute createRouteFromRequest(BatchArrangementRequest request) {
        BusRoute route = new BusRoute();
        route.setRouteName(request.getRouteName() != null ? request.getRouteName() : "自定义路线");
        route.setDescription("自定义安排的路线");
        route.setDepartureTime(request.getDepartureTime());
        route.setReturnTime(request.getReturnTime());
        return route;
    }

    // 获取学生考试统计
    public Map<String, Object> getStudentExamStats(String className) {
        Map<String, Object> stats = new HashMap<>();

        List<Student> students = getStudentsByClass(className);
        stats.put("studentCount", students.size());

        // 统计每个学生的考试场次
        List<Map<String, Object>> studentStats = new ArrayList<>();
        for (Student student : students) {
            List<ExamDeparture> departures = examDepartureRepository.findByStudentId(student.getId());
            List<ExamReturn> returns = examReturnRepository.findByStudentId(student.getId());

            Map<String, Object> stat = new HashMap<>();
            stat.put("student", student);
            stat.put("departureCount", departures.size());
            stat.put("returnCount", returns.size());
            stat.put("totalExams", departures.size() + returns.size());

            // 获取具体的考试信息
            List<String> examInfo = new ArrayList<>();
            for (ExamDeparture departure : departures) {
                examInfo.add(departure.getExamSession().getSubject() + " - " +
                        departure.getExamSession().getExamDate() + " (送考)");
            }
            for (ExamReturn returnArr : returns) {
                examInfo.add(returnArr.getExamSession().getSubject() + " - " +
                        returnArr.getExamSession().getExamDate() + " (返程)");
            }
            stat.put("examDetails", examInfo);

            studentStats.add(stat);
        }

        stats.put("studentStats", studentStats);
        return stats;
    }
}