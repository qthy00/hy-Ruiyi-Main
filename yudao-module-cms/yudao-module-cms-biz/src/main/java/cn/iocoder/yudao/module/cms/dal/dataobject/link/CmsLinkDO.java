package cn.iocoder.yudao.module.cms.dal.dataobject.link;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 网站友链配置 DO
 *
 * @author Lilia
 */
@TableName(CmsLinkDO.TABLE_NAME)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsLinkDO extends BaseDO {

    public static final String TABLE_NAME = "cms_link";

    /**
     * 索引
     */
    @TableId
    private Long id;
    /**
     * 归属网站id
     */
    private Long siteId;
    /**
     * 分组ID
     */
    private Long groupId;
    /**
     * 名称
     */
    private String name;
    /**
     * 图标
     */
    private String logo;
    /**
     * 链接
     */
    private String url;
    /**
     * 介绍
     */
    private String introduce;
    /**
     * 到期时间
     */
    private LocalDateTime expirationTime;
    /**
     * 点击数次
     */
    private Long onclick;
    /**
     * 排序
     */
    private Long sortFlag;
    /**
     * 状态
     */
    private Boolean status;
    /**
     * 删除时间
     */
    private LocalDateTime deletedTime;

}