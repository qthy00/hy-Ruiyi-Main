package cn.iocoder.yudao.module.statistic.service.mistakes;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.statistic.controller.admin.mistakes.vo.CmsExamMistakesPageReqVO;
import cn.iocoder.yudao.module.statistic.controller.admin.mistakes.vo.CmsExamMistakesSaveReqVO;
import cn.iocoder.yudao.module.statistic.dal.dataobject.mistakes.CmsExamMistakesDO;
import jakarta.validation.Valid;

import java.util.List;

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
    Long createCmsExamMistakes(@Valid CmsExamMistakesSaveReqVO createReqVO);
    void createOrUpdateCmsExamMistakes(CmsExamMistakesDO createReqVO);

    /**
     * 更新用户错题记录
     *
     * @param updateReqVO 更新信息
     */
    void updateCmsExamMistakes(@Valid CmsExamMistakesSaveReqVO updateReqVO);

    /**
     * 删除用户错题记录
     *
     * @param id 编号
     */
    void deleteCmsExamMistakes(Long id);

    /**
     * 获得用户错题记录
     *
     * @param id 编号
     * @return 用户错题记录
     */
    CmsExamMistakesDO getCmsExamMistakes(Long id);

    /**
     * 获得用户错题记录分页
     *
     * @param pageReqVO 分页查询
     * @return 用户错题记录分页
     */
    PageResult<CmsExamMistakesDO> getCmsExamMistakesPage(CmsExamMistakesPageReqVO pageReqVO);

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

    void batchDeleteByIds(List<Long> ids);

}