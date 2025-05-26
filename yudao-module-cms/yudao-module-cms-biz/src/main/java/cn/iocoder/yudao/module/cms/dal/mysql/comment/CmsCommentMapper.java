package cn.iocoder.yudao.module.cms.dal.mysql.comment;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;

/**
 * CMS回复 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsCommentMapper extends BaseMapperX<CmsCommentDO> {

    default PageResult<CmsCommentDO> selectPage(CommentPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsCommentDO>()
                .eqIfPresent(CmsCommentDO::getUid, reqVO.getUid())
                .eqIfPresent(CmsCommentDO::getPostId, reqVO.getPostId())
                .eqIfPresent(CmsCommentDO::getStaff, reqVO.getStaff())
                .eqIfPresent(CmsCommentDO::getMedia, reqVO.getMedia())
                .eqIfPresent(CmsCommentDO::getContent, reqVO.getContent())
                .eqIfPresent(CmsCommentDO::getSort, reqVO.getSort())
                .eqIfPresent(CmsCommentDO::getIp, reqVO.getIp())
                .eqIfPresent(CmsCommentDO::getLikeCount, reqVO.getLikeCount())
                .eqIfPresent(CmsCommentDO::getDislikeCount, reqVO.getDislikeCount())
                .eqIfPresent(CmsCommentDO::getReplyCount, reqVO.getReplyCount())
                .eqIfPresent(CmsCommentDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(CmsCommentDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsCommentDO::getId));
    }

}