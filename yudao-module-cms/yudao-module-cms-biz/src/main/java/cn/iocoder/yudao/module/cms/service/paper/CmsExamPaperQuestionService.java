package cn.iocoder.yudao.module.cms.service.paper;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.paper.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.paper.CmsExamPaperQuestionDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 试卷题目关联 Service 接口
 *
 * @author Lilia
 */
public interface CmsExamPaperQuestionService {

    /**
     * 创建试卷题目关联
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createExamPaperQuestion(@Valid CmsExamPaperQuestionSaveReqVO createReqVO);

    /**
     * 更新试卷题目关联
     *
     * @param updateReqVO 更新信息
     */
    void updateExamPaperQuestion(@Valid CmsExamPaperQuestionSaveReqVO updateReqVO);

    /**
     * 删除试卷题目关联
     *
     * @param id 编号
     */
    void deleteExamPaperQuestion(Long id);

    /**
    * 批量删除试卷题目关联
    *
    * @param ids 编号
    */
    void deleteExamPaperQuestionListByIds(List<Long> ids);

    /**
     * 获得试卷题目关联
     *
     * @param id 编号
     * @return 试卷题目关联
     */
    CmsExamPaperQuestionDO getExamPaperQuestion(Long id);

    /**
     * 获得试卷题目关联分页
     *
     * @param pageReqVO 分页查询
     * @return 试卷题目关联分页
     */
    PageResult<CmsExamPaperQuestionDO> getExamPaperQuestionPage(CmsExamPaperQuestionPageReqVO pageReqVO);

}