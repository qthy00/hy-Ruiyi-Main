package cn.iocoder.yudao.module.cms.service.content;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.controller.app.question.vo.AppCmsQuestionReqVO;
import cn.iocoder.yudao.module.cms.controller.app.question.vo.AppCmsQuestionRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import jakarta.validation.*;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.util.List;

/**
 * 软件类资讯表 - 正常信息 Service 接口
 *
 * @author 叶福东
 */
public interface CmsContentService {

    /**
     * 创建软件类资讯表 - 正常信息
     *
     * @param createReqVO 创建信息
     */
    void createQuestion(@Valid CmsQuestionSaveReqVO createReqVO) throws IllegalAccessException;
    void createQuestionBatch(@Valid CmsQuestionSaveReqVO createReqVO) throws IllegalAccessException;
    Long insertContent(CmsContentDO content, String tableName) throws IllegalAccessException;
    /**
     * 更新软件类资讯表 - 正常信息
     *
     * @param updateReqVO 更新信息
     */
    void updateQuestion(@Valid CmsQuestionSaveReqVO updateReqVO) throws IllegalAccessException;

    /**
     * 删除信息
     *
     * @param deleteReqVO 删除信息的ids和tableName
     */
    void deleteContent(CmsContentDeleteReqVO deleteReqVO);

    /**
     * 删除回收站内的信息
     *
     * @param deleteReqVO 删除信息的ids和tableName
     */
    void deleteRecycleContent(CmsContentDeleteReqVO deleteReqVO);

    /**
     * 获得软件类资讯表 - 正常信息
     *
     * @param id 编号
     * @param tableName 所属数据表名
     * @return 软件类资讯表 - 正常信息
     */
    CmsContentDO getContentDetail(Long id, String tableName);

    /**
     * 获得信息列表
     *
     * @param pageReqVO 分页查询
     * @return 获得信息列表
     */
    PageResult<CmsContentDO> getContentPage(CmsContentPageReqVO pageReqVO);

    /**
     * 获得回收站信息列表
     *
     * @param pageReqVO 分页查询
     * @return 获得回收站信息列表
     */
    PageResult<CmsContentDO> getRecycleContent(CmsContentPageReqVO pageReqVO);

    /**
     * 还原回收站信息
     *
     * @param updateReqVO 更新信息
     */
    void restoreContent(CmsContentDeleteReqVO updateReqVO);

    List<CmsClassificationsRespVO> getClassifications(Long id, String tableName, Long siteId);

    void insertClassifications(List<CmsClassificationsReqVO> classifications, Long id, Long tenantId);

    List<AppCmsQuestionRespVO> getPracticeQuestions(AppCmsQuestionReqVO reqVO);

    /**
     * 获取错题集下的练习题目
     *
     * @param reqVO 更新信息
     * @return 获取错题集下的练习题目
     */
    List<AppCmsQuestionRespVO> getWrongQuestionList(AppCmsQuestionReqVO reqVO);

    List<AppCmsQuestionRespVO> getDayQuestionList(AppCmsQuestionReqVO reqVO);

    List<Integer> getQuestionType(@Valid AppCmsQuestionReqVO reqVO);


    CmsExamContentRespVO getQuestionBatch(CmsContentDO contentDO);

    /**
     * 获取题目
     *
     * @param offset 偏移量
     * @param pageSize 每页大小
     * @return 获取题目
     */
    List<CmsContentDO> selectQuestionsByPage(int offset, int pageSize);

    void updateFingerprints(List<CmsContentDO> documents);

    void updateFingerprint(Long id, Long fingerprint);

    List<CmsContentDO> getQuestionByIds(List<Long> ids, String tableName);

    void updateQuestionDuplication(@Valid CmsQuestionSaveReqVO updateReqVO) throws IllegalAccessException;

    void checkTags();

    void updateDuplicationStatus(@Valid List<Long> ids);

    void batchCheckQuestion(@Valid CmsQuestionSaveReqVO reqVO);
}