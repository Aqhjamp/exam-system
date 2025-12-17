package com.exam.common.repository;

import com.exam.common.entity.RouteTeacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RouteTeacherRepository extends JpaRepository<RouteTeacher, Long> {
    @Query("SELECT rt FROM RouteTeacher rt WHERE rt.teacher.id = :teacherId")
    List<RouteTeacher> findByTeacherId(@Param("teacherId") Long teacherId);
}