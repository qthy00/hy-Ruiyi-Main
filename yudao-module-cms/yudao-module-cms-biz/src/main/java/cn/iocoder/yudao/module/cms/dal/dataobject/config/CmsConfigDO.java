package cn.iocoder.yudao.module.cms.dal.dataobject.config;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 网站基础设置 DO
 *
 * @author Lilia
 */
@TableName("cms_settings_main")
@KeySequence("cms_settings_main_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsConfigDO extends BaseDO {

    /**
     * 索引id
     */
    @TableId
    private Integer id;
    /**
     * 所属网站id
     */
    private Long siteId;
    /**
     * 是否开启屏蔽关键字
     */
    private Boolean shield;
    /**
     * 是否开启注册
     */
    private Boolean register;
    /**
     * 是否开启投稿
     */
    private Boolean contribution;
    /**
     * 是否开启水印
     */
    private Boolean watermark;
    /**
     * 是否开启防采集
     */
    private Boolean defenseAcq;
    /**
     * 评论间隔-秒
     */
    private Integer commentGap;
    /**
     * 搜索间隔-秒
     */
    private Integer searchGap;
    /**
     * 排序
     */
    private Integer myOrder;
    /**
     * 状态
     * 枚举 {@link CommonStatusEnum}
     */
    private Integer status;

}