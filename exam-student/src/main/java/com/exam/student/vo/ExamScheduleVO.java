package com.exam.student.vo;

import com.exam.common.entity.TimePeriod;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
public class ExamScheduleVO {
    private LocalDate examDate;
    private TimePeriod timePeriod;
    private String location;
    private String subject;
    private String busNumbers;
    private String teacherInfo;
    private LocalTime departureTime;
    private LocalTime returnTime;
    private String routeName;
    private String type; // 送考/返程
}