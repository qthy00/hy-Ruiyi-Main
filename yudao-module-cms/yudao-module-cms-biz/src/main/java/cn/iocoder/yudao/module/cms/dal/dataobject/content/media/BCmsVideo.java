package cn.iocoder.yudao.module.cms.dal.dataobject.content.media;

import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.datasource.domain.BackupBaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import org.springframework.beans.BeanUtils;

/**
 * 视频 DO
 *
 * @author Lilia
 */
@TableName(BCmsVideo.TABLE_NAME)
@Data
public class BCmsVideo extends BackupBaseEntity<CmsVideoDO> {

    public static final String TABLE_NAME = DataSourceEnum.BACKUP_TABLE_PREFIX + CmsVideoDO.TABLE_NAME;


    /**
     * 编号
     */
    private Long id;
    /**
     * 所属内容ID
     */
    private Long contentId;
    /**
     * 所属站点ID
     */
    private Long siteId;
    /**
     * 视频标题
     */
    private String title;
    /**
     * 简介
     */
    private String description;
    /**
     * 类型
     */
    private String type;
    /**
     * 目录
     */
    private String path;

    /**
     * 预览路径
     */
    @TableField(exist = false)
    private String src;
    /**
     * 文件大小
     */
    private Long fileSize;

    @TableField(exist = false)
    private String fileSizeName;
    /**
     * 格式
     */
    private String format;
    /**
     * 时长
     */
    private Long duration;
    /**
     * 视频编码方式
     */
    private String decoder;
    /**
     * 宽
     */
    private Integer width;
    /**
     * 长
     */
    private Integer height;
    /**
     * 比特率
     */
    private Integer bitRate;
    /**
     * 帧率
     */
    private Integer frameRate;
    /**
     * 版权
     */
    private Integer copyright;
    /**
     * 排序字段
     */
    private Integer sortFlag;
    /**
     * 备注
     */
    private String remark;
    /**
     * 封面
     */
    private String cover;


    /**
     * 视频封面图预览路径
     */
    @TableField(exist = false)
    private String coverSrc;

    @Override
    public CmsVideoDO toSourceEntity() {
        CmsVideoDO entity = new CmsVideoDO();
        BeanUtils.copyProperties(this, entity);
        return entity;
    }

}