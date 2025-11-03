package cn.iocoder.yudao.module.cms.dal.dataobject.content.code;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import cn.iocoder.yudao.framework.mybatis.core.type.StringListTypeHandler;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BaseContentDO;
import cn.iocoder.yudao.module.cms.enums.CopyrightScopeEnum;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import org.springframework.beans.BeanUtils;

import java.util.List;

/**
 * 开发源码 DO
 *
 * @author Lilia
 */
@TableName(value = CmsCodeDO.TABLE_NAME, autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsCodeDO extends BaseContentDO implements IBackupable<BCmsCodeDO> {

    public static final String TABLE_NAME = "cms_models_code";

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
     * 详情
     */
    private String detail;
    /**
     * 代码仓库地址
     */
    private String repositoryUrl;

    @Override
    public BCmsCodeDO toBackupEntity() {
        BCmsCodeDO backupEntity = new BCmsCodeDO();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }
}