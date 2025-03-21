package cn.iocoder.yudao.module.statistic.dal.dataobject.catalogContentStat;

import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 栏目内容统计数据 DO
 *
 * @author Lilia
 */
@TableName(CmsCatalogContentStatDO.TABLE_NAME)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsCatalogContentStatDO extends BaseDO {

    public final static String TABLE_NAME = "cms_catalog_content_stat";


    /**
     * 栏目ID
     */
    @TableId(value = "catalog_id", type = IdType.INPUT)
    private Long catalogId;
    /**
     * 站点ID
     */
    private Long siteId;

    @TableField(exist = false)
    private Long parentId;

    @TableField(exist = false)
    private String name;
    /**
     * 初稿内容数
     */
    private Integer draftTotal;
    /**
     * 待发布内容数
     */
    private Integer toPublishTotal;
    /**
     * 已发布内容数
     */
    private Integer publishedTotal;
    /**
     * 已下线内容数
     */
    private Integer offlineTotal;
    /**
     * 重新编辑内容数
     */
    private Integer editingTotal;

    public void changeStatusTotal(String status, int total) {
        switch(status) {
            case ContentStatus.DRAFT -> draftTotal = total;
            case ContentStatus.TO_PUBLISHED -> toPublishTotal = total;
            case ContentStatus.PUBLISHED -> publishedTotal = total;
            case ContentStatus.OFFLINE -> offlineTotal = total;
            case ContentStatus.EDITING -> editingTotal = total;
        }
    }
}