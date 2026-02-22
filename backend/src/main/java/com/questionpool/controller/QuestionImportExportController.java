package com.questionpool.controller;

import com.questionpool.common.Result;
import com.questionpool.entity.Question;
import com.questionpool.service.QuestionImportExportService;
import com.questionpool.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/admin/questions")
@CrossOrigin
public class QuestionImportExportController {
    
    @Autowired
    private QuestionImportExportService importExportService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping("/export")
    public ResponseEntity<Resource> exportQuestions(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(required = false) String token) {
        try {
            if (token == null || !jwtUtil.validateToken(token)) {
                return ResponseEntity.status(401).build();
            }
            
            ByteArrayResource resource = importExportService.exportQuestions(categoryId, type, difficulty);
            String filename = "questions_" + System.currentTimeMillis() + ".xlsx";
            String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
            
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFilename)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/import")
    public Result<String> importQuestions(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error("请选择文件");
            }
            
            String filename = file.getOriginalFilename();
            if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
                return Result.error("只支持Excel文件格式（.xlsx或.xls）");
            }
            
            int count = importExportService.importQuestions(file.getInputStream());
            return Result.success("成功导入 " + count + " 道题目");
        } catch (Exception e) {
            return Result.error("导入失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/template")
    public ResponseEntity<Resource> downloadTemplate(@RequestParam(required = false) String token) {
        try {
            if (token == null || !jwtUtil.validateToken(token)) {
                return ResponseEntity.status(401).build();
            }
            
            ByteArrayResource resource = importExportService.generateTemplate();
            String filename = "question_template.xlsx";
            String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
            
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFilename)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
