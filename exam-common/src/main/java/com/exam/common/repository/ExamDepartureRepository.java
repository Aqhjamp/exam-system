package com.exam.common.repository;

import com.exam.common.entity.ExamDeparture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExamDepartureRepository extends JpaRepository<ExamDeparture, Long> {
    @Query("SELECT ed FROM ExamDeparture ed WHERE ed.student.id = :studentId")
    List<ExamDeparture> findByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT ed FROM ExamDeparture ed WHERE ed.examSession.id = :examSessionId")
    List<ExamDeparture> findByExamSessionId(@Param("examSessionId") Long examSessionId);

    @Query("SELECT ed FROM ExamDeparture ed WHERE ed.route.id = :routeId")
    List<ExamDeparture> findByRouteId(@Param("routeId") Long routeId);

    @Query("SELECT ed FROM ExamDeparture ed WHERE ed.student.id = :studentId AND ed.examSession.id = :examSessionId")
    Optional<ExamDeparture> findByStudentIdAndExamSessionId(@Param("studentId") Long studentId,
                                                            @Param("examSessionId") Long examSessionId);

    @Query("SELECT ed FROM ExamDeparture ed " +
            "JOIN FETCH ed.route r " +
            "JOIN FETCH ed.examSession es " +
            "LEFT JOIN FETCH r.buses rb " +
            "LEFT JOIN FETCH rb.bus b " +
            "LEFT JOIN FETCH r.teachers rt " +
            "LEFT JOIN FETCH rt.teacher t " +
            "WHERE ed.student.id = :studentId")
    List<ExamDeparture> findByStudentIdWithDetails(@Param("studentId") Long studentId);
}