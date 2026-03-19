package cn.iocoder.yudao.module.cms.controller.admin.content.vo.application;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.TagBaseVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.CmsApplicationDO;
import cn.iocoder.yudao.module.cms.enums.CopyrightScopeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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
    private CopyrightScopeEnum copyrightScope;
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

    public static TagApplicationVO newInstance(CmsContentDO content, CmsApplicationDO application) {
        TagApplicationVO vo = BeanUtils.toBean(application, TagApplicationVO.class);
        vo.setAppId(application.getContentId());
        return vo;
    }
}
