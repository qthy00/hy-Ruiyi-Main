package cn.iocoder.yudao.module.cms.dal.dataobject.media;

import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.datasource.domain.BackupBaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import org.springframework.beans.BeanUtils;

/**
 * 音频 DO
 *
 * @author Lilia
 */
@TableName(BCmsAudio.TABLE_NAME)
@Data
public class BCmsAudio extends BackupBaseEntity<CmsAudioDO> {

    public static final String TABLE_NAME = DataSourceEnum.BACKUP_TABLE_PREFIX + CmsAudioDO.TABLE_NAME;


    /**
     * 音频ID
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
    public CmsAudioDO toSourceEntity() {
        CmsAudioDO entity = new CmsAudioDO();
        BeanUtils.copyProperties(this, entity);
        return entity;
    }

}