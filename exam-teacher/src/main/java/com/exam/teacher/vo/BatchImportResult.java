package com.exam.teacher.vo;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class BatchImportResult {
    private int total;
    private int success;
    private List<String> errors = new ArrayList<>();

    public void incrementSuccess() {
        success++;
        total++;
    }

    public void addError(int line, String message) {
        errors.add("第" + line + "行: " + message);
        total++;
    }
}