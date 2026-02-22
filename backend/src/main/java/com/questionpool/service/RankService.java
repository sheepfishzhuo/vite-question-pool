package com.questionpool.service;

import com.questionpool.vo.RankVO;
import java.util.List;

public interface RankService {
    List<RankVO> getQuestionCountRank(Integer current, Integer size);
    List<RankVO> getCorrectRateRank(Integer current, Integer size);
    List<RankVO> getStudyTimeRank(Integer current, Integer size);
    List<RankVO> getAvgScoreRank(Integer current, Integer size);
}
