package cn.iocoder.yudao.module.cms.dal.dataobject.site;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 网站管理 DO
 *
 * @author 叶福东
 */
@TableName("cms_settings_website")
@KeySequence("cms_settings_website_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsSiteDO extends BaseDO {

    /**
     * 站点ID
     */
//    @TableId(type = IdType.ASSIGN_ID)
    @TableId
    private Long id;
    /**
     * 父站点ID
     */
    private Long parentId;
    /**
     * 网站名称
     */
    private String name;
    /**
     * 描述
     */
    private String description;
    /**
     * 站点LOGO
     */
    private String logo;
    /**
     * 网站链接
     */
    private String url;
    /**
     * 网站路径
     */
    private String path;
    /**
     * 续费日期
     */
    private LocalDateTime overdueTime;
    /**
     * icp信息
     */
    private String icp;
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

}