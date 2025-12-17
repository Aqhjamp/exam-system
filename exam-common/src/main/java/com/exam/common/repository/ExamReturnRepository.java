package com.exam.common.repository;

import com.exam.common.entity.ExamReturn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExamReturnRepository extends JpaRepository<ExamReturn, Long> {
    @Query("SELECT er FROM ExamReturn er WHERE er.student.id = :studentId")
    List<ExamReturn> findByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT er FROM ExamReturn er WHERE er.examSession.id = :examSessionId")
    List<ExamReturn> findByExamSessionId(@Param("examSessionId") Long examSessionId);

    @Query("SELECT er FROM ExamReturn er WHERE er.route.id = :routeId")
    List<ExamReturn> findByRouteId(@Param("routeId") Long routeId);

    @Query("SELECT er FROM ExamReturn er WHERE er.student.id = :studentId AND er.examSession.id = :examSessionId")
    Optional<ExamReturn> findByStudentIdAndExamSessionId(@Param("studentId") Long studentId,
                                                         @Param("examSessionId") Long examSessionId);

    @Query("SELECT er FROM ExamReturn er " +
            "JOIN FETCH er.route r " +
            "JOIN FETCH er.examSession es " +
            "LEFT JOIN FETCH r.buses rb " +
            "LEFT JOIN FETCH rb.bus b " +
            "LEFT JOIN FETCH r.teachers rt " +
            "LEFT JOIN FETCH rt.teacher t " +
            "WHERE er.student.id = :studentId")
    List<ExamReturn> findByStudentIdWithDetails(@Param("studentId") Long studentId);
}