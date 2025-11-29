package cn.iocoder.yudao.module.cms.dal.dataobject.content.wps;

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
 * 办公文档模型 DO
 *
 * @author Lilia
 */
@TableName(value = CmsWpsDO.TABLE_NAME, autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsWpsDO extends BaseContentDO implements IBackupable<BCmsWpsDO> {

    public static final String TABLE_NAME = "cms_models_wps";


    /**
     * 文档名称
     */
    private String fileName;
    /**
     * 图书语言
     */
    private Integer language;
    /**
     * 总字数
     */
    private Integer wordCount;
    /**
     * 总页数（0表示未知）
     */
    private Integer pageCount;
    /**
     * 文档版式，横版，竖版，方版
     */
    private Integer layout;
    /**
     * 主色调，如#FF0000
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> colors;
    /**
     * 版权授权范围：个人非商用、企业商用
     */
    private CopyrightScopeEnum copyrightScope;
    /**
     * 图片集（多张图片URL用逗号分隔）
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> imageSet;


    @Override
    public BCmsWpsDO toBackupEntity() {
        BCmsWpsDO backupEntity = new BCmsWpsDO();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }

}