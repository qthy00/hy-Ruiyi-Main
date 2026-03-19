package cn.iocoder.yudao.module.cms.dal.dataobject.content;


import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseNoDelDO;
import cn.iocoder.yudao.framework.mybatis.core.type.LongListTypeHandler;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description 内容信息 DO
 * @date 2025/2/24 16:29
 **/

@TableName(value = CmsContentDO.TABLE_NAME, autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsContentDO extends BaseNoDelDO implements IBackupable<BCmsContent> {

    public static final String TABLE_NAME = "cms_content";

    public static final Map<String, SFunction<CmsContentDO, ?>> MAP_PARAMS = Map.of(
            "publishDate", CmsContentDO::getPublishDate,"createTime", CmsContentDO::getCreateTime,
            "viewCount", CmsContentDO::getViewCount, "favoriteCount", CmsContentDO::getFavoriteCount,
            "likeCount", CmsContentDO::getLikeCount, "commentCount", CmsContentDO::getCommentCount);

    public static SFunction<CmsContentDO, ?> getSFunction(String key) {
        return MAP_PARAMS.get(key);
    }


    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 所属站点ID
     */
    private Long siteId;
    /**
     * 所属栏目ID
     */
    @TableField(exist = false)
    private Long categoryId;

    @TableField(exist = false)
    private String categoryName;


    /**
     * 所属栏目祖级IDs
     */
    //private String catalogAncestors;
    /**
     * 所属顶级栏目ID
     */
    //private Long topCatalog;
    /**
     * 部门ID
     */
    private Long deptId;
    /**
     * 部门编码
     */
    private String deptCode;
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
    @TableField(exist = false)
    private String logo;

    /**
     * 封面图字段
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> images;

    /**
     * 来源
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
     * 自定义内容静态化文件路径
     */
    private String staticPath;
    /**
     * 状态
     */
    private String status;
    /**
     * 内容属性
     */
    private Integer attributes;
    /**
     * 置顶标识
     */
    private Long topFlag;
    /**
     * 置顶时间
     */
    private LocalDateTime topDate;
    /**
     * 排序字段
     */
    private Long sortFlag;
    /**
     * 关键词
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private String[] keywords;
    /**
     * TAGs
     */
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> tags;
    /**
     * 复制类型
     */
    private Integer copyType;
    /**
     * 复制源ID
     */
    private Long copyId;
    /**
     * 发布时间
     */
    private LocalDateTime publishDate;
    /**
     * 下线时间
     */
    private LocalDateTime offlineDate;
    /**
     * 发布通道
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private String[] publishPipe;
    /**
     * 发布通道属性，配置独立模板用
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Map<String, Object>> publishPipeProps;
    /**
     * 链接标志
     */
    private Boolean linkFlag;
    /**
     * 跳转链接
     */
    private String redirectUrl;
    /**
     * 是否锁定
     */
    private Boolean isLock;
    /**
     * 锁定用户名
     */
    private String lockUser;
    /**
     * 扩展属性
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> configProps;
    /**
     * 备注
     */
    private String remark;
    /**
     * 评分
     */
    private BigDecimal rating;
    /**
     * 评分人数
     */
    private Integer ratingCount;
    /**
     * 喜欢数
     */
    private Long likeCount;
    /**
     * 不喜欢数
     */
    private Long dislikeCount;
    /**
     * 评论数
     */
    private Long commentCount;
    /**
     * 收藏数
     */
    private Long favoriteCount;
    /**
     * 浏览量
     */
    private Long viewCount;
    /**
     * 贡献ID
     */
    private Long contributorId;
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
     * 属性1
     */
    private String prop1;
    /**
     * 属性2
     */
    private String prop2;
    /**
     * 属性3
     */
    private String prop3;
    /**
     * 属性4
     */
    private String prop4;

    @TableField(exist = false)
    private List<CmsClassificationsReqVO> classifications;

    public boolean isLock() {
        return YesOrNo.isYes(getIsLock());
    }

    public boolean isLinkContent() {
        return YesOrNo.isYes(getLinkFlag());
    }

    @Override
    public BCmsContent toBackupEntity() {
        BCmsContent backupEntity = new BCmsContent();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }


}