package cn.iocoder.yudao.module.cms.dal.dataobject.resource;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.module.cms.dal.dto.resource.Properties_Image;
import cn.iocoder.yudao.module.cms.dal.dto.resource.Properties_Video;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.io.Serial;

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
     * 文件id
     */
    private Long fileId;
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
     * 备注
     */
    @TableField(exist = false)
    private String fileSizeName;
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
     * 唯一标识，md5字符串
     */
    private String identifier;


    private String remark;
    /**
     * 资源属性
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Object properties;

    @SuppressWarnings("unchecked")
    public <T> T getProperties() {
        return (T) properties;
    }

    // 方便的类型转换方法
    public Properties_Image getImageProperties() {
        if ("image".equals(this.resourceType) && this.properties instanceof Properties_Image) {
            return (Properties_Image) this.properties;
        }
        return null;
    }

    public Properties_Video getVideoProperties() {
        if ("video".equals(this.resourceType) && this.properties instanceof Properties_Video) {
            return (Properties_Video) this.properties;
        }
        return null;
    }

}