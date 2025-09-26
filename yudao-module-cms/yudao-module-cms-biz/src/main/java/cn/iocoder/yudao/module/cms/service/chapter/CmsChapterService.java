package cn.iocoder.yudao.module.cms.service.chapter;

import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.CmsChapterSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsChapterRespVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsChapterSimpleRespVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppMistakeChapterReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.chapter.CmsChapterDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 章节 Service 接口
 *
 * @author Lilia
 */
public interface CmsChapterService {

    /**
     * 创建章节
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createChapter(@Valid CmsChapterSaveReqVO createReqVO);

    /**
     * 更新章节
     *
     * @param updateReqVO 更新信息
     */
    void updateChapter(@Valid CmsChapterSaveReqVO updateReqVO);

    /**
     * 删除章节
     *
     * @param id 编号
     */
    void deleteChapter(Long id);

    /**
     * 获得章节
     *
     * @param id 编号
     * @return 章节
     */
    CmsChapterDO getColumnChapter(Long id);

    /**
     * 获得章节列表（无参）
     *
     * @return 章节列表
     */
    List<CmsChapterDO> getChapterList();


    CmsChapterDO getChapterBySubjectId(Long id);

    List<AppCmsChapterRespVO> getChapterListBySubjectId(Long subjectId);
    /**
     * 获得错题集相关的章节列表
     * @param reqVO 请求参数（uid， subjectId， categoryId）
     * @return 章节列表
     */
    List<AppCmsChapterRespVO> getMistakesChapterList(AppMistakeChapterReqVO reqVO);

    Boolean createChapterBatch(List<CmsChapterSaveReqVO> createReqVO);

    List<AppCmsChapterSimpleRespVO> getListBySubIdWithoutSection(Long subjectId, Long userId);
}