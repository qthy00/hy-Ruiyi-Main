package cn.iocoder.yudao.module.cms.dal.dataobject.content.media;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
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
public class CmsAudioDO extends BaseDO implements IBackupable<BCmsAudio> {

    public static final String TABLE_NAME = "cms_models_audio";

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
    /**
     * 版权归属,单独管理,int 单选
     */
    private Integer copyright;
    /**
     * 文件MD5
     */
    private String md5;
    /**
     * 下载需要的积分
     */
    private Integer points;
    /**
     * 下载地址：站内
     */
    private String down_url;
    /**
     * 下载地址：站外
     */
    private String down_url_wp;
    /**
     * 下载地址：采集
     */
    private String down_url_cj;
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