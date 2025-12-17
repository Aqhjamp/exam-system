package com.exam.student;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EntityScan("com.exam.common.entity")
@EnableJpaRepositories("com.exam.common.repository")
public class StudentJpaConfig {
    // 简化配置，使用Spring Boot自动配置
}