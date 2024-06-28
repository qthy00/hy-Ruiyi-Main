package cn.iocoder.yudao.module.cms.service.subject;

import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.util.List;

/**
 * 科目 Service 接口
 *
 * @author Lilia
 */
public interface CmsSubjectService {

    /**
     * 创建科目
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createSubjects(@Valid CmsSubjectSaveReqVO createReqVO);

    /**
     * 更新科目
     *
     * @param updateReqVO 更新信息
     */
    void updateTags(@Valid CmsSubjectSaveReqVO updateReqVO);

    /**
     * 删除科目
     *
     * @param id 编号
     */
    void deleteTags(Long id);

    /**
     * 获得科目
     *
     * @param id 编号
     * @return 科目
     */
    CmsSubjectDO getSubjects(Long id);

    /**
     * 获得科目分页
     *
     * @param pageReqVO 分页查询
     * @return 科目分页
     */
    PageResult<CmsSubjectDO> getTagsPage(CmsSubjectPageReqVO pageReqVO);


    /**
     * 获取指定栏目ID下的科目列表
     *
     * @param categoryId 分页查询
     * @return 科目列表
     */
    List<CmsSubjectRespVO> getSubjectsByCateId(Long categoryId);

    List<CmsSubjectTreeVO> getSubjectTree(Long categoryId);

    CmsSubjectTreeSaveRespVO addClassifications(CmsSubjectTreeSaveVO createReqVO);
}