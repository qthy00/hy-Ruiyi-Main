package cn.iocoder.yudao.module.cms.dal.dataobject.content.media;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import org.springframework.beans.BeanUtils;

/**
 * 图片 DO
 *
 * @author Lilia
 */
@TableName(CmsImageDO.TABLE_NAME)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsImageDO extends BaseDO implements IBackupable<BCmsImage> {

    public static final String TABLE_NAME = "cms_models_image";

    /**
     * 主键ID
     */
    @TableId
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
    public BCmsImage toBackupEntity() {
        BCmsImage backupEntity = new BCmsImage();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }

}