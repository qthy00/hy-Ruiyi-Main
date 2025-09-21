package cn.iocoder.yudao.module.member.service.qBank.mistakes;

import cn.iocoder.yudao.module.member.dal.dataobject.qBank.mistakes.CmsExamMistakesDO;
import cn.iocoder.yudao.module.member.dal.mysql.qBank.mistakes.CmsExamMistakesMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Set;

/**
 * 用户错题记录 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class CmsExamMistakesServiceImpl implements CmsExamMistakesService {

    @Resource
    private CmsExamMistakesMapper cmsExamMistakesMapper;



    @Override
    public void createOrUpdateCmsExamMistakes(CmsExamMistakesDO createReqVO) {
        cmsExamMistakesMapper.insertOrUpdate(createReqVO);
    }


    @Override
    public CmsExamMistakesDO selectByUidAndQuestionId(Long userId, Long questionId) {
        return cmsExamMistakesMapper.selectByUidAndQuestionId(userId, questionId);
    }


    @Override
    public Boolean insertBatch(List<CmsExamMistakesDO> mistakesToUpdate) {
        return cmsExamMistakesMapper.insertBatch(mistakesToUpdate);
    }

    @Override
    public Boolean updateBatch(List<CmsExamMistakesDO> mistakesToUpdate) {
        return cmsExamMistakesMapper.updateBatch(mistakesToUpdate);
    }

    @Override
    public List<CmsExamMistakesDO> selectListByQuestionIds(Set<Long> ids) {
        return cmsExamMistakesMapper.selectList(CmsExamMistakesDO::getQuestionId, ids);
    }


}