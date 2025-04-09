package cn.iocoder.yudao.module.cms.controller.admin.content.vo.application;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.CmsApplicationDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Getter;
import lombok.Setter;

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
     * 文章正文（html格式）
     */
    private String contentHtml;
    /**
     * 是否下载远程图片
     */
    private Boolean downloadRemoteImage;
    /**
     * 文档格式
     */
    private String controlType;
    /**
     * 下载名称
     */
    private String downName;
    /**
     * 图标-站内url
     */
    private String downLogo;
    /**
     * 预览视频播放
     */
    private String previewVideo;
    /**
     * 文件大小-保存字节数后转对应M,G等单位
     */
    private Long fileSize;

    @TableField(exist = false)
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
    private Double rating;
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
     * 下载消耗积分
     */
    private Integer points;
    /**
     * 下载地址-站内
     */
    private String downUrl;
    /**
     * 下载地址-站外
     */
    private String downUrlWp;
    /**
     * 下载地址-采集
     */
    private String downUrlCj;
    /**
     * 简介
     */
    private String description;
    /**
     * 详情
     */
    private String detailed;

    public static ApplicationVO newInstance(CmsContentDO content, CmsApplicationDO application) {
        ApplicationVO vo = new ApplicationVO();
        vo.initByContent(content, true);
        if (Objects.nonNull(application)) {
            vo.setContentHtml(application.getContentHtml());
            vo.setDownloadRemoteImage(application.getDownloadRemoteImage());
            vo.setControlType(application.getControlType());
            vo.setDownName(application.getDownName());
            vo.setDownLogo(application.getDownLogo());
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
            vo.setPoints(application.getPoints());
            vo.setDownUrl(application.getDownUrl());
            vo.setDownUrlWp(application.getDownUrlWp());
            vo.setDownUrlCj(application.getDownUrlCj());
            vo.setDescription(application.getDescription());
            vo.setDetailed(application.getDetailed());
        }
        return vo;
    }
}
