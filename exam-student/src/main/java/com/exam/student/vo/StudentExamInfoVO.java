package com.exam.student.vo;

import com.exam.common.entity.Student;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class StudentExamInfoVO {
    private Student student;
    private List<ExamScheduleVO> schedules;
}