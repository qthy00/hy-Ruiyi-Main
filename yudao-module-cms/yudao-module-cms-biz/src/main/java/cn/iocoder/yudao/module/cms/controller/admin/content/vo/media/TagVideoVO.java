package cn.iocoder.yudao.module.cms.controller.admin.content.vo.media;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.TagBaseVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsVideoDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 12:27
 **/
@Data
@Schema(description = "管理后台 - 视频 Response VO")
public class TagVideoVO extends TagBaseVO {

    @Schema(description = "视频ID")
    private Long videoId;

    @Schema(description = "所属内容ID")
    private Long contentId;

    @Schema(description = "所属站点ID")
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
    private String src;

    /**
     * 排序字段
     */
    private Integer sortFlag;
    /**
     * 备注
     */
    private String remark;

    public static TagVideoVO newInstance(CmsVideoDO video) {
        TagVideoVO vo = new TagVideoVO();
        vo.setVideoId(video.getId());
        vo.setContentId(video.getContentId());
        vo.setSiteId(video.getSiteId());
        vo.setVideoName(video.getVideoName());
        vo.setFormat(video.getFormat());
        vo.setFileSize(video.getFileSize());
        vo.setFileSizeName(video.getFileSizeName());
        vo.setMd5(video.getMd5());
        vo.setDuration(video.getDuration());
        vo.setResolution(video.getResolution());
        vo.setWidth(video.getWidth());
        vo.setHeight(video.getHeight());
        vo.setVideoDecoder(video.getVideoDecoder());
        vo.setAudioDecoder(video.getAudioDecoder());
        vo.setFrameRate(video.getFrameRate());
        vo.setLanguage(video.getLanguage());
        vo.setCountry(video.getCountry());
        vo.setSubtitle(video.getSubtitle());
        vo.setDirector(video.getDirector());
        vo.setActor(video.getActor());
        vo.setBitRate(video.getBitRate());
        vo.setFrameRate(video.getFrameRate());
        vo.setCopyright(video.getCopyright());
        vo.setCopyrightScope(video.getCopyrightScope());
        vo.setReleaseDate(video.getReleaseDate());
        vo.setImageSet(video.getImageSet());
        vo.setCover(video.getCover());
        vo.setPath(video.getPath());
        vo.setDownloadRemoteImage(video.getDownloadRemoteImage());
        vo.setPayMode(video.getPayMode());
        vo.setDownloadPrice(video.getDownloadPrice());
        vo.setDownloadCount(video.getDownloadCount());
        vo.setDownloadPoint(video.getDownloadPoint());
        vo.setDownloadUrl(video.getDownloadUrl());
        vo.setDownloadUrlWp(video.getDownloadUrlWp());
        vo.setDownloadUrlCj(video.getDownloadUrlCj());
        vo.setExtractPassword(video.getExtractPassword());
        vo.setSrc(video.getSrc());
        vo.setSortFlag(video.getSortFlag());
        vo.setRemark(video.getRemark());
        return vo;
    }
}
