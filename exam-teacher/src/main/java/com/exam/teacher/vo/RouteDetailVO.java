package com.exam.teacher.vo;

import lombok.Builder;
import lombok.Data;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
public class RouteDetailVO {
    private Long id;
    private String routeName;
    private String description;
    private LocalTime departureTime;
    private LocalTime returnTime;
    private List<String> busNumbers;
    private List<String> teacherNames;
    private List<RouteStopVO> stops;
}
