package com.exam.common.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "exam_departure")
public class ExamDeparture {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_session_id", nullable = false)
    private ExamSession examSession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    private BusRoute route;

    // getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public ExamSession getExamSession() { return examSession; }
    public void setExamSession(ExamSession examSession) { this.examSession = examSession; }
    public BusRoute getRoute() { return route; }
    public void setRoute(BusRoute route) { this.route = route; }

    // 添加便捷方法获取关联ID
    public Long getStudentId() {
        return student != null ? student.getId() : null;
    }

    public Long getExamSessionId() {
        return examSession != null ? examSession.getId() : null;
    }

    public Long getRouteId() {
        return route != null ? route.getId() : null;
    }
}