package cn.iocoder.yudao.module.cms.controller.admin.content.vo.application;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.CmsApplicationDO;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 23:20
 **/
@Getter
@Setter
public class ApplicationVO extends ContentVO {

    /**
     * 应用名称
     */
    private String softName;
    /**
     * 应用图标
     */
    private String softLogo;
    /**
     * 预览视频播放
     */
    private String previewVideo;
    /**
     * 文件大小
     */
    private Long fileSize;


    private String fileSizeName;
    /**
     * 版本
     */
    private String version;
    /**
     * 文件格式
     */
    private String format;
    /**
     * 评级
     */
    private BigDecimal rating;
    /**
     * 文件MD5值
     */
    private String md5;
    /**
     * 开发商,单独管理,int 单选
     */
    private Integer softDev;
    /**
     * 官网,单独管理,int 单选
     */
    private Integer softWebsite;
    /**
     * 类型,单独管理,int 单选
     */
    private Integer softType;
    /**
     * 运行环境,单独管理,int 单选
     */
    private Integer softEnv;
    /**
     * 简介
     */
    private String description;
    /**
     * 文章正文（json格式）
     */
    private String detail;
    /**
     * 语言
     */
    private Integer language;
    /**
     * 国家
     */
    private Integer country;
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
     * 控件类型
     */
    private String controlType;
    /**
     * 排序字段
     */
    private Integer sortFlag;


    public static ApplicationVO newInstance(CmsContentDO content, CmsApplicationDO application) {
        ApplicationVO vo = new ApplicationVO();
        vo.initByContent(content, true);
        if (Objects.nonNull(application)) {
            vo.setDetail(application.getDetail());
            vo.setDownloadRemoteImage(application.getDownloadRemoteImage());
            vo.setControlType(application.getControlType());
            vo.setSoftName(application.getSoftName());
            vo.setSoftLogo(application.getSoftLogo());
            vo.setPreviewVideo(application.getPreviewVideo());
            vo.setFileSize(application.getFileSize());
            vo.setFileSizeName(application.getFileSizeName());
            vo.setVersion(application.getVersion());
            vo.setFormat(application.getFormat());
            vo.setRating(application.getRating());
            vo.setMd5(application.getMd5());
            vo.setSoftDev(application.getSoftDev());
            vo.setSoftWebsite(application.getSoftWebsite());
            vo.setSoftType(application.getSoftType());
            vo.setSoftEnv(application.getSoftEnv());
            vo.setDescription(application.getDescription());
            vo.setDetail(application.getDetail());
            vo.setLanguage(application.getLanguage());
            vo.setCountry(application.getCountry());
            vo.setCopyright(application.getCopyright());
            vo.setCopyrightScope(application.getCopyrightScope());
            vo.setReleaseDate(application.getReleaseDate());
            vo.setCover(application.getCover());
            vo.setImageSet(application.getImageSet());
            vo.setPayMode(application.getPayMode());
            vo.setDownloadPrice(application.getDownloadPrice());
            vo.setDownloadCount(application.getDownloadCount());
            vo.setDownloadPoint(application.getDownloadPoint());
            vo.setDownloadUrl(application.getDownloadUrl());
            vo.setDownloadUrlWp(application.getDownloadUrlWp());
            vo.setDownloadUrlCj(application.getDownloadUrlCj());
            vo.setExtractPassword(application.getExtractPassword());

        }
        return vo;
    }
}
