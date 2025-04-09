package cn.iocoder.yudao.module.cms.controller.admin.content.vo.media;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.TagBaseVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsImageDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 10:56
 **/
@Data
@Schema(description = "管理后台 - 图片 Response VO")
public class TagImageVO extends TagBaseVO {

    @Schema(description = "图片ID")
    private Long imageId;

    @Schema(description = "所属内容ID")
    private Long contentId;

    @Schema(description = "所属站点ID")
    private Long siteId;

    @Schema(description = "视频标题")
    private String title;

    @Schema(description = "简介")
    private String description;

    @Schema(description = "图片原文件名")
    private String fileName;

    @Schema(description = "图片路径")
    private String path;

    @Schema(description = "访问路径")
    private String src;

    @Schema(description = "图片类型")
    private String imageType;

    @Schema(description = "图片大小")
    private Long fileSize;

    @Schema(description = "图片宽度")
    private Integer width;

    @Schema(description = "图片高度")
    private Integer height;

    @Schema(description = "跳转链接")
    private String redirectUrl;

    @Schema(description = "排序值")
    private Long sortFlag;

    public static TagImageVO newInstance(CmsImageDO image) {
        TagImageVO vo = new TagImageVO();
        vo.setImageId(image.getId());
        vo.setContentId(image.getContentId());
        vo.setSiteId(image.getSiteId());
        vo.setTitle(image.getTitle());
        vo.setDescription(image.getDescription());
        vo.setFileName(image.getFileName());
        vo.setPath(image.getPath());
        vo.setImageType(image.getImageType());
        vo.setFileSize(image.getFileSize());
        vo.setWidth(image.getWidth());
        vo.setHeight(image.getHeight());
        vo.setRedirectUrl(image.getRedirectUrl());
        vo.setSortFlag(image.getSortFlag());
        vo.setCreateBy(image.getCreator());
        vo.setUpdateBy(image.getUpdater());
        vo.setCreateTime(image.getCreateTime());
        vo.setUpdateTime(image.getUpdateTime());
        vo.setRemark(image.getRemark());
        return vo;
    }
}
