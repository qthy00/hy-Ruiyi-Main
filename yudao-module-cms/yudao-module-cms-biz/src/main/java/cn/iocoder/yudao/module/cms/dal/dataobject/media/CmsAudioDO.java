package cn.iocoder.yudao.module.cms.dal.dataobject.media;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsArticle;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import org.springframework.beans.BeanUtils;

/**
 * 音频 DO
 *
 * @author Lilia
 */
@TableName(CmsAudioDO.TABLE_NAME)
@KeySequence("cms_audio_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsAudioDO extends BaseDO implements IBackupable<BCmsAudio> {

    public static final String TABLE_NAME = "cms_audio";

    /**
     * ID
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
     * 音频标题
     */
    private String title;
    /**
     * 作者
     */
    private String author;
    /**
     * 简介
     */
    private String description;
    /**
     * 类型
     */
    private String type;
    /**
     * 音频文件路径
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
     * 编码方式
     */
    private String decoder;
    /**
     * 声道数
     */
    private Integer channels;
    /**
     * 比特率
     */
    private Integer bitRate;
    /**
     * 采样率
     */
    private Integer samplingRate;
    /**
     * 排序字段
     */
    private Integer sortFlag;
    /**
     * 备注
     */
    private String remark;

    @Override
    public BCmsAudio toBackupEntity() {
        BCmsAudio backupEntity = new BCmsAudio();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }

}