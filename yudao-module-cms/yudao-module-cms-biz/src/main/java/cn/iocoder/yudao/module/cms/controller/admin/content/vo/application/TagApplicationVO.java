package cn.iocoder.yudao.module.cms.controller.admin.content.vo.application;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.TagBaseVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.CmsApplicationDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/8 18:19
 **/
@Data
@Schema(description = "管理后台 - 应用程序 Response VO")
public class TagApplicationVO extends TagBaseVO {

    @Schema(description = "应用ID")
    private Long appId;

    @Schema(description = "所属内容ID")
    private Long contentId;

    @Schema(description = "所属站点ID")
    private Long siteId;
    /**
     * 文章正文（json格式）
     */
    @Schema(description = "信息正文")
    private String ApplicationContent;
    /**
     * 控件类型
     */
    @Schema(description = "控件类型")
    private String controlType;
    /**
     * 下载名称
     */
    @Schema(description = "下载名称")
    private String downName;
    /**
     * 图标-站内url
     */
    @Schema(description = "图标")
    private String downLogo;
    /**
     * 预览视频播放
     */
    @Schema(description = "预览视频播放")
    private String previewVideo;
    /**
     * 文件大小-保存字节数后转对应M,G等单位
     */
    @Schema(description = "文件大小")
    private Long fileSize;

    @Schema(description = "文件大小")
    private String fileSizeName;
    /**
     * 版本
     */
    @Schema(description = "版本")
    private String version;
    /**
     * 文件格式
     */
    @Schema(description = "文件格式")
    private String format;
    /**
     * 评级
     */
    @Schema(description = "评级")
    private Double rating;
    /**
     * 文件MD5值
     */
    @Schema(description = "文件MD5值")
    private String md5;
    /**
     * 开发商,单独管理,int 单选
     */
    @Schema(description = "开发商")
    private Integer softDev;
    /**
     * 官网,单独管理,int 单选
     */
    @Schema(description = "官网")
    private Integer softWebsite;
    /**
     * 类型,单独管理,int 单选
     */
    @Schema(description = "类型")
    private Integer softType;
    /**
     * 下载消耗积分
     */
    @Schema(description = "下载消耗积分")
    private Integer points;
    /**
     * 下载地址-站内
     */
    @Schema(description = "下载地址-站内")
    private String downUrl;
    /**
     * 下载地址-站外
     */
    @Schema(description = "下载地址-站外")
    private String downUrlWp;
    /**
     * 下载地址-采集
     */
    @Schema(description = "下载地址-采集")
    private String downUrlCj;
    /**
     * 简介
     */
    @Schema(description = "简介")
    private String description;
    /**
     * 图片集
     */
    @Schema(description = "图片集")
    private String images;
    /**
     * 详情
     */
    @Schema(description = "详情")
    private String detailed;

    public static TagApplicationVO newInstance(CmsContentDO content, CmsApplicationDO application) {
        TagApplicationVO vo = BeanUtils.toBean(application, TagApplicationVO.class);
        vo.setAppId(application.getContentId());
        return vo;
    }
}
