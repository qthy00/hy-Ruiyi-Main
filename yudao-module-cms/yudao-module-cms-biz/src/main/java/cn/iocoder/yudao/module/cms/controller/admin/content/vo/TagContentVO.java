/*
 * Copyright 2022-2024 兮玥(190785909@qq.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.fixed.ContentAttribute;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 内容标签数据对象
 *
 * @author 兮玥
 * @email 190785909@qq.com
 */
@Getter 
@Setter
public class TagContentVO extends TagBaseVO {

    @Schema(description = "内容ID")
    private Long contentId;

    @Schema(description = "所属站点ID")
    private Long siteId;

    @Schema(description = "所属栏目ID")
    private Long catalogId;

    @Schema(description = "所属栏目祖级IDs")
    private String catalogAncestors;

    @Schema(description = "所属顶级栏目")
    private Long topCatalog;

    @Schema(description = "所属部门ID")
    private Long deptId;

    @Schema(description = "所属部门编码")
    private String deptCode;

    @Schema(description = "内容类型")
    private String contentType;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "副标题")
    private String subTitle;

    @Schema(description = "短标题")
    private String shortTitle;

    @Schema(description = "标题样式")
    private String titleStyle;

    @Schema(description = "封面图")
    private String logo;

    @Schema(description = "封面图访问路径")
    private String logoSrc;

    @Schema(description = "封面图列表")
    private List<String> images;

    @Schema(description = "来源")
    private String source;

    @Schema(description = "来源URL")
    private String sourceUrl;

    @Schema(description = "是否原创")
    private Boolean original;

    @Schema(description = "作者")
    private String author;

    @Schema(description = "编辑")
    private String editor;

    @Schema(description = "投稿用户ID")
    private Long contributorId;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "内容属性标识列表")
    private String[] attributes;

    @Schema(description = "是否链接内容")
    private Boolean linkFlag;

    @Schema(description = "跳转链接（linkFlag==Y）")
    private String redirectUrl;

    @Schema(description = "置顶标识")
    private Long topFlag;

    @Schema(description = "置顶结束时间")
    private LocalDateTime topDate;

    @Schema(description = "排序值")
    private Long sortFlag;

    @Schema(description = "关键词")
    private String[] keywords;

    @Schema(description = "TAGs")
    private String[] tags;

    @Schema(description = "发布时间")
    private LocalDateTime publishDate;

    @Schema(description = "SEO标题")
    private String seoTitle;

    @Schema(description = "SEO关键词")
    private String seoKeywords;

    @Schema(description = "SEO描述")
    private String seoDescription;

    @Schema(description = "点赞数（非实时）")
    private Long likeCount;

    @Schema(description = "评论数（非实时）")
    private Long commentCount;

    @Schema(description = "收藏数（非实时）")
    private Long favoriteCount;

    @Schema(description = "文章浏览数（非实时）")
    private Long viewCount;

    @Schema(description = "备用字段1")
    private String prop1;

    @Schema(description = "备用字段2")
    private String prop2;

    @Schema(description = "备用字段3")
    private String prop3;

    @Schema(description = "备用字段4")
    private String prop4;

    @Schema(description = "内容链接")
    private String link;

    public static TagContentVO newInstance(CmsContentDO content, String publishPipeCode, boolean preview) {
        TagContentVO vo = new TagContentVO();
        BeanUtils.copyProperties(content, vo);
        vo.setAttributes(ContentAttribute.convertStr(content.getAttributes()));
        if (StrUtils.isNotEmpty(content.getImages())) {
            // 兼容历史版本
            vo.setLogo(content.getImages().get(0));
            vo.setLogoSrc(InternalUrlUtils.getActualUrl(content.getLogo(), publishPipeCode, preview));
        }
        return vo;
    }
}
