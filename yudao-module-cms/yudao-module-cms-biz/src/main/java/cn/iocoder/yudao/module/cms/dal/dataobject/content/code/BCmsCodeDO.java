package cn.iocoder.yudao.module.cms.dal.dataobject.content.code;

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
 * 开发源码 备份 DO
 *
 * @author Lilia
 */
@TableName(value = BCmsCodeDO.TABLE_NAME, autoResultMap = true)
@Data
public class BCmsCodeDO extends BaseBackupContentDO<CmsCodeDO> {

    public static final String TABLE_NAME = DataSourceEnum.BACKUP_TABLE_PREFIX + CmsCodeDO.TABLE_NAME;


    /**
     * 模型名称
     */
    private String codeName;
    /**
     * 开发语言，如Java，Python
     */
    private Integer language;
    /**
     * 源码版本，如v2.1.0
     */
    private String version;
    /**
     * 支持操作系统
     */
    private Integer osSupport;
    /**
     * 运行环境要求
     */
    private String environment;
    /**
     * 演示地址
     */
    private String demoUrl;
    /**
     * 开源协议
     */
    private String licenseType;
    /**
     * 版权授权范围：个人非商用、企业商用
     */
    private CopyrightScopeEnum copyrightScope;
    /**
     * 图片集（多张图片URL用逗号分隔）
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> imageSet;
    /**
     * 代码仓库地址
     */
    private String repositoryUrl;

    @Override
    public CmsCodeDO toSourceEntity() {
        CmsCodeDO entity = new CmsCodeDO();
        BeanUtils.copyProperties(this, entity);
        return entity;
    }

}