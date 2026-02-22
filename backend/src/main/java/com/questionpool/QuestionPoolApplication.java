package com.questionpool;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.questionpool.mapper")
public class QuestionPoolApplication {
    public static void main(String[] args) {
        SpringApplication.run(QuestionPoolApplication.class, args);
    }
}
