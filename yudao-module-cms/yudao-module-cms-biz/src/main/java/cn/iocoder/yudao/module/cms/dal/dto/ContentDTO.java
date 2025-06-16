package cn.iocoder.yudao.module.cms.dal.dto;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsTagsRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentAttribute;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentOpType;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.ContentTagConvert;
import cn.iocoder.yudao.module.cms.service.content.InitByContent;
import lombok.Data;
import org.checkerframework.checker.units.qual.N;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.DATA_NOT_FOUND_BY_ID;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 23:02
 **/
@Data
public class ContentDTO implements InitByContent {
    /**
     * 操作类型
     */
    private String opType;

    /**
     * 信息分类信息
     */
    private List<CmsClassificationsReqVO> classifications;

    /**
     * 内容ID
     */
    private Long id;

    /**
     * 栏目ID
     */
    private Long catalogId;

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
     * 是否链接内容
     */
    private Boolean linkFlag;

    /**
     * 链接
     */
    private String redirectUrl;

    /**
     * 置顶标识
     */
    private Long topFlag;

    /**
     * 内容属性值数组
     */
    private String[] attributes;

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
    private LocalDateTime publishDate;

    /**
     * 下线时间
     */
    private LocalDateTime offlineDate;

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

    /**
     * 发布通道
     */
    private String[] publishPipe;

    /**
     * 独立模板
     */
    private Map<String, Object> template;

    /**
     * 独立路径
     */
    private String staticPath;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 发布通道配置
     */
    private List<CmsPublishPipePropVO> publishPipeProps;

    /**
     * 栏目扩展配置
     */
    private Map<String, Object> catalogConfigProps = new HashMap<>();

    /**
     * 自定义参数
     */
    private Map<String, Object> params;

    /**
     * 状态
     */
    private String status;

    /**
     * SEO标题
     */
    private String seoTitle;

    /**
     * SEO关键词
     */
    private String seoKeywords;

    /**
     * SEO描述
     */
    private String seoDescription;

    /**
     * 备用字段1
     */
    private String prop1;

    /**
     * 备用字段2
     */
    private String prop2;

    /**
     * 备用字段3
     */
    private String prop3;

    /**
     * 备用字段4
     */
    private String prop4;


    @Override
    public void setImages(List<String> images) {
        this.images = images;
    }

    @Override
    public void setAttributes(String[] attributes) {
        this.attributes = attributes;
    }

    @Override
    public void setLogo(String logo) {
        this.logo = logo;
    }

    @Override
    public void setImagesSrc(List<String> imagesSrc) {
        this.imagesSrc = imagesSrc;
    }

    @Override
    public void setTags(List<CmsTagsRespVO> tags){
        this.tags = tags;
    }

    public CmsContentDO convertToContentEntity(CmsContentService contentService) {
        CmsContentDO contentEntity;
        if (ContentOpType.UPDATE.equals(this.getOpType())) {
            contentEntity = contentService.dao().getById(this.getId());
            if(contentEntity == null){
                throw exception(DATA_NOT_FOUND_BY_ID, "contentId", this.getId());
            }
        } else {
            contentEntity = new CmsContentDO();
            contentEntity.setId(IdUtils.getSnowflakeId());
        }
        BeanUtils.copyProperties(this, contentEntity);
        contentEntity.setSiteId(ServletUtils.getCurrentSite());
        contentEntity.setAttributes(ContentAttribute.convertInt(this.getAttributes()));
        contentEntity.setTags(ContentTagConvert.convertTagId(this.getTags()));
        // 发布通道配置
        Map<String, Map<String, Object>> publishPipProps = new HashMap<>();

        if(this.getPublishPipeProps() != null){
            this.getPublishPipeProps().forEach(prop -> {
                publishPipProps.put(prop.getCode(), prop.getProps());
            });
            contentEntity.setPublishPipeProps(publishPipProps);
        }
        return contentEntity;
    }

    public static ContentDTO newInstance(CmsContentDO cmsContent) {
        ContentDTO dto = new ContentDTO();
        dto.initByContent(cmsContent, false);
        return dto;
    }
}
