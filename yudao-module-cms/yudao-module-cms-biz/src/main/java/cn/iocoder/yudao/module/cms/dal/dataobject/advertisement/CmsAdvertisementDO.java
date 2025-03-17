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
@TableName(CmsAdvertisementDO.TABLE_NAME)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsAdvertisementDO extends BaseDO {

    public static final String TABLE_NAME = "cms_advertisement";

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