package cn.iocoder.yudao.module.cms.service.columnManager;

import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsTagDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.util.List;

/**
 * 科目 Service 接口
 *
 * @author Lilia
 */
public interface CmsTagService {

    /**
     * 创建科目
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTags(@Valid CmsTagSaveReqVO createReqVO);

    /**
     * 更新科目
     *
     * @param updateReqVO 更新信息
     */
    void updateTags(@Valid CmsTagSaveReqVO updateReqVO);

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
    CmsTagDO getTags(Long id);

    /**
     * 获得科目分页
     *
     * @param pageReqVO 分页查询
     * @return 科目分页
     */
    PageResult<CmsTagDO> getTagsPage(CmsTagPageReqVO pageReqVO);
    // 批量获取标签
    List<CmsTagRespVO> getTagsById(Long columnId, Long siteId);

}