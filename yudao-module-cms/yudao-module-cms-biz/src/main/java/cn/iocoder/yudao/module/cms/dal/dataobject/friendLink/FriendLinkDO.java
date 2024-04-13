package cn.iocoder.yudao.module.cms.dal.dataobject.friendLink;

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
 * @author 叶福东
 */
@TableName("cms_settings_friend_link")
@KeySequence("cms_friend_link_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FriendLinkDO extends BaseDO {

    /**
     * 索引
     */
    @TableId
    private Long id;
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
    private Integer myOrder;
    /**
     * 状态
     *
     * 枚举 {@link TODO common_status 对应的类}
     */
    private Integer status;
    /**
     * 删除时间
     */
    private LocalDateTime deletedTime;
    /**
     * 归属网站id
     */
    private Long webId;

}