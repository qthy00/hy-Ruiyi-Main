package cn.iocoder.yudao.module.cms.dal.dataobject.content.wps;

import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.mybatis.core.type.StringListTypeHandler;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BaseBackupContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.download.BCmsCommonDownloadDO;
import cn.iocoder.yudao.module.cms.enums.CopyrightScopeEnum;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.util.List;

/**
 * 办公文档模型 备份 DO
 *
 * @author Lilia
 */
@TableName(value = BCmsWpsDO.TABLE_NAME, autoResultMap = true)
@Data
public class BCmsWpsDO extends BaseBackupContentDO<CmsWpsDO> {

    public static final String TABLE_NAME = DataSourceEnum.BACKUP_TABLE_PREFIX + BCmsCommonDownloadDO.TABLE_NAME;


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
    public CmsWpsDO toSourceEntity() {
        CmsWpsDO entity = new CmsWpsDO();
        BeanUtils.copyProperties(this, entity);
        return entity;
    }

}