package cn.iocoder.yudao.module.cms.dal.mysql.comment;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentReplyDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;

/**
 * 论坛回复 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsCommentReplyMapper extends BaseMapperX<CmsCommentReplyDO> {

    default PageResult<CmsCommentReplyDO> selectPage(CommentReplyPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsCommentReplyDO>()
                .eqIfPresent(CmsCommentReplyDO::getPid, reqVO.getPid())
                .eqIfPresent(CmsCommentReplyDO::getUid, reqVO.getUid())
                .eqIfPresent(CmsCommentReplyDO::getToUid, reqVO.getToUid())
                .eqIfPresent(CmsCommentReplyDO::getCommentId, reqVO.getCommentId())
                .eqIfPresent(CmsCommentReplyDO::getStaff, reqVO.getStaff())
                .eqIfPresent(CmsCommentReplyDO::getMedia, reqVO.getMedia())
                .eqIfPresent(CmsCommentReplyDO::getContent, reqVO.getContent())
                .eqIfPresent(CmsCommentReplyDO::getSort, reqVO.getSort())
                .eqIfPresent(CmsCommentReplyDO::getIp, reqVO.getIp())
                .eqIfPresent(CmsCommentReplyDO::getLikeCount, reqVO.getLikeCount())
                .eqIfPresent(CmsCommentReplyDO::getDislikeCount, reqVO.getDislikeCount())
                .eqIfPresent(CmsCommentReplyDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(CmsCommentReplyDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsCommentReplyDO::getId));
    }

}