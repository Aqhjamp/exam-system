package com.exam.teacher.vo;

import lombok.Data;

@Data
public class StudentWithStatusVO {
    private Long id;
    private String examNumber;
    private String studentId;
    private String name;
    private String className;
    private String phone;
    private boolean hasDepartureArrangement;
    private boolean hasReturnArrangement;
}