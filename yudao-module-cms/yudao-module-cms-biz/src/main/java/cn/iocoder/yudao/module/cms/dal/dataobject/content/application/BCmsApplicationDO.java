package cn.iocoder.yudao.module.cms.dal.dataobject.content.application;

import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.mybatis.core.type.StringListTypeHandler;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BaseBackupContentDO;
import cn.iocoder.yudao.module.cms.enums.CopyrightScopeEnum;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.util.List;

/**
 * 应用程序详情 备份 DO
 *
 * @author Lilia
 */
@TableName(value = BCmsApplicationDO.TABLE_NAME, autoResultMap = true)
@Data
public class BCmsApplicationDO extends BaseBackupContentDO<CmsApplicationDO> {

    public static final String TABLE_NAME = DataSourceEnum.BACKUP_TABLE_PREFIX + CmsApplicationDO.TABLE_NAME;

    /**
     * 应用名称
     */
    private String softName;
    /**
     * 应用图标
     */
    private String softLogo;
    /**
     * 预览视频播放
     */
    private String previewVideo;
    /**
     * 版本
     */
    private String version;
    /**
     * 开发商,单独管理,int 单选
     */
    private Integer softDev;
    /**
     * 官网,单独管理,int 单选
     */
    private Integer softWebsite;
    /**
     * 类型,单独管理,int 单选
     */
    private Integer softType;
    /**
     * 运行环境,单独管理,int 单选
     */
    private Integer softEnv;
    /**
     * 简介
     */
    private String description;
    /**
     * 语言
     */
    private Integer language;
    /**
     * 国家
     */
    private Integer country;
    /**
     * 授权范围
     */
    private CopyrightScopeEnum copyrightScope;
    /**
     * 图片集
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> imageSet;
    /**
     * 控件类型
     */
    private String controlType;
    /**
     * 排序字段
     */
    private Integer sortFlag;

    @Override
    public CmsApplicationDO toSourceEntity() {
        CmsApplicationDO entity = new CmsApplicationDO();
        BeanUtils.copyProperties(this, entity);
        return entity;
    }

}