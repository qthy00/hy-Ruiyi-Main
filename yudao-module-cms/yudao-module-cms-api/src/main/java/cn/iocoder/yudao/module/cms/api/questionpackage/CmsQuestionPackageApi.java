package cn.iocoder.yudao.module.cms.api.questionpackage;

import cn.iocoder.yudao.module.cms.api.questionpackage.dto.CmsQuestionPackageDTO;

/**
 * 题库套餐API接口
 */
public interface CmsQuestionPackageApi {

    /**
     * 根据套餐ID获取题库套餐
     */
    CmsQuestionPackageDTO getQuestionPackage(Long id);

    /**
     * 根据栏目ID获取题库套餐
     */
    CmsQuestionPackageDTO getQuestionPackageByColumnId(Long columnId);

}