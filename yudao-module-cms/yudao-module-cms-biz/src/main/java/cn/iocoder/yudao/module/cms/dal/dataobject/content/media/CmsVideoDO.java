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
 * 视频 DO
 *
 * @author Lilia
 */
@TableName(value = CmsVideoDO.TABLE_NAME, autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsVideoDO extends BaseContentDO implements IBackupable<BCmsVideo> {

    public static final String TABLE_NAME = "cms_models_video";

    /**
     * 视频标题
     */
    private String videoName;
    /**
     * 视频介绍
     */
    private String description;
    /**
     * 时长
     */
    private Long duration;
    /**
     * 分辨率（如300dpi、72dpi，印刷素材关键参数）
     */
    private String resolution;
    /**
     * 宽
     */
    private Integer width;
    /**
     * 长
     */
    private Integer height;
    /**
     * 视频编码方式
     */
    private String videoDecoder;
    /**
     * 音频编码方式
     */
    private String audioDecoder;
    /**
     * 帧率
     */
    private String frameRate;
    /**
     * 比特率
     */
    private Integer bitRate;
    /**
     * 语言
     */
    private Integer language;
    /**
     * 国家
     */
    private Integer country;
    /**
     * 字幕
     */
    private Integer subtitle;
    /**
     * 演员
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> actor;
    /**
     * 授权范围
     */
    private CopyrightScopeEnum copyrightScope;
    /**
     * 图片集
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> imageSet;
    /**
     * 视频地址
     */
    private String path;

    /**
     * 排序字段
     */
    private Integer sortFlag;

    @Override
    public BCmsVideo toBackupEntity() {
        BCmsVideo backupEntity = new BCmsVideo();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }

}