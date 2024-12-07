package cn.iocoder.yudao.module.bbs.dal.mysql.reply;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.bbs.dal.dataobject.reply.ReplyDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.bbs.controller.admin.reply.vo.*;

/**
 * 论坛回复 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ReplyMapper extends BaseMapperX<ReplyDO> {

    default PageResult<ReplyDO> selectPage(ReplyPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ReplyDO>()
                .eqIfPresent(ReplyDO::getPid, reqVO.getPid())
                .eqIfPresent(ReplyDO::getUid, reqVO.getUid())
                .eqIfPresent(ReplyDO::getToUid, reqVO.getToUid())
                .eqIfPresent(ReplyDO::getCommentId, reqVO.getCommentId())
                .eqIfPresent(ReplyDO::getStaff, reqVO.getStaff())
                .eqIfPresent(ReplyDO::getContent, reqVO.getContent())
                .eqIfPresent(ReplyDO::getSort, reqVO.getSort())
                .eqIfPresent(ReplyDO::getIp, reqVO.getIp())
                .eqIfPresent(ReplyDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ReplyDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ReplyDO::getId));
    }

}