package cn.iocoder.yudao.module.cms.member.listener;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.listener.event.AfterContentDeleteEvent;
import cn.iocoder.yudao.module.cms.listener.event.AfterContentSaveEvent;
import cn.iocoder.yudao.module.cms.member.CmsMemberConstants;
import cn.iocoder.yudao.module.cms.member.service.ContributeMemberStatData;
import cn.iocoder.yudao.module.cms.service.ContentDynamicDataService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.member.listener.event.*;
import cn.iocoder.yudao.module.member.service.stat.MemberStatDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.DATA_NOT_FOUND_BY_ID;

@Component
@RequiredArgsConstructor
public class MemberListener {

    private final CmsContentService contentService;

    private final ContentDynamicDataService contentDynamicDataService;

    private final MemberStatDataService memberStatDataService;

    @EventListener
    public void afterContentSaveEvent(AfterContentSaveEvent event) {
        Long contributorId = event.getContent().getContentEntity().getContributorId();
        if (event.isAdd() && IdUtils.validate(contributorId)) {
            // 更新会员文章数量
            memberStatDataService.changeMemberStatData(contributorId, ContributeMemberStatData.TYPE, 1);
        }
    }

    @EventListener
    public void afterContentDeleteEvent(AfterContentDeleteEvent event) {
        Long contributorId = event.getContent().getContentEntity().getContributorId();
        if (IdUtils.validate(contributorId)) {
            // 更新会员文章数量
            memberStatDataService.changeMemberStatData(contributorId, ContributeMemberStatData.TYPE, -1);
        }
    }

    @EventListener
    public void beforeMemberFavorite(BeforeMemberFavoriteEvent event) {
        if (CmsMemberConstants.MEMBER_FAVORITES_DATA_TYPE.equals(event.getDataType())) {
            CmsContentDO content = this.contentService.dao().getById(event.getDataId());
            if(Objects.isNull(content)){
                throw exception(DATA_NOT_FOUND_BY_ID, "contentId", event.getDataId());
            }
        }
    }

    @EventListener
    public void afterMemberFavorite(AfterMemberFavoriteEvent event) {
        if (CmsMemberConstants.MEMBER_FAVORITES_DATA_TYPE.equals(event.getMemberFavorites().getType())) {
            // 内容收藏数+1
            this.contentDynamicDataService.increaseFavoriteCount(event.getMemberFavorites().getDataId());
        }
    }

    @EventListener
    public void afterCancelMemberFavorite(AfterMemberCancelFavoriteEvent event) {
        if (CmsMemberConstants.MEMBER_FAVORITES_DATA_TYPE.equals(event.getMemberFavorites().getType())) {
            // 内容收藏数-1
            this.contentDynamicDataService.decreaseFavoriteCount(event.getMemberFavorites().getDataId());
        }
    }

    @EventListener
    public void beforeMemberLike(BeforeMemberLikeEvent event) {
        if (CmsMemberConstants.MEMBER_LIKE_DATA_TYPE.equals(event.getDataType())) {
            CmsContentDO content = this.contentService.dao().getById(event.getDataId());
            if(Objects.isNull(content)){
                throw exception(DATA_NOT_FOUND_BY_ID, "dataId", event.getDataId());
            }
        }
    }

    @EventListener
    public void afterMemberLike(AfterMemberLikeEvent event) {
        if (CmsMemberConstants.MEMBER_LIKE_DATA_TYPE.equals(event.getMemberLike().getType())) {
            // 内容点赞数+1
            this.contentDynamicDataService.increaseLikeCount(event.getMemberLike().getDataId());
        }
    }

    @EventListener
    public void afterCancelMemberFavorite(AfterMemberCancelLikeEvent event) {
        if (CmsMemberConstants.MEMBER_LIKE_DATA_TYPE.equals(event.getMemberLike().getType())) {
            // 内容点赞数-1
            this.contentDynamicDataService.decreaseLikeCount(event.getMemberLike().getDataId());
        }
    }
}
