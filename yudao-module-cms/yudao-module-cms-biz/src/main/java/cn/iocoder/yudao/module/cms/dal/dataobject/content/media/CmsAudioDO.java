package cn.iocoder.yudao.module.cms.dal.dataobject.content.media;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;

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
    private String audioName;
    /**
     * 格式
     */
    private String format;
    /**
     * 文件大小
     */
    private Long fileSize;

    @TableField(exist = false)
    private String fileSizeName;
    /**
     * 文件MD5
     */
    private String md5;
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
     * 作者
     */
    private String author;
    /**
     * 帧率
     */
    private String frameRate;
    /**
     * 版权归属,单独管理,int 单选
     */
    private Integer copyright;
    /**
     * 授权范围
     */
    private String copyrightScope;
    /**
     * 发布日期
     */
    private LocalDateTime releaseDate;
    /**
     * 封面图
     */
    private String coverImage;
    /**
     * 音频预览地址
     */
    private String preview;
    /**
     * 简介
     */
    private String description;
    /**
     * 收费模式：0-免费，1-会员免费，2-积分，3-收费
     */
    private Integer payMode;

    /**
     * 是否下载远程图片
     */
    private Boolean downloadRemoteImage;
    /**
     * 下载所需金额（单位：分）
     */
    private Integer downloadPrice;
    /**
     * 下载次数
     */
    private Integer downloadCount;
    /**
     * 下载所需积分
     */
    private Integer downloadPoint;
    /**
     * 下载地址：站内
     */
    private String downloadUrl;
    /**
     * 下载地址：网盘
     */
    private String downloadUrlWp;
    /**
     * 下载地址：采集
     */
    private String downloadUrlCj;
    /**
     * 解压密码
     */
    private String extractPassword;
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
     * 备注
     */
    private String remark;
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