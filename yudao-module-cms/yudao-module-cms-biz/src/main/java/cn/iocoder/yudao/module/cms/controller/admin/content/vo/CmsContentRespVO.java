package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentAttribute;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Content;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 内容信息 Response VO")
@Data
@ExcelIgnoreUnannotated
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CmsContentRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "19657")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "所属站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "18640")
    @ExcelProperty("所属站点ID")
    private Long siteId;

    @Schema(description = "所属栏目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "31999")
    @ExcelProperty("所属栏目ID")
    private Long catalogId;

    @Schema(description = "所属栏目祖级IDs", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("所属栏目祖级IDs")
    private String catalogAncestors;

    @Schema(description = "所属顶级栏目ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("所属顶级栏目ID")
    private Long topCatalog;

    @Schema(description = "部门ID", example = "13920")
    @ExcelProperty("部门ID")
    private Long deptId;

    @Schema(description = "部门编码")
    @ExcelProperty("部门编码")
    private String deptCode;

    @Schema(description = "内容类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("内容类型")
    private String contentType;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("标题")
    private String title;

    @Schema(description = "副标题")
    @ExcelProperty("副标题")
    private String subTitle;

    @Schema(description = "短标题")
    @ExcelProperty("短标题")
    private String shortTitle;

    @Schema(description = "标题样式")
    @ExcelProperty("标题样式")
    private String titleStyle;

    @Schema(description = "封面图")
    @ExcelProperty("封面图")
    private String logo;

    @Schema(description = "来源")
    @ExcelProperty("来源")
    private String source;

    @Schema(description = "来源URL", example = "https://www.qthy.cc")
    @ExcelProperty("来源URL")
    private String sourceUrl;

    @Schema(description = "是否原创")
    @ExcelProperty("是否原创")
    private Boolean original;

    @Schema(description = "作者")
    @ExcelProperty("作者")
    private String author;

    @Schema(description = "编辑")
    @ExcelProperty("编辑")
    private String editor;

    @Schema(description = "投稿用户ID")
    @ExcelProperty("投稿用户ID")
    private Long contributorId;

    @Schema(description = "摘要")
    @ExcelProperty("摘要")
    private String summary;

    //@Schema(description = "自定义内容静态化文件路径")
    //@ExcelProperty("自定义内容静态化文件路径")
    //private String staticPath;
    //
    @Schema(description = "状态", example = "2")
    @ExcelProperty("状态")
    private String status;

    @Schema(description = "内容属性标识列表")
    @ExcelProperty("内容属性标识列表")
    private String[] attributes;

    @Schema(description = "置顶标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("置顶标识")
    private Long topFlag;

    @Schema(description = "置顶时间")
    @ExcelProperty("置顶时间")
    private LocalDateTime topDate;

    @Schema(description = "排序字段", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序字段")
    private Long sortFlag;

    @Schema(description = "关键词")
    @ExcelProperty("关键词")
    private String[] keywords;

    @Schema(description = "TAGs")
    @ExcelProperty("TAGs")
    private String[] tags;

    @Schema(description = "复制类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("复制类型")
    private Integer copyType;

    @Schema(description = "复制源ID", example = "24899")
    @ExcelProperty("复制源ID")
    private Long copyId;

    @Schema(description = "发布时间")
    @ExcelProperty("发布时间")
    private LocalDateTime publishDate;

    @Schema(description = "下线时间")
    @ExcelProperty("下线时间")
    private LocalDateTime offlineDate;

    @Schema(description = "发布通道")
    @ExcelProperty("发布通道")
    private String publishPipe;

    @Schema(description = "发布通道属性，配置独立模板用")
    @ExcelProperty("发布通道属性，配置独立模板用")
    private String publishPipeProps;

    @Schema(description = "链接标志")
    @ExcelProperty("链接标志")
    private Boolean linkFlag;

    @Schema(description = "跳转链接", example = "https://www.qthy.cc")
    @ExcelProperty("跳转链接")
    private String redirectUrl;

    @Schema(description = "是否锁定")
    @ExcelProperty("是否锁定")
    private String isLock;

    @Schema(description = "锁定用户名")
    @ExcelProperty("锁定用户名")
    private String lockUser;

    @Schema(description = "扩展属性")
    @ExcelProperty("扩展属性")
    private String configProps;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "喜欢数", example = "10696")
    @ExcelProperty("喜欢数")
    private Long likeCount;

    @Schema(description = "评论数", example = "22658")
    @ExcelProperty("评论数")
    private Long commentCount;

    @Schema(description = "收藏数", example = "20255")
    @ExcelProperty("收藏数")
    private Long favoriteCount;

    @Schema(description = "浏览量", example = "784")
    @ExcelProperty("浏览量")
    private Long viewCount;

    @Schema(description = "SEO标题")
    @ExcelProperty("SEO标题")
    private String seoTitle;

    @Schema(description = "SEO关键词")
    @ExcelProperty("SEO关键词")
    private String seoKeywords;

    @Schema(description = "SEO描述", example = "你说的对")
    @ExcelProperty("SEO描述")
    private String seoDescription;

    @Schema(description = "备用字段1")
    @ExcelProperty("备用字段1")
    private String prop1;

    @Schema(description = "备用字段2")
    @ExcelProperty("备用字段2")
    private String prop2;

    @Schema(description = "备用字段3")
    @ExcelProperty("备用字段3")
    private String prop3;

    @Schema(description = "备用字段4")
    @ExcelProperty("备用字段4")
    private String prop4;

    @Schema(description = "封面图列表")
    @ExcelProperty("封面图列表")
    private String images;

    @Schema(description = "内容链接")
    @ExcelProperty("内容链接")
    private String link;

    /**
     * 全栈答题次数
     */
    @Schema(description = "全栈答题次数")
    @ExcelProperty("全栈答题次数")
    private Long num;
    /**
     * 正确次数
     */
    @Schema(description = "正确次数")
    @ExcelProperty("正确次数")
    private Long correctNum;

    @Schema(description = "题型")
    @ExcelProperty("题型")
    private Integer type;


    public static CmsContentRespVO newInstance(CmsContentDO content, String publishPipeCode, boolean preview) {
        CmsContentRespVO vo = new CmsContentRespVO();
        BeanUtils.copyProperties(content, vo);
        vo.setAttributes(ContentAttribute.convertStr(content.getAttributes()));
        if (StrUtils.isNotEmpty(content.getImages())) {
            // 兼容历史版本
            vo.setLogo(content.getImages().get(0));
        }
        return vo;
    }

    public static CmsContentRespVO newInstance(CmsContentDO content) {
        CmsContentRespVO vo = new CmsContentRespVO();
        BeanUtils.copyProperties(content, vo);
        vo.setAttributes(ContentAttribute.convertStr(content.getAttributes()));
        if (StrUtils.isNotEmpty(content.getImages())) {
            // 兼容历史版本
            vo.setLogo(content.getImages().get(0));
        }
        vo.setLink(InternalUrlUtils.getInternalUrl(InternalDataType_Content.ID, content.getId()));
        return vo;
    }

}