package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsTagsRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.service.content.InitByContent;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 22:55
 **/
@Data
public class ContentApiVO implements InitByContent {
    /**
     * 内容ID
     */
    private Long contentId;

    /**
     * 栏目ID
     */
    private Long catalogId;

    /**
     * 栏目名称
     */
    private String catalogName;

    /**
     * 栏目链接
     */
    private String catalogLink;

    /**
     * 内容类型
     */
    private String contentType;

    /**
     * 标题
     */
    private String title;

    /**
     * 副标题
     */
    private String subTitle;

    /**
     * 短标题
     */
    private String shortTitle;

    /**
     * 标题样式
     */
    private String titleStyle;

    /**
     * 封面图
     */
    private String logo;

    /**
     * 封面图预览路径
     */
    private String logoSrc;

    /**
     * 其他图片
     */
    private List<String> images = List.of();

    /**
     * 其他图片预览路径
     */
    private List<String> imagesSrc = List.of();

    /**
     * 发布链接
     */
    private String link;

    /**
     * 来源名称
     */
    private String source;

    /**
     * 来源URL
     */
    private String sourceUrl;

    /**
     * 是否原创
     */
    private Boolean original;

    /**
     * 作者
     */
    private String author;

    /**
     * 编辑
     */
    private String editor;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 内容属性值数组
     */
    private String[] attributes;

    /**
     * 置顶标识
     */
    private Long topFlag;

    /**
     * 关键词
     */
    private String[] keywords;

    /**
     * TAG
     */
    private List<CmsTagsRespVO> tags;

    /**
     * 发布时间
     */
    private Long publishDate;

    /**
     * 点赞数
     */
    private Long likeCount;

    /**
     * 评论数
     */
    private Long commentCount;

    /**
     * 收藏数
     */
    private Long favoriteCount;

    /**
     * 文章浏览数
     */
    private Long viewCount;

    @Override
    public void setLogo (String logo) {
        this.logo = logo;
    }

    @Override
    public void setAttributes(String[] attributes){
        this.attributes = attributes;
    }

    @Override
    public void setImages(List<String> images){
        this.images = images;
    }

    @Override
    public void setImagesSrc(List<String> imagesSrc){
        this.imagesSrc = imagesSrc;
    }

    @Override
    public void setTags(List<CmsTagsRespVO> tags){
        this.tags = tags;
    }

    public static ContentApiVO newInstance(CmsContentDO content) {
        ContentApiVO vo = new ContentApiVO();
        vo.initByContent(content, false);
        return vo;
    }
}
