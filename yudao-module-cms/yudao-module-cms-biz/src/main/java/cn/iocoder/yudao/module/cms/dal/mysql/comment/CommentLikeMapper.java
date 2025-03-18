package cn.iocoder.yudao.module.cms.dal.mysql.comment;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CommentLikeDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;

/**
 * CMS回复点赞 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CommentLikeMapper extends BaseMapperX<CommentLikeDO> {

    default PageResult<CommentLikeDO> selectPage(CommentLikePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CommentLikeDO>()
                .eqIfPresent(CommentLikeDO::getCommentId, reqVO.getCommentId())
                .eqIfPresent(CommentLikeDO::getUid, reqVO.getUid())
                .orderByDesc(CommentLikeDO::getId));
    }

}