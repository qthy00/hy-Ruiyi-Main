package cn.iocoder.yudao.module.member.service.follow;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.follow.vo.FollowPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.follow.vo.FollowSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.favorite.FavoriteDO;
import cn.iocoder.yudao.module.member.dal.dataobject.follow.FollowDO;
import cn.iocoder.yudao.module.member.dal.mysql.follow.FollowMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.FOLLOW_NOT_EXISTS;

/**
 * 用户关注表 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class FollowServiceImpl implements FollowService {

    @Resource
    private FollowMapper followMapper;

    @Override
    public Long createFollow(FollowSaveReqVO createReqVO) {
        // 插入
        FollowDO follow = BeanUtils.toBean(createReqVO, FollowDO.class);
        followMapper.insert(follow);
        // 返回
        return follow.getId();
    }

    @Override
    public void updateFollow(FollowSaveReqVO updateReqVO) {
        // 校验存在
        validateFollowExists(updateReqVO.getId());
        // 更新
        FollowDO updateObj = BeanUtils.toBean(updateReqVO, FollowDO.class);
        followMapper.updateById(updateObj);
    }

    @Override
    public void deleteFollow(Long id) {
        // 校验存在
        validateFollowExists(id);
        // 删除
        followMapper.deleteById(id);
    }

    private void validateFollowExists(Long id) {
        if (followMapper.selectById(id) == null) {
            throw exception(FOLLOW_NOT_EXISTS);
        }
    }

    @Override
    public FollowDO getFollow(Long id) {
        return followMapper.selectById(id);
    }

    @Override
    public PageResult<FollowDO> getFollowPage(FollowPageReqVO pageReqVO) {
        return followMapper.selectPage(pageReqVO);
    }

    @Override
    public Map<String, List<?>> getFollowByUerId(Long userId) {
        List<FollowDO> follows = followMapper.selectListByUerId(userId);
        Map<String, List<?>> map = new HashMap<>();
        List<Long> topicIds = new ArrayList<>();
        List<Long> userIds = new ArrayList<>();
        for (FollowDO follow : follows) {
            if(follow.getType().equals(0)){
                userIds.add(follow.getMemberId());
            }else{
                topicIds.add(follow.getTopicId());
            }
        }
        map.put("topic",topicIds);
        map.put("user",userIds);

        return map;
    }

    @Override
    public PageResult<FollowDO> selectPageByQuery(PageParam pageParam, LambdaQueryWrapperX<FollowDO> wrapper) {
        return followMapper.selectPage(pageParam, wrapper);
    }

}