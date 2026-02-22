package com.questionpool.service.impl;

import com.questionpool.mapper.UserPaperMapper;
import com.questionpool.service.RankService;
import com.questionpool.vo.RankVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RankServiceImpl implements RankService {
    
    @Autowired
    private UserPaperMapper userPaperMapper;
    
    @Override
    public List<RankVO> getQuestionCountRank(Integer current, Integer size) {
        int offset = (current - 1) * size;
        List<RankVO> list = userPaperMapper.selectQuestionCountRank(offset, size);
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setRank(offset + i + 1);
        }
        return list;
    }
    
    @Override
    public List<RankVO> getCorrectRateRank(Integer current, Integer size) {
        int offset = (current - 1) * size;
        List<RankVO> list = userPaperMapper.selectCorrectRateRank(offset, size);
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setRank(offset + i + 1);
        }
        return list;
    }
    
    @Override
    public List<RankVO> getStudyTimeRank(Integer current, Integer size) {
        int offset = (current - 1) * size;
        List<RankVO> list = userPaperMapper.selectStudyTimeRank(offset, size);
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setRank(offset + i + 1);
        }
        return list;
    }
    
    @Override
    public List<RankVO> getAvgScoreRank(Integer current, Integer size) {
        int offset = (current - 1) * size;
        List<RankVO> list = userPaperMapper.selectAvgScoreRank(offset, size);
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setRank(offset + i + 1);
        }
        return list;
    }
}
