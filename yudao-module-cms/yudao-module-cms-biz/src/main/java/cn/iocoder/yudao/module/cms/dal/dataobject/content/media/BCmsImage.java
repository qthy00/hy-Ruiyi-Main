package cn.iocoder.yudao.module.cms.dal.dataobject.content.media;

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
 * 图片 DO
 *
 * @author Lilia
 */
@TableName(value = BCmsImage.TABLE_NAME, autoResultMap = true)
@Data
public class BCmsImage extends BaseBackupContentDO<CmsImageDO> {

    public static final String TABLE_NAME = DataSourceEnum.BACKUP_TABLE_PREFIX + CmsImageDO.TABLE_NAME;


    /**
     * 图片标题
     */
    private String imageName;
    /**
     * 图片宽度
     */
    private Integer width;
    /**
     * 图片高度
     */
    private Integer height;
    /**
     * 图片原文件名
     */
    private String fileName;
    /**
     * 图片路径
     */
    private String path;
    /**
     * 分辨率（如300dpi、72dpi，印刷素材关键参数）
     */
    private String resolution;
    /**
     * 图层数量
     */
    private String layerCount;
    /**
     * 色彩模式
     */
    private Integer colorMode;
    /**
     * 主色调
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> colors;
    /**
     * 授权范围
     */
    private CopyrightScopeEnum copyrightScope;
    /**
     * 排序字段
     */
    private Long sortFlag;


    @Override
    public CmsImageDO toSourceEntity() {
        CmsImageDO entity = new CmsImageDO();
        BeanUtils.copyProperties(this, entity);
        return entity;
    }

}