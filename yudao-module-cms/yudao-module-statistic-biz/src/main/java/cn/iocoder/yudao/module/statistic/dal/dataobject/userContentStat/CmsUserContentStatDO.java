package cn.iocoder.yudao.module.statistic.dal.dataobject.userContentStat;

import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 后台用户内容统计数据 DO
 *
 * @author Lilia
 */
@TableName("cms_user_content_stat")
@KeySequence("cms_user_content_stat_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsUserContentStatDO extends BaseDO {

    /**
     * ID
     */
    @TableId
    private Long id;
    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 用户名
     */
    private String userName;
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