package cn.iocoder.yudao.module.cms.dal.dataobject.media;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import org.springframework.beans.BeanUtils;

/**
 * 视频 DO
 *
 * @author Lilia
 */
@TableName(CmsVideoDO.TABLE_NAME)
@KeySequence("cms_video_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsVideoDO extends BaseDO implements IBackupable<BCmsVideo> {
    public static final String TABLE_NAME = "cms_video";

    /**
     * 编号
     */
    @TableId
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
    public BCmsVideo toBackupEntity() {
        BCmsVideo backupEntity = new BCmsVideo();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }

}