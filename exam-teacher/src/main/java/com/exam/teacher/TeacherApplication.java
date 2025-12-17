package com.exam.teacher;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.exam.teacher", "com.exam.common"})
@EntityScan(basePackages = {"com.exam.common.entity"})
@EnableJpaRepositories(basePackages = {"com.exam.common.repository"})
public class TeacherApplication {
    public static void main(String[] args) {
        System.out.println("=== 开始启动 Teacher 应用 ===");
        SpringApplication.run(TeacherApplication.class, args);
        System.out.println("=== Teacher 应用启动完成 ===");
    }
}