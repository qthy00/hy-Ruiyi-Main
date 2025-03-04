package cn.iocoder.yudao.module.cms.mq.dto;

import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 22:16
 **/
@Data
public class MqContentDTO {

    private Long id;

    /**
     * 内容类型
     */
    private String contentType;
    /**
     * 所属站点ID
     */
    private Long siteId;
    /**
     * 所属栏目ID
     */
    private Long catalogId;
    /**
     * 所属栏目祖级IDs
     */
    private String catalogAncestors;

    private Long topCatalog;

    /**
     * 作者
     */
    private String author;
    /**
     * 编辑
     */
    private String editor;
    /**
     * 关键词
     */
    private String[] keywords;
    /**
     * TAGs
     */
    private String[] tags;

    private LocalDateTime createTime;
    /**
     * 封面图
     */
    private String logo;
    /**
     * 状态
     */
    private String status;
    /**
     * 发布时间
     */
    private LocalDateTime publishDate;

    private String link;

    /**
     * 标题
     */
    private String title;

    /**
     * 摘要
     */
    private String summary;


    private String fullText;

    private Integer copyType;

    private Boolean linkFlag;

    private Long contributorId;

    private String creator;

    public boolean isLinkContent() {
        return YesOrNo.isYes(getLinkFlag());
    }

}
