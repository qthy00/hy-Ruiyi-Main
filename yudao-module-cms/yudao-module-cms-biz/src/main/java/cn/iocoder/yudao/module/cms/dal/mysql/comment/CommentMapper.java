package cn.iocoder.yudao.module.cms.dal.mysql.comment;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CommentDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;

/**
 * CMS回复 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CommentMapper extends BaseMapperX<CommentDO> {

    default PageResult<CommentDO> selectPage(CommentPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CommentDO>()
                .eqIfPresent(CommentDO::getUid, reqVO.getUid())
                .eqIfPresent(CommentDO::getParentId, reqVO.getCommentId())
                .eqIfPresent(CommentDO::getSourceType, reqVO.getSourceType())
                .eqIfPresent(CommentDO::getSourceId, reqVO.getSourceId())
                .eqIfPresent(CommentDO::getAuditStatus, reqVO.getAuditStatus())
                .orderByDesc(CommentDO::getId));
    }

}