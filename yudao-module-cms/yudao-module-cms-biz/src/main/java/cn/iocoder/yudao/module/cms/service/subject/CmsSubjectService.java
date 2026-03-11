package cn.iocoder.yudao.module.cms.service.subject;

import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.*;
import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.CmsQuestionAIReqVO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;

import java.util.List;
import java.util.Map;
import java.util.Set;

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
    Boolean createWithChapters(CmsSubjectWithChapterVO createReqVO);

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
    void deleteSubjects(Long id);

    /**
     * 获得科目
     *
     * @param id 编号
     * @return 科目
     */
    CmsSubjectDO getSubjects(Long id);

    /**
     * 根据栏目ID获得科目列表
     *
     * @param reqVO 查询
     * @return 科目列表
     */
    List<CmsSubjectRespVO> getSubjectListByCateId(CmsSubjectReqVO reqVO);


    /**
     * 获取指定栏目ID下的科目列表
     *
     * @param categoryId 分页查询
     * @return 科目列表
     */
    List<CmsSubjectDO> getSubjectsByCateId(Long categoryId);
    /**
     * 获取指定栏目下的科目级联列表
     *
     * @param categoryId 栏目ID
     * @return 科目列表
     */
    List<CmsSubjectTreeVO> getSubjectTree(Long categoryId);

    /**
     * 关联栏目和科目
     *
     * @param subjectIds 科目ID
     * @param categoryId 栏目ID
     */
    void createColumnSubjectAss(List<Long> subjectIds, Long categoryId);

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

    void updateSubjectCategoryIds(Long categoryId);

    Map<Long, List<CmsSubjectTreeVO>> getSubjectTreeMap(Set<Long> categoryIds);

    void moveSubject(CmsSubjectMoveReqVO reqVO);

    List<Integer> getQuestionType(Long id);

    Map<String, List<CmsSubjectTreeVO>> getBelong(CmsQuestionAIReqVO reqVO);
}