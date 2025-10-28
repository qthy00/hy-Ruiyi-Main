package cn.iocoder.yudao.module.cms.controller.admin.content.vo.media;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.TagBaseVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsAudioDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 03:48
 **/
@Schema(description = "管理后台 - 音频 Response VO")
@Data
public class TagAudioVO extends TagBaseVO {

    @Schema(description = "音频ID")
    private Long audioId;

    @Schema(description = "所属内容ID")
    private Long contentId;

    @Schema(description = "所属站点ID")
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

    public static TagAudioVO newInstance(CmsAudioDO audio) {
        TagAudioVO vo = new TagAudioVO();
        vo.setAudioId(audio.getId());
        vo.setContentId(audio.getContentId());
        vo.setSiteId(audio.getSiteId());
        vo.setAudioName(audio.getAudioName());
        vo.setFormat(audio.getFormat());
        vo.setFileSize(audio.getFileSize());
        vo.setFileSizeName(audio.getFileSizeName());
        vo.setMd5(audio.getMd5());
        vo.setAuthor(audio.getAuthor());
        vo.setDescription(audio.getDescription());
        vo.setType(audio.getType());
        vo.setDuration(audio.getDuration());
        vo.setDecoder(audio.getDecoder());
        vo.setChannels(audio.getChannels());
        vo.setBitRate(audio.getBitRate());
        vo.setSamplingRate(audio.getSamplingRate());
        vo.setCoverImage(audio.getCoverImage());
        vo.setPreview(audio.getPreview());
        vo.setReleaseDate(audio.getReleaseDate());
        vo.setFrameRate(audio.getFrameRate());
        vo.setCopyright(audio.getCopyright());
        vo.setCopyrightScope(audio.getCopyrightScope());
        vo.setPayMode(audio.getPayMode());
        vo.setDownloadRemoteImage(audio.getDownloadRemoteImage());
        vo.setDownloadPrice(audio.getDownloadPrice());
        vo.setDownloadCount(audio.getDownloadCount());
        vo.setDownloadPoint(audio.getDownloadPoint());
        vo.setDownloadUrl(audio.getDownloadUrl());
        vo.setDownloadUrlWp(audio.getDownloadUrlWp());
        vo.setDownloadUrlCj(audio.getDownloadUrlCj());
        vo.setExtractPassword(audio.getExtractPassword());
        vo.setVoice(audio.getVoice());
        vo.setArea(audio.getArea());
        vo.setSortFlag(audio.getSortFlag());
        vo.setRemark(audio.getRemark());
        return vo;
    }
}
