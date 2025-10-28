package cn.iocoder.yudao.module.cms.dal.dataobject.content.media;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import cn.iocoder.yudao.framework.mybatis.core.type.StringListTypeHandler;
import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;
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
public class CmsVideoDO extends BaseDO implements IBackupable<BCmsVideo> {

    public static final String TABLE_NAME = "cms_models_video";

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
    private String videoName;
    /**
     * 视频介绍
     */
    private String description;
    /**
     * 格式
     */
    private String format;
    /**
     * 图片文件大小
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
     * 导演/创作者
     */
    private String director;
    /**
     * 演员
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> actor;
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
     * 封面
     */
    private String cover;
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
     * 是否下载远程图片
     */
    private Boolean downloadRemoteImage;
    /**
     * 收费模式：0-免费，1-会员免费，2-积分，3-收费
     */
    private Integer payMode;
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

    @Override
    public BCmsVideo toBackupEntity() {
        BCmsVideo backupEntity = new BCmsVideo();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }

}