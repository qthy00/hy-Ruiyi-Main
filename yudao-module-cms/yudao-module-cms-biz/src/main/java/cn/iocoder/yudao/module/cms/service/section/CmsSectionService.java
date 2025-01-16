package cn.iocoder.yudao.module.cms.service.section;

import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppMistakeChapterReqVO;
import cn.iocoder.yudao.module.cms.controller.app.section.vo.AppCmsSectionRespVO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.section.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.section.CmsSectionDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.util.List;

/**
 * 章节下的小节 Service 接口
 *
 * @author Lilia
 */
public interface CmsSectionService {

    /**
     * 创建章节下的小节
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createSection(@Valid CmsSectionSaveReqVO createReqVO);

    /**
     * 更新章节下的小节
     *
     * @param updateReqVO 更新信息
     */
    void updateSection(@Valid CmsSectionSaveReqVO updateReqVO);

    /**
     * 删除章节下的小节
     *
     * @param id 编号
     */
    void deleteSection(Long id);

    /**
     * 获得章节下的小节
     *
     * @param id 编号
     * @return 章节下的小节
     */
    CmsSectionDO getColumnSection(Long id);

    /**
     * 获得小节列表（无参）
     *
     * @return 小节列表
     */
    List<CmsSectionDO> getSectionList();

    /**
     * 获得错题集相关的小节列表和题目数量
     * @param reqVO 请求参数（uid， subjectId， categoryId）
     * @return 小节列表
     */
    List<AppCmsSectionRespVO> getMistakesSectionList(AppMistakeChapterReqVO reqVO);


    Boolean createSectionBatch(List<CmsSectionSaveReqVO> createReqVO);


    List<CmsSectionDO> getSectionListByChapterIds(List<Long> chapterIds);
}