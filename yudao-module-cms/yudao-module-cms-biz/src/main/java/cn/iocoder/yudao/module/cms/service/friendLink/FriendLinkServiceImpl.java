package cn.iocoder.yudao.module.cms.service.friendLink;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.friendLink.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.friendLink.FriendLinkDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.friendLink.FriendLinkMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 网站友链配置 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class FriendLinkServiceImpl implements FriendLinkService {

    @Resource
    private FriendLinkMapper friendLinkMapper;

    @Override
    public Long createFriendLink(FriendLinkSaveReqVO createReqVO) {
        // 插入
        FriendLinkDO friendLink = BeanUtils.toBean(createReqVO, FriendLinkDO.class);
        friendLinkMapper.insert(friendLink);
        // 返回
        return friendLink.getId();
    }

    @Override
    public void updateFriendLink(FriendLinkSaveReqVO updateReqVO) {
        // 校验存在
        validateFriendLinkExists(updateReqVO.getId());
        // 更新
        FriendLinkDO updateObj = BeanUtils.toBean(updateReqVO, FriendLinkDO.class);
        friendLinkMapper.updateById(updateObj);
    }

    @Override
    public void deleteFriendLink(Long id) {
        // 校验存在
        validateFriendLinkExists(id);
        // 删除
        friendLinkMapper.deleteById(id);
    }

    private void validateFriendLinkExists(Long id) {
        if (friendLinkMapper.selectById(id) == null) {
            throw exception(FRIEND_LINK_NOT_EXISTS);
        }
    }

    @Override
    public FriendLinkDO getFriendLink(Long id) {
        return friendLinkMapper.selectById(id);
    }

    @Override
    public PageResult<FriendLinkDO> getFriendLinkPage(FriendLinkPageReqVO pageReqVO) {
        return friendLinkMapper.selectPage(pageReqVO);
    }

}