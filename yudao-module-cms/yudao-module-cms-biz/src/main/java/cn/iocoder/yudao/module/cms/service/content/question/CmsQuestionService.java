package cn.iocoder.yudao.module.cms.service.content.question;


import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.service.HasDAO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionPageReqVO;
import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.*;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppSimpleQuestionRespVO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsQuestionDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 考试类信息主表 Service 接口
 *
 * @author Lilia
 */
public interface CmsQuestionService extends HasDAO<CmsQuestionDAO> {


    CmsQuestionDAO dao();

    List<CmsClassificationsRespVO> getClassifications(Long contentId);
    List<CmsClassificationsReqVO> getClassificationInfo(Long contentId);

    List<CmsQuestionDO> getQuestionList(Long contentId);
    List<CmsQuestionDO> getQuestionList(Set<Long> contentIds);
    PageResult<CmsQuestionDO> getQuestionList(CmsQuestionPageReqVO reqVO);


    PageResult<CmsQuestionDO> getQuestionPage(CmsQuestionPageReqVO reqVO);

    PageResult<CmsQuestionDO> getQuestionRecyclePage(CmsQuestionPageReqVO reqVO);

    void deleteClassifications(Long contentId);

    // 指纹生成
    void setQuestionFingerprint(CmsQuestionDO question);

    List<CmsQuestionDO> getQuestionListByQuery(LambdaQueryWrapperX<CmsQuestionDO> query);

    void updateDuplicationStatus(@NotEmpty List<Long> ids);

    Map<Long, List<CmsClassificationsRespVO>> getClassificationsMap(Set<Long> contentIds);

    Map<Long, List<CmsQuestionDO>> selectQuestions(AppCmsQuestionReqVO reqVO);

    List<AppCmsQuestionRespVO> getPracticeQuestions(AppCmsQuestionReqVO reqVO);

    List<AppWrongQuestionRespVO> getWrongQuestionList(AppCmsQuestionReqVO reqVO);

    Long countQuestions(@Valid AppCmsQuestionReqVO reqVO);

    CmsQuestionDO getQuestionById(Long id);

    CmsQuestionDO getQuestionForAI(CmsQuestionAIReqVO reqVO);

    void saveQuestionByAI(CmsQuestionAISaveReqVO reqVO, Long currentSite);

    List<AppSimpleQuestionRespVO> getSimpleQuestionsInfo(Integer type, Integer limit, Long siteId);
}