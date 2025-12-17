package com.exam.teacher.vo;

import lombok.Data;
import java.time.LocalTime;
import java.util.List;

@Data
public class BatchArrangementRequest {
    private List<Long> studentIds;
    private Long examSessionId;
    private Long routeId;
    private String routeName;
    private LocalTime departureTime;
    private LocalTime returnTime;
    private List<Long> busIds;
    private List<Long> teacherIds;
}