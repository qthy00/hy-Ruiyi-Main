package cn.iocoder.yudao.module.cms.dal.dataobject.content.media;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BaseContentDO;
import cn.iocoder.yudao.module.cms.enums.CopyrightScopeEnum;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import org.springframework.beans.BeanUtils;

/**
 * 音频 DO
 *
 * @author Lilia
 */
@TableName(CmsAudioDO.TABLE_NAME)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsAudioDO extends BaseContentDO implements IBackupable<BCmsAudio> {

    public static final String TABLE_NAME = "cms_models_audio";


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
    public BCmsAudio toBackupEntity() {
        BCmsAudio backupEntity = new BCmsAudio();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }

}