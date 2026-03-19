package cn.iocoder.yudao.module.cms.service.questionpackage;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.cms.controller.admin.questionpackage.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.questionpackage.CmsQuestionPackageDO;

import java.util.List;

/**
 * 题库套餐 Service 接口
 *
 * @author 系统生成
 */
public interface CmsQuestionPackageService {

    /**
     * 创建题库套餐
     */
    Long createQuestionPackage(CmsQuestionPackageSaveReqVO createReqVO);

    /**
     * 批量创建题库套餐
     *
     * @param batchSaveReqVO 批量创建信息
     */
    Boolean batchCreateQuestionPackage(CmsQuestionPackageBatchSaveReqVO batchSaveReqVO);

    /**
     * 更新题库套餐
     */
    void updateQuestionPackage(CmsQuestionPackageSaveReqVO updateReqVO);

    /**
     * 删除题库套餐
     */
    void deleteQuestionPackage(Long id);

    /**
     * 获取题库套餐
     */
    CmsQuestionPackageDO getQuestionPackage(Long id);

    /**
     * 获取题库套餐分页
     */
    PageResult<CmsQuestionPackageDO> getQuestionPackagePage(CmsQuestionPackagePageReqVO pageReqVO);

    /**
     * 根据栏目ID获取题库套餐列表
     */
    List<CmsQuestionPackageDO> getQuestionPackageListByColumnId(Long columnId);

    /**
     * 根据栏目ID获取有效的题库套餐
     */
    CmsQuestionPackageDO getQuestionPackageByColumnId(Long columnId);

    /**
     * 批量更新题库套餐
     *
     * @param batchUpdateReqVO 批量更新信息
     */
    void batchUpdateQuestionPackage(CmsQuestionPackageBatchUpdateReqVO batchUpdateReqVO);

    /**
     * 批量删除题库套餐
     *
     * @param ids 套餐ID列表
     */
    void batchDeleteQuestionPackage(List<Long> ids);

}