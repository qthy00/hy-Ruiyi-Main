package cn.iocoder.yudao.module.cms.service.content.examQuestionUnchecked;

import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsQuestionSaveReqVO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.examQuestionUnchecked.CmsExamQuestionUncheckedDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import org.springframework.transaction.annotation.Transactional;

/**
 * 试题-待确认答案表（采集数据） Service 接口
 *
 * @author Lilia
 */
public interface CmsExamQuestionUncheckedService {

    /**
     * 创建试题-待确认答案表（采集数据）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createExamQuestionUnchecked(@Valid CmsExamQuestionUncheckedSaveReqVO createReqVO);

    /**
     * 更新试题-待确认答案表（采集数据）
     *
     * @param updateReqVO 更新信息
     */
    void updateExamQuestionUnchecked(@Valid CmsExamQuestionUncheckedSaveReqVO updateReqVO) throws IllegalAccessException;

    /**
     * 删除试题-待确认答案表（采集数据）
     *
     * @param id 编号
     */
    void deleteContent(Long id);

    /**
     * 获得试题-待确认答案表（采集数据）
     *
     * @param id 编号
     * @return 试题-待确认答案表（采集数据）
     */
    CmsExamQuestionUncheckedRespVO getExamQuestionUnchecked(Long id);

    /**
     * 获得试题-待确认答案表（采集数据）分页
     *
     * @param pageReqVO 分页查询
     * @return 试题-待确认答案表（采集数据）分页
     */
    PageResult<CmsExamQuestionUncheckedDO> getExamQuestionUncheckedPage(CmsExamQuestionUncheckedPageReqVO pageReqVO);

    void archiveQuestion(@Valid CmsQuestionSaveReqVO createReqVO, Boolean isChecked);

    CmsExamQuestionUncheckedRespVO getExamQuestionUncheckedOneMore(Long id, String type);


    @Transactional(rollbackFor = Exception.class)
    void archive(Long id, String answer);
}