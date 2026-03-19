package cn.iocoder.yudao.module.member.service.qBank.mistakes;

import cn.iocoder.yudao.module.member.dal.dataobject.qBank.mistakes.CmsExamMistakesDO;

import java.util.List;
import java.util.Set;

/**
 * 用户错题记录 Service 接口
 *
 * @author 叶福东
 */
public interface CmsExamMistakesService {

    /**
     * 创建用户错题记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    void createOrUpdateCmsExamMistakes(CmsExamMistakesDO createReqVO);

    /**
     * 根据uid和问题ID获得错题
     *
     * @param userId 用户唯一编号
     * @param questionId 问题编号
     * @return 用户错题记录
     */
    CmsExamMistakesDO selectByUidAndQuestionId(Long userId, Long questionId);

    Boolean insertBatch(List<CmsExamMistakesDO> mistakesToUpdate);
    Boolean updateBatch(List<CmsExamMistakesDO> mistakesToUpdate);


    List<CmsExamMistakesDO> selectListByQuestionIds(Set<Long> ids);
}