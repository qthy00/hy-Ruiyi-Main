package cn.iocoder.yudao.module.bbs.dal.mysql.post;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.bbs.dal.dataobject.post.ForumPostDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.bbs.controller.admin.post.vo.*;

/**
 * 论坛帖子 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ForumPostMapper extends BaseMapperX<ForumPostDO> {

    default PageResult<ForumPostDO> selectPage(ForumPostPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ForumPostDO>()
                .likeIfPresent(ForumPostDO::getUserName, reqVO.getUserName())
                .eqIfPresent(ForumPostDO::getUid, reqVO.getUid())
                .eqIfPresent(ForumPostDO::getVoteId, reqVO.getVoteId())
                .eqIfPresent(ForumPostDO::getTopicId, reqVO.getTopicId())
                .eqIfPresent(ForumPostDO::getAllow, reqVO.getAllow())
                .eqIfPresent(ForumPostDO::getEssence, reqVO.getEssence())
                .eqIfPresent(ForumPostDO::getTop, reqVO.getTop())
                .eqIfPresent(ForumPostDO::getType, reqVO.getType())
                .eqIfPresent(ForumPostDO::getCommentCount, reqVO.getCommentCount())
                .eqIfPresent(ForumPostDO::getViewCount, reqVO.getViewCount())
                .eqIfPresent(ForumPostDO::getTitle, reqVO.getTitle())
                .eqIfPresent(ForumPostDO::getContent, reqVO.getContent())
                .eqIfPresent(ForumPostDO::getIp, reqVO.getIp())
                .eqIfPresent(ForumPostDO::getStaff, reqVO.getStaff())
                .eqIfPresent(ForumPostDO::getMedia, reqVO.getMedia())
                .eqIfPresent(ForumPostDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ForumPostDO::getSummary, reqVO.getSummary())
                .eqIfPresent(ForumPostDO::getSort, reqVO.getSort())
                .eqIfPresent(ForumPostDO::getRedEnvelopeId, reqVO.getRedEnvelopeId())
                .eqIfPresent(ForumPostDO::getMarkdown, reqVO.getMarkdown())
                .eqIfPresent(ForumPostDO::getMarkdownContent, reqVO.getMarkdownContent())
                .eqIfPresent(ForumPostDO::getWeight, reqVO.getWeight())
                .eqIfPresent(ForumPostDO::getAddress, reqVO.getAddress())
                .eqIfPresent(ForumPostDO::getLongitude, reqVO.getLongitude())
                .eqIfPresent(ForumPostDO::getLatitude, reqVO.getLatitude())
                .betweenIfPresent(ForumPostDO::getLastReplyTime, reqVO.getLastReplyTime())
                .betweenIfPresent(ForumPostDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(ForumPostDO::getFavoriteCount, reqVO.getFavoriteCount())
                .eqIfPresent(ForumPostDO::getDislike, reqVO.getDislike())
                .orderByDesc(ForumPostDO::getId));
    }

}