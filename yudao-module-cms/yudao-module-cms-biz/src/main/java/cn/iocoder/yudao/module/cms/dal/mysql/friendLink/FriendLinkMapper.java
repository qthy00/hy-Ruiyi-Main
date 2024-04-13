package cn.iocoder.yudao.module.cms.dal.mysql.friendLink;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.friendLink.FriendLinkDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.friendLink.vo.*;

/**
 * 网站友链配置 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface FriendLinkMapper extends BaseMapperX<FriendLinkDO> {

    default PageResult<FriendLinkDO> selectPage(FriendLinkPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FriendLinkDO>()
                .likeIfPresent(FriendLinkDO::getName, reqVO.getName())
                .eqIfPresent(FriendLinkDO::getIntroduce, reqVO.getIntroduce())
                .betweenIfPresent(FriendLinkDO::getExpirationTime, reqVO.getExpirationTime())
                .eqIfPresent(FriendLinkDO::getStatus, reqVO.getStatus())
                .orderByDesc(FriendLinkDO::getId));
    }

}