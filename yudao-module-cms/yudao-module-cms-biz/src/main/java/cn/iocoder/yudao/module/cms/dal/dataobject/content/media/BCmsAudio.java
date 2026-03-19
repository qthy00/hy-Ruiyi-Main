package cn.iocoder.yudao.module.cms.dal.dataobject.content.media;

import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BaseBackupContentDO;
import cn.iocoder.yudao.module.cms.enums.CopyrightScopeEnum;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;

/**
 * 音频 DO
 *
 * @author Lilia
 */
@TableName(BCmsAudio.TABLE_NAME)
@Data
public class BCmsAudio extends BaseBackupContentDO<CmsAudioDO> {

    public static final String TABLE_NAME = DataSourceEnum.BACKUP_TABLE_PREFIX + CmsAudioDO.TABLE_NAME;


    /**
     * 音频标题
     */
    private String audioName;
    /**
     * 时长
     */
    private Long duration;
    /**
     * 采样率
     */
    private Integer samplingRate;
    /**
     * 比特率
     */
    private Integer bitRate;
    /**
     * 声道数
     */
    private Integer channels;
    /**
     * 编码方式
     */
    private String decoder;
    /**
     * 帧率
     */
    private String frameRate;
    /**
     * 授权范围
     */
    private CopyrightScopeEnum copyrightScope;
    /**
     * 发布日期
     */
    private LocalDateTime releaseDate;
    /**
     * 音频预览地址
     */
    private String preview;
    /**
     * 简介
     */
    private String description;
    /**
     * 类型
     */
    private String type;
    /**
     * 预览路径
     */
    @TableField(exist = false)
    private String src;
    /**
     * 排序字段
     */
    private Integer sortFlag;
    /**
     * 音质：0-普通，1- Lossless
     */
    private Integer voice;
    /**
     * 地区：0- 全部，1-华语，2-欧美，3-韩国，4-日本
     */
    private Integer area;

    @Override
    public CmsAudioDO toSourceEntity() {
        CmsAudioDO entity = new CmsAudioDO();
        BeanUtils.copyProperties(this, entity);
        return entity;
    }

}