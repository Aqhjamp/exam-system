package com.exam.common.repository;

import com.exam.common.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByExamNumber(String examNumber);
    Optional<Student> findByStudentId(String studentId);
    List<Student> findByClassName(String className);
    Page<Student> findByClassName(String className, Pageable pageable);
    Page<Student> findAll(Pageable pageable);

    @Query("SELECT DISTINCT s.className FROM Student s")
    List<String> findAllDistinctClassNames();

    List<Student> findByClassNameIn(List<String> classNames);

    @Query("SELECT s FROM Student s WHERE " +
            "s.name LIKE %:keyword% OR " +
            "s.studentId LIKE %:keyword% OR " +
            "s.examNumber LIKE %:keyword%")
    Page<Student> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT s FROM Student s WHERE " +
            "s.className = :className AND " +
            "(s.name LIKE %:keyword% OR s.studentId LIKE %:keyword% OR s.examNumber LIKE %:keyword%)")
    Page<Student> searchByClassAndKeyword(@Param("className") String className,
                                          @Param("keyword") String keyword,
                                          Pageable pageable);
}