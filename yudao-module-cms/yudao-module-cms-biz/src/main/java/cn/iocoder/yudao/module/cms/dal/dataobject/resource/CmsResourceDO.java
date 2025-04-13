package cn.iocoder.yudao.module.cms.dal.dataobject.resource;

import lombok.*;

import java.io.Serial;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * CMS资源 DO
 *
 * @author Lilia
 */
@TableName(CmsResourceDO.TABLE_NAME)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsResourceDO extends BaseDO {

    @Serial
    private static final long serialVersionUID = 1L;

    public static final String TABLE_NAME = "cms_resource";

    /**
     * id
     */
    @TableId
    private Long id;
    /**
     * 站点id
     */
    private Long siteId;
    /**
     * 配置id
     */
    private Long configId;
    /**
     * 资源类型
     */
    private String resourceType;

    /**
     * 资源类型名称
     */
    @TableField(exist = false)
    private String resourceTypeName;

    /**
     * 存储类型（本地=local，阿里SSO=sso）
     */
    private String storageType;
    /**
     * 资源名称
     */
    private String name;
    /**
     * 文件保存路径
     */
    private String path;
    /**
     * 后缀名，不带.
     */
    private String suffix;
    /**
     * 宽
     */
    private Integer width;
    /**
     * 高
     */
    private Integer height;
    /**
     * 文件大小
     */
    private Long fileSize;
    /**
     * 来源地址
     */
    private String sourceUrl;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 引用关系
     */
    private String usageInfo;
    /**
     * 备注
     */
    @TableField(exist = false)
    private String fileSizeName;

    private String remark;

    @TableField(exist = false)
    private String src;

    @TableField(exist = false)
    private String internalUrl;

    /**
     * 唯一标识，md5字符串
     */
    private String identifier;

}