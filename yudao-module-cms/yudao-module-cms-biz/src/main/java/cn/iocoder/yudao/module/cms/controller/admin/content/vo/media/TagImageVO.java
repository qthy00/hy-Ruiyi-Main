package cn.iocoder.yudao.module.cms.controller.admin.content.vo.media;

import cn.iocoder.yudao.framework.mybatis.core.type.StringListTypeHandler;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.TagBaseVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsImageDO;
import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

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

    /**
     * 图片标题
     */
    private String imageName;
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
     * 图片宽度
     */
    private Integer width;
    /**
     * 图片高度
     */
    private Integer height;
    /**
     * 图片摘要
     */
    private String description;
    /**
     * 图片原文件名
     */
    private String fileName;
    /**
     * 图片路径
     */
    private String path;
    /**
     * 分辨率（如300dpi、72dpi，印刷素材关键参数）
     */
    private String resolution;
    /**
     * 图层数量
     */
    private String layerCount;
    /**
     * 色彩模式
     */
    private String colorMode;
    /**
     * 主色调
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> colors;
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
     * 作者
     */
    private String author;
    /**
     * 预览地址(缩略图地址）
     */
    private String preview;

    @TableField(exist = false)
    private String src;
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
     * 排序字段
     */
    private Long sortFlag;
    /**
     * 备注
     */
    private String remark;

    public static TagImageVO newInstance(CmsImageDO image) {
        TagImageVO vo = new TagImageVO();
        vo.setImageId(image.getId());
        vo.setContentId(image.getContentId());
        vo.setSiteId(image.getSiteId());
        vo.setImageName(image.getImageName());
        vo.setFormat(image.getFormat());
        vo.setMd5(image.getMd5());
        vo.setFileSize(image.getFileSize());
        vo.setFileSizeName(image.getFileSizeName());
        vo.setResolution(image.getResolution());
        vo.setLayerCount(image.getLayerCount());
        vo.setColorMode(image.getColorMode());
        vo.setColors(image.getColors());
        vo.setCopyright(image.getCopyright());
        vo.setCopyrightScope(image.getCopyrightScope());
        vo.setReleaseDate(image.getReleaseDate());
        vo.setAuthor(image.getAuthor());
        vo.setPreview(image.getPreview());
        vo.setSrc(image.getSrc());
        vo.setDownloadRemoteImage(image.getDownloadRemoteImage());
        vo.setPayMode(image.getPayMode());
        vo.setDownloadPrice(image.getDownloadPrice());
        vo.setDownloadCount(image.getDownloadCount());
        vo.setDownloadPoint(image.getDownloadPoint());
        vo.setDownloadUrl(image.getDownloadUrl());
        vo.setDownloadUrlWp(image.getDownloadUrlWp());
        vo.setDownloadUrlCj(image.getDownloadUrlCj());
        vo.setExtractPassword(image.getExtractPassword());
        vo.setDescription(image.getDescription());
        vo.setFileName(image.getFileName());
        vo.setPath(image.getPath());
        vo.setWidth(image.getWidth());
        vo.setHeight(image.getHeight());
        vo.setSortFlag(image.getSortFlag());
        vo.setRemark(image.getRemark());
        return vo;
    }
}
