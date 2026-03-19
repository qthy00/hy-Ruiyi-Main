package cn.iocoder.yudao.module.cms.dal.dataobject.content.media;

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
 * 图片 DO
 *
 * @author Lilia
 */
@TableName(value = CmsImageDO.TABLE_NAME, autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsImageDO extends BaseContentDO implements IBackupable<BCmsImage> {

    public static final String TABLE_NAME = "cms_models_image";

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
     * 色彩模式（如RGB、CMYK、灰度，设计素材需明确）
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
     * 作者
     */
    private String author;

    /**
     * 排序字段
     */
    private Long sortFlag;


    @Override
    public BCmsImage toBackupEntity() {
        BCmsImage backupEntity = new BCmsImage();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }

}