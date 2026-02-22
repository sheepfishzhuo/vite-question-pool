package com.questionpool.controller;

import com.questionpool.common.Result;
import com.questionpool.service.RankService;
import com.questionpool.vo.RankVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/rank")
@CrossOrigin
public class RankController {
    
    @Autowired
    private RankService rankService;
    
    @GetMapping("/question-count")
    public Result<List<RankVO>> getQuestionCountRank(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size) {
        List<RankVO> list = rankService.getQuestionCountRank(current, size);
        return Result.success(list);
    }
    
    @GetMapping("/correct-rate")
    public Result<List<RankVO>> getCorrectRateRank(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size) {
        List<RankVO> list = rankService.getCorrectRateRank(current, size);
        return Result.success(list);
    }
    
    @GetMapping("/study-time")
    public Result<List<RankVO>> getStudyTimeRank(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size) {
        List<RankVO> list = rankService.getStudyTimeRank(current, size);
        return Result.success(list);
    }
    
    @GetMapping("/avg-score")
    public Result<List<RankVO>> getAvgScoreRank(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size) {
        List<RankVO> list = rankService.getAvgScoreRank(current, size);
        return Result.success(list);
    }
}
