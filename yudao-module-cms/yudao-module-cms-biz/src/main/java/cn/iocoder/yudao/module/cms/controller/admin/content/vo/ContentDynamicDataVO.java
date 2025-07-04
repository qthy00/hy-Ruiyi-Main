package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/8 07:45
 **/
@Getter
@Setter
@NoArgsConstructor
public class ContentDynamicDataVO {

    private Long contentId;

    private Long favorites;

    private Long likes;

    private Long comments;

    private Long views;

    private Long contributorId;

    private Boolean updated;

    private Long usage;

    public ContentDynamicDataVO(CmsContentDO content) {
        this.contentId = content.getId();
        this.favorites = content.getFavoriteCount();
        this.likes = content.getLikeCount();
        this.comments = content.getCommentCount();
        this.views = content.getViewCount();
        this.contributorId = content.getContributorId();

    }

    public ContentDynamicDataVO(CmsContentDO content, Long usage) {
        this.contentId = content.getId();
        this.favorites = content.getFavoriteCount();
        this.likes = content.getLikeCount();
        this.comments = content.getCommentCount();
        this.views = content.getViewCount();
        this.contributorId = content.getContributorId();
        this.usage = usage == null ? 0L : usage;
    }

    public void increase(DynamicDataType type) {
        switch(type) {
            case Favorite -> this.favorites++;
            case Like -> this.likes++;
            case Comment -> this.comments++;
            case View -> this.views++;
            case ToolUsage -> {
                if (this.usage == null) {
                    this.usage = 1L;
                } else {
                    this.usage++;
                }
            }
        }
        this.updated = true;
    }

    public void decrease(DynamicDataType type) {
        switch(type) {
            case Favorite -> this.favorites--;
            case Like -> this.likes--;
            case Comment -> this.comments--;
            case View -> this.views--;
            case ToolUsage -> this.usage--;
        }
        this.updated = true;
    }

    public enum DynamicDataType {
        Favorite, Like, Comment, View, ToolUsage
    }
}