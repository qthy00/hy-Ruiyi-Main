package cn.iocoder.yudao.module.cms.service.content.question;


import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.service.HasDAO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsExamPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsQuestionDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;

import java.util.List;

/**
 * 考试类信息主表 Service 接口
 *
 * @author Lilia
 */
public interface CmsQuestionService extends HasDAO<CmsQuestionDAO> {


    CmsQuestionDAO dao();

    List<CmsClassificationsRespVO> getClassifications(Long contentId);

    List<CmsQuestionDO> getQuestionList(Long contentId);

    PageResult<CmsQuestionDO> getQuestionList(CmsQuestionPageReqVO reqVO);

    void insertClassifications(List<CmsClassificationsReqVO> classifications, Long id, Long tenantId);

    void progressQuestionInfo(CmsQuestionDO question, Long contentId, boolean isUpdate);

    // 指纹生成
    void setQuestionFingerprint(CmsQuestionDO question);

    PageResult<CmsQuestionDO> getQuestionPage(CmsQuestionPageReqVO reqVO);

    PageResult<CmsQuestionDO> getQuestionRecyclePage(CmsQuestionPageReqVO reqVO);

    void deleteClassifications(Long contentId);
}