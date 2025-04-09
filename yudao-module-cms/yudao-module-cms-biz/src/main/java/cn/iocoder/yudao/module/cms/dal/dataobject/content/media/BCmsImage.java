package cn.iocoder.yudao.module.cms.dal.dataobject.content.media;

import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.datasource.domain.BackupBaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import org.springframework.beans.BeanUtils;

/**
 * 图片 DO
 *
 * @author Lilia
 */
@TableName(BCmsImage.TABLE_NAME)
@Data
public class BCmsImage extends BackupBaseEntity<CmsImageDO> {

    public static final String TABLE_NAME = DataSourceEnum.BACKUP_TABLE_PREFIX + CmsImageDO.TABLE_NAME;


    /**
     * ID
     */
    private Long id;
    /**
     * 所属站点ID
     */
    private Long siteId;
    /**
     * 所属内容ID
     */
    private Long contentId;
    /**
     * 图片标题
     */
    private String title;
    /**
     * 图片摘要
     */
    private String description;
    /**
     * 图片原文件名
     */
    private String fileName;
    /**
     * 图片路径
     */
    private String path;

    @TableField(exist = false)
    private String src;
    /**
     * 图片类型
     */
    private String imageType;
    /**
     * 图片文件大小
     */
    private Long fileSize;


    @TableField(exist = false)
    private String fileSizeName;
    /**
     * 图片宽度
     */
    private Integer width;
    /**
     * 图片高度
     */
    private Integer height;
    /**
     * 跳转链接
     */
    private String redirectUrl;
    /**
     * 点击量
     */
    private String hitCount;
    /**
     * 版权
     */
    private Integer copyright;
    /**
     * 排序字段
     */
    private Long sortFlag;
    /**
     * 备注
     */
    private String remark;

    @Override
    public CmsImageDO toSourceEntity() {
        CmsImageDO entity = new CmsImageDO();
        BeanUtils.copyProperties(this, entity);
        return entity;
    }

}