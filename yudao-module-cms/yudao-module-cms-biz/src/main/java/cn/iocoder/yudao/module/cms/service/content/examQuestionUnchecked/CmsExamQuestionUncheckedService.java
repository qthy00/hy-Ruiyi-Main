package cn.iocoder.yudao.module.cms.service.content.examQuestionUnchecked;

import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionCheckDTO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.examQuestionUnchecked.CmsExamQuestionUncheckedDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.util.List;

/**
 * 试题-待确认答案表（采集数据） Service 接口
 *
 * @author Lilia
 */
public interface CmsExamQuestionUncheckedService {

    /**
     * 批量审核信息
     *
     * @param reqVO 审核信息
     * @param siteId 站点ID
     * @param user 用户信息
     */
    void handleUncheckedBatch(@Valid CmsQuestionCheckDTO reqVO, Long siteId, AdminUserRespDTO user);
    /**
     * 删除试题-待确认答案表（采集数据）
     *
     * @param ids 编号
     */
    void deleteContent(List<Long> ids);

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

    CmsExamQuestionUncheckedRespVO getExamQuestionUncheckedOneMore(Long id, String type);

    void archive(List<CmsQuestionDO> questionList);




}