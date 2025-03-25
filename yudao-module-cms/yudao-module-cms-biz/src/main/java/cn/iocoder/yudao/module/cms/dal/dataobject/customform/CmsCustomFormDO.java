package cn.iocoder.yudao.module.cms.dal.dataobject.customform;

import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;
import java.util.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 自定义表单 DO
 *
 * @author Lilia
 */
@TableName(value = CmsCustomFormDO.TABLE_NAME, autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsCustomFormDO extends BaseDO {

    public static final String TABLE_NAME = "cms_custom_form";

    /**
     * ID
     */
    @TableId
    private Long id;
    /**
     * 站点ID 
     */
    private Long siteId;
    /**
     * 关联元数据模型ID
     */
    private Long modelId;
    /**
     * 表单名称
     */
    private String name;
    /**
     * 同站点唯一编码
     */
    private String code;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 模板
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, String> templates;
    /**
     * 是否启用验证码
     */
    private Boolean needCaptcha;
    /**
     * 是否需要会员登录
     */
    private Boolean needLogin;
    /**
     * 唯一性规则限制（IP/浏览器指纹）
     */
    private String ruleLimit;
    /**
     * 备注
     */
    private String remark;

    public Map<String, String> getTemplates() {
        if (this.templates == null) {
            this.templates = new HashMap<>();
        }
        return this.templates;
    }

}