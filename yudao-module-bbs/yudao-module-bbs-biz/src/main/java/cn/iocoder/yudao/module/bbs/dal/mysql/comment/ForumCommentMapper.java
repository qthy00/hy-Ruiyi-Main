package cn.iocoder.yudao.module.bbs.dal.mysql.comment;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.bbs.dal.dataobject.comment.ForumCommentDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.bbs.controller.admin.comment.vo.*;

/**
 * 论坛评论 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ForumCommentMapper extends BaseMapperX<ForumCommentDO> {

    default PageResult<ForumCommentDO> selectPage(ForumCommentPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ForumCommentDO>()
                .eqIfPresent(ForumCommentDO::getUid, reqVO.getUid())
                .eqIfPresent(ForumCommentDO::getPostId, reqVO.getPostId())
                .eqIfPresent(ForumCommentDO::getStaff, reqVO.getStaff())
                .eqIfPresent(ForumCommentDO::getContent, reqVO.getContent())
                .eqIfPresent(ForumCommentDO::getSort, reqVO.getSort())
                .eqIfPresent(ForumCommentDO::getIp, reqVO.getIp())
                .eqIfPresent(ForumCommentDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ForumCommentDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ForumCommentDO::getId));
    }

}