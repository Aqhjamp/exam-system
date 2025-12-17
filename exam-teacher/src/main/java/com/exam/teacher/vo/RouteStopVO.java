package com.exam.teacher.vo;

import lombok.Builder;
import lombok.Data;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
public class RouteStopVO {
    private String stopName;
    private String stopAddress;
    private Integer stopOrder;
}