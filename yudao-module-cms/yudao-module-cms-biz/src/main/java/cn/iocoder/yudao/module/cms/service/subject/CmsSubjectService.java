package cn.iocoder.yudao.module.cms.service.subject;

import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;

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
    void updateSubjects(@Valid CmsSubjectWithChapterVO updateReqVO);

    /**
     * 删除科目
     *
     * @param id 编号
     */
    void deleteSubjects(Long id, Long cateId);

    /**
     * 获得科目
     *
     * @param id 编号
     * @return 科目
     */
    CmsSubjectDO getSubjects(Long id);

    List<CmsSubjectTreeVO> getSubjectGroupByCategory(Long siteId);

    /**
     * 获得科目分页
     *
     * @param reqVO 分页查询
     * @return 科目分页
     */
    List<CmsSubjectRespVO> getSubjectListByCateId(CmsSubjectReqVO reqVO);


    /**
     * 获取指定栏目ID下的科目列表
     *
     * @param categoryId 分页查询
     * @return 科目列表
     */
    List<CmsSubjectRespVO> getSubjectsByCateId(Long categoryId);
    /**
     * 获取指定栏目下的科目级联列表
     *
     * @param categoryId 栏目ID
     * @return 科目列表
     */
    List<CmsSubjectTreeVO> getSubjectTree(Long categoryId);
    /**
     * 添加科目章节和小节
     *
     * @param createReqVO 栏目ID等信息
     * @return ID
     */
    CmsSubjectTreeSaveRespVO addClassifications(CmsSubjectTreeSaveVO createReqVO);

    //已经有同名科目存在的时候，检查是否已经建立相应的栏目和科目关系
    Long handleExistingSubject(CmsSubjectSaveReqVO createReqVO, CmsSubjectDO existingSubject);

    /**
     * 关联栏目和科目
     *
     * @param subjectId 科目ID
     * @param categoryId 栏目ID
     */
    void createColumnSubjectAss(Long subjectId, Long categoryId);
    /**
     * 删除栏目和科目之间的关联
     *
     * @param subjectId 科目ID
     */
    void deleteAssociationBySubjectId(Long subjectId);

    void deleteAssociationByCateId(Long categoryId);
    /**
     * 更新科目的展示状态
     *
     * @param id 科目ID
     * @param isDefault 是否默认展示
     */
    void updateStatus(Long id, Integer isDefault);

    /**
     * 获取所有科目信息
     * @param siteId 所属站点ID
     */
    List<CmsSubjectSimpleRespVO> getSubjectsList(Long siteId);


    Boolean createWithChapters(CmsSubjectWithChapterVO createReqVO);

    List<CmsSubjectTreeVO> selectAssociatedCate(Long id);
}