package com.exam.teacher.vo;

import com.exam.common.entity.Student;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class StudentDetailVO {
    private Student student;
    private List<StudentExamVO> exams;
}