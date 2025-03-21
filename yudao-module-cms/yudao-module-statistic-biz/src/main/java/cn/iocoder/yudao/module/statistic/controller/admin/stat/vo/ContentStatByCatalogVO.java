package cn.iocoder.yudao.module.statistic.controller.admin.stat.vo;


import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.statistic.dal.dataobject.catalogContentStat.CmsCatalogContentStatDO;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/**
 * @author Lilia
 * @Description 栏目内容统计数据
 * @date 2025/3/22 03:21
 **/
@Getter
@Setter
public class ContentStatByCatalogVO {

    /**
     * 栏目ID
     */
    private Long catalogId;

    /**
     * 父级栏目ID
     */
    private Long parentId;

    /**
     * 栏目名称
     */
    private String name;

    /**
     * 初稿内容数量
     */
    private Integer draftTotal = 0;

    /**
     * 待发布内容数量
     */
    private Integer toPublishTotal = 0;

    /**
     * 已发布内容数量
     */
    private Integer publishedTotal = 0;

    /**
     * 已下线内容数量
     */
    private Integer offlineTotal = 0;

    /**
     * 重新编辑内容数量
     */
    private Integer editingTotal = 0;

    public static ContentStatByCatalogVO newInstance(CmsColumnDO catalog, CmsCatalogContentStatDO stat) {
        ContentStatByCatalogVO vo = new ContentStatByCatalogVO();
        vo.setCatalogId(catalog.getId());
        vo.setParentId(catalog.getParentId());
        vo.setName(catalog.getName());
        if (Objects.nonNull(stat)) {
            vo.setDraftTotal(stat.getDraftTotal());
            vo.setToPublishTotal(stat.getToPublishTotal());
            vo.setPublishedTotal(stat.getPublishedTotal());
            vo.setOfflineTotal(stat.getOfflineTotal());
            vo.setEditingTotal(stat.getEditingTotal());
        }
        return vo;
    }
}
