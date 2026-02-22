package com.questionpool.service;

import org.springframework.core.io.ByteArrayResource;
import java.io.InputStream;

public interface QuestionImportExportService {
    ByteArrayResource exportQuestions(Long categoryId, String type, Integer difficulty) throws Exception;
    int importQuestions(InputStream inputStream) throws Exception;
    ByteArrayResource generateTemplate() throws Exception;
}
