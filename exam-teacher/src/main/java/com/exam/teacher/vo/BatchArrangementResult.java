package com.exam.teacher.vo;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class BatchArrangementResult {
    private int total;
    private int success;
    private List<String> failures = new ArrayList<>();

    public void addSuccess(Long studentId) {
        success++;
        total++;
    }

    public void addFailure(Long studentId, String message) {
        failures.add("学生ID " + studentId + ": " + message);
        total++;
    }
}