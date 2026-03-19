package cn.iocoder.yudao.module.cms.service.content.question;


import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.service.HasDAO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionPageReqVO;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.*;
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

    // ==================== 每日一练接口 ====================

    /**
     * 获取每日一练题目列表
     *
     * @param userId    用户ID
     * @param subjectId 科目ID
     * @param amount    题目数量（5/10/15/20）
     * @param date      指定日期（YYYY-MM-DD），为空则取当天
     * @return 每日一练响应VO
     */
    DailyPracticeRespVO getDailyPracticeQuestions(Long userId, Long subjectId, Integer amount, String date);

    /**
     * 提交每日一练
     *
     * @param userId 用户ID
     * @param reqVO  提交请求VO
     * @param date   指定日期（YYYY-MM-DD），为空则取当天
     * @return 提交响应VO
     */
    DailyPracticeSubmitRespVO submitDailyPractice(Long userId, DailyPracticeSubmitReqVO reqVO, String date);

    /**
     * 获取前6日每日一练历史记录
     *
     * @param userId    用户ID
     * @param subjectId 科目ID
     * @return 历史记录响应VO
     */
    DailyPracticeHistoryRespVO getDailyPracticeHistory(Long userId, Long subjectId);
}