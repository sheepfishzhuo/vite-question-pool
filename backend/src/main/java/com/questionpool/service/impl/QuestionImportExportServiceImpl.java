package com.questionpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questionpool.entity.Question;
import com.questionpool.mapper.QuestionMapper;
import com.questionpool.service.QuestionImportExportService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class QuestionImportExportServiceImpl implements QuestionImportExportService {
    
    @Autowired
    private QuestionMapper questionMapper;
    
    @Override
    public ByteArrayResource exportQuestions(Long categoryId, String type, Integer difficulty) throws Exception {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            wrapper.eq(Question::getCategoryId, categoryId);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Question::getType, type);
        }
        if (difficulty != null) {
            wrapper.eq(Question::getDifficulty, difficulty);
        }
        
        List<Question> questions = questionMapper.selectList(wrapper);
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("题目列表");
            
            Row headerRow = sheet.createRow(0);
            String[] headers = {"题目标题", "题目内容", "题目类型", "选项A", "选项B", "选项C", "选项D", "选项E", "选项F", "答案", "解析", "难度", "分类ID", "考试类型", "年份", "来源"};
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            for (int i = 0; i < questions.size(); i++) {
                Question q = questions.get(i);
                Row row = sheet.createRow(i + 1);
                
                row.createCell(0).setCellValue(q.getTitle() != null ? q.getTitle() : "");
                row.createCell(1).setCellValue(q.getContent() != null ? q.getContent() : "");
                row.createCell(2).setCellValue(getTypeName(q.getType()));
                
                List<OptionItem> options = parseOptions(q.getOptions());
                for (int j = 0; j < 6; j++) {
                    if (j < options.size()) {
                        row.createCell(3 + j).setCellValue(options.get(j).value);
                    } else {
                        row.createCell(3 + j).setCellValue("");
                    }
                }
                
                row.createCell(9).setCellValue(q.getAnswer() != null ? q.getAnswer() : "");
                row.createCell(10).setCellValue(q.getAnalysis() != null ? q.getAnalysis() : "");
                row.createCell(11).setCellValue(q.getDifficulty() != null ? q.getDifficulty() : 1);
                row.createCell(12).setCellValue(q.getCategoryId() != null ? q.getCategoryId() : 0);
                row.createCell(13).setCellValue(q.getExamType() != null ? q.getExamType() : "");
                row.createCell(14).setCellValue(q.getYear() != null ? q.getYear() : 0);
                row.createCell(15).setCellValue(q.getSource() != null ? q.getSource() : "");
            }
            
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return new ByteArrayResource(outputStream.toByteArray());
        }
    }
    
    @Override
    @Transactional
    public int importQuestions(InputStream inputStream) throws Exception {
        try (Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            int count = 0;
            
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                String title = getCellValue(row.getCell(0));
                if (title == null || title.trim().isEmpty()) continue;
                
                Question question = new Question();
                question.setTitle(title);
                question.setContent(getCellValue(row.getCell(1)));
                
                String typeName = getCellValue(row.getCell(2));
                question.setType(getTypeCode(typeName));
                
                List<OptionItem> options = new ArrayList<>();
                String[] optionKeys = {"A", "B", "C", "D", "E", "F"};
                for (int j = 0; j < 6; j++) {
                    String optionValue = getCellValue(row.getCell(3 + j));
                    if (optionValue != null && !optionValue.trim().isEmpty()) {
                        options.add(new OptionItem(optionKeys[j], optionValue.trim()));
                    }
                }
                
                if (!options.isEmpty() && needsOptions(question.getType())) {
                    question.setOptions(toJsonOptions(options));
                }
                
                question.setAnswer(getCellValue(row.getCell(9)));
                question.setAnalysis(getCellValue(row.getCell(10)));
                
                String difficultyStr = getCellValue(row.getCell(11));
                question.setDifficulty(difficultyStr != null && !difficultyStr.isEmpty() ? 
                    Integer.parseInt(difficultyStr) : 1);
                
                String categoryIdStr = getCellValue(row.getCell(12));
                if (categoryIdStr != null && !categoryIdStr.isEmpty()) {
                    question.setCategoryId(Long.parseLong(categoryIdStr));
                }
                
                question.setExamType(getCellValue(row.getCell(13)));
                
                String yearStr = getCellValue(row.getCell(14));
                if (yearStr != null && !yearStr.isEmpty()) {
                    try {
                        question.setYear(Integer.parseInt(yearStr));
                    } catch (NumberFormatException e) {
                        question.setYear(null);
                    }
                }
                
                question.setSource(getCellValue(row.getCell(15)));
                
                questionMapper.insert(question);
                count++;
            }
            
            return count;
        }
    }
    
    @Override
    public ByteArrayResource generateTemplate() throws Exception {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("题目导入模板");
            
            Row headerRow = sheet.createRow(0);
            String[] headers = {"题目标题*", "题目内容", "题目类型*", "选项A", "选项B", "选项C", "选项D", "选项E", "选项F", "答案*", "解析", "难度", "分类ID", "考试类型", "年份", "来源"};
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            Row exampleRow1 = sheet.createRow(1);
            exampleRow1.createCell(0).setCellValue("下列哪个是Java的基本数据类型？");
            exampleRow1.createCell(1).setCellValue("请选择正确的Java基本数据类型");
            exampleRow1.createCell(2).setCellValue("单选题");
            exampleRow1.createCell(3).setCellValue("String");
            exampleRow1.createCell(4).setCellValue("int");
            exampleRow1.createCell(5).setCellValue("ArrayList");
            exampleRow1.createCell(6).setCellValue("HashMap");
            exampleRow1.createCell(9).setCellValue("B");
            exampleRow1.createCell(10).setCellValue("int是Java的8种基本数据类型之一");
            exampleRow1.createCell(11).setCellValue(1);
            exampleRow1.createCell(12).setCellValue(1);
            exampleRow1.createCell(13).setCellValue("national");
            exampleRow1.createCell(14).setCellValue(2023);
            exampleRow1.createCell(15).setCellValue("国考真题");
            
            Row exampleRow2 = sheet.createRow(2);
            exampleRow2.createCell(0).setCellValue("Java中final关键字可以修饰哪些？");
            exampleRow2.createCell(1).setCellValue("多选题：选择所有正确的选项");
            exampleRow2.createCell(2).setCellValue("多选题");
            exampleRow2.createCell(3).setCellValue("类");
            exampleRow2.createCell(4).setCellValue("方法");
            exampleRow2.createCell(5).setCellValue("变量");
            exampleRow2.createCell(6).setCellValue("构造方法");
            exampleRow2.createCell(9).setCellValue("ABC");
            exampleRow2.createCell(10).setCellValue("final可以修饰类、方法和变量，但不能修饰构造方法");
            exampleRow2.createCell(11).setCellValue(2);
            exampleRow2.createCell(12).setCellValue(1);
            exampleRow2.createCell(13).setCellValue("provincial");
            exampleRow2.createCell(14).setCellValue(2022);
            exampleRow2.createCell(15).setCellValue("省考真题");
            
            Row exampleRow3 = sheet.createRow(3);
            exampleRow3.createCell(0).setCellValue("Java是一种面向对象的编程语言");
            exampleRow3.createCell(1).setCellValue("判断下列说法是否正确");
            exampleRow3.createCell(2).setCellValue("判断题");
            exampleRow3.createCell(9).setCellValue("正确");
            exampleRow3.createCell(10).setCellValue("Java确实是一种面向对象的编程语言");
            exampleRow3.createCell(11).setCellValue(1);
            exampleRow3.createCell(12).setCellValue(1);
            
            Row exampleRow4 = sheet.createRow(4);
            exampleRow4.createCell(0).setCellValue("请简述Java的三大特性");
            exampleRow4.createCell(1).setCellValue("简答题");
            exampleRow4.createCell(2).setCellValue("简答题");
            exampleRow4.createCell(9).setCellValue("封装、继承、多态");
            exampleRow4.createCell(10).setCellValue("Java的三大特性是封装、继承和多态");
            exampleRow4.createCell(11).setCellValue(2);
            exampleRow4.createCell(12).setCellValue(1);
            
            Row exampleRow5 = sheet.createRow(5);
            exampleRow5.createCell(0).setCellValue("Java中用于输出的方法是____");
            exampleRow5.createCell(1).setCellValue("填空题");
            exampleRow5.createCell(2).setCellValue("填空题");
            exampleRow5.createCell(9).setCellValue("System.out.println()");
            exampleRow5.createCell(10).setCellValue("Java使用System.out.println()进行控制台输出");
            exampleRow5.createCell(11).setCellValue(1);
            exampleRow5.createCell(12).setCellValue(1);
            
            Row noteRow = sheet.createRow(7);
            Cell noteCell = noteRow.createCell(0);
            noteCell.setCellValue("说明：题目类型可选值：单选题、多选题、判断题、简答题、填空题；难度：1-简单，2-中等，3-困难；考试类型：national-国考，provincial-省考，public-事业单位；判断题答案填\"正确\"或\"错误\"；多选题答案如ABC");
            CellStyle noteStyle = workbook.createCellStyle();
            Font noteFont = workbook.createFont();
            noteFont.setColor(IndexedColors.RED.getIndex());
            noteStyle.setFont(noteFont);
            noteCell.setCellStyle(noteStyle);
            
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return new ByteArrayResource(outputStream.toByteArray());
        }
    }
    
    private boolean needsOptions(String type) {
        return "single_choice".equals(type) || "multi_choice".equals(type);
    }
    
    private List<OptionItem> parseOptions(String options) {
        List<OptionItem> result = new ArrayList<>();
        if (options == null || options.isEmpty()) {
            return result;
        }
        
        try {
            String json = options.trim();
            if (json.startsWith("[")) {
                json = json.substring(1);
            }
            if (json.endsWith("]")) {
                json = json.substring(0, json.length() - 1);
            }
            
            String[] items = json.split("\\},\\s*\\{");
            for (String item : items) {
                item = item.replace("{", "").replace("}", "");
                String key = null, value = null;
                
                String[] parts = item.split(",");
                for (String part : parts) {
                    part = part.trim();
                    if (part.startsWith("\"key\"")) {
                        key = extractValue(part);
                    } else if (part.startsWith("\"value\"")) {
                        value = extractValue(part);
                    }
                }
                
                if (key != null && value != null) {
                    result.add(new OptionItem(key, value));
                }
            }
        } catch (Exception e) {
        }
        
        return result;
    }
    
    private String extractValue(String part) {
        int colonIndex = part.indexOf(":");
        if (colonIndex == -1) return null;
        String value = part.substring(colonIndex + 1).trim();
        if (value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
        }
        return value;
    }
    
    private String toJsonOptions(List<OptionItem> options) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < options.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("{\"key\":\"").append(options.get(i).key)
              .append("\",\"value\":\"").append(options.get(i).value).append("\"}");
        }
        sb.append("]");
        return sb.toString();
    }
    
    private String getCellValue(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                double value = cell.getNumericCellValue();
                if (value == (long) value) {
                    yield String.valueOf((long) value);
                }
                yield String.valueOf(value);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> null;
        };
    }
    
    private String getTypeName(String type) {
        if (type == null) return "";
        return switch (type) {
            case "single_choice" -> "单选题";
            case "multi_choice" -> "多选题";
            case "true_false" -> "判断题";
            case "essay" -> "简答题";
            case "fill_blank" -> "填空题";
            default -> type;
        };
    }
    
    private String getTypeCode(String typeName) {
        if (typeName == null) return "single_choice";
        return switch (typeName.trim()) {
            case "单选题" -> "single_choice";
            case "多选题" -> "multi_choice";
            case "判断题" -> "true_false";
            case "简答题" -> "essay";
            case "填空题" -> "fill_blank";
            default -> "single_choice";
        };
    }
    
    private static class OptionItem {
        String key;
        String value;
        
        OptionItem(String key, String value) {
            this.key = key;
            this.value = value;
        }
    }
}
