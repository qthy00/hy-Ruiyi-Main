package cn.iocoder.yudao.module.cms.dal.mysql.comment;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;

/**
 * 用户评论 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface CmsCommentMapper extends BaseMapperX<CmsCommentDO> {

    default PageResult<CmsCommentDO> selectPage(CmsCommentPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsCommentDO>()
                .eqIfPresent(CmsCommentDO::getUserId, reqVO.getUserId())
                .likeIfPresent(CmsCommentDO::getUserNickname, reqVO.getUserNickname())
                .eqIfPresent(CmsCommentDO::getAnonymous, reqVO.getAnonymous())
                .eqIfPresent(CmsCommentDO::getVisible, reqVO.getVisible())
                .likeIfPresent(CmsCommentDO::getContent, reqVO.getContent())
                .betweenIfPresent(CmsCommentDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(CmsCommentDO::getWebId, reqVO.getWebId())
                .orderByDesc(CmsCommentDO::getId));
    }

}