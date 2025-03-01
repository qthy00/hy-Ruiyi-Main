package cn.iocoder.yudao.module.cms.dal.dataobject.advertisement;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 广告 DO
 *
 * @author Lilia
 */
@TableName("cms_advertisement")
@KeySequence("cms_advertisement_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsAdvertisementDO extends BaseDO {

    /**
     * ID
     */
    @TableId
    private Long id;
    /**
     * 所属站点ID
     */
    private Long siteId;
    /**
     * 所属广告位ID
     */
    private Long adSpaceId;
    /**
     * 类型
     */
    private String type;
    /**
     * 名称
     */
    private String name;
    /**
     * 权重
     */
    private Integer weight;
    /**
     * 关键词
     */
    private String keywords;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 上线时间
     */
    private LocalDateTime onlineDate;
    /**
     * 下线时间
     */
    private LocalDateTime offlineDate;
    /**
     * 跳转地址
     */
    private String redirectUrl;
    /**
     * 素材地址
     */
    private String resourcePath;
    /**
     * 备注
     */
    private String remark;

}