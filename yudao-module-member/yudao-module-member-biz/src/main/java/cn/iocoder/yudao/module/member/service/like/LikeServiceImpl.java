package cn.iocoder.yudao.module.member.service.like;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikePageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikeSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.like.LikeDO;
import cn.iocoder.yudao.module.member.dal.mysql.like.LikeMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.LIKE_NOT_EXISTS;

/**
 * 用户点赞表 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class LikeServiceImpl implements LikeService {

    @Resource
    private LikeMapper likeMapper;

    @Override
    public Long createLike(LikeSaveReqVO createReqVO) {
        // 插入
        LikeDO like = BeanUtils.toBean(createReqVO, LikeDO.class);
        likeMapper.insert(like);
        // 返回
        return like.getId();
    }

    @Override
    public void updateLike(LikeSaveReqVO updateReqVO) {
        // 校验存在
        validateLikeExists(updateReqVO.getId());
        // 更新
        LikeDO updateObj = BeanUtils.toBean(updateReqVO, LikeDO.class);
        likeMapper.updateById(updateObj);
    }

    @Override
    public void deleteLike(Long id) {
        // 校验存在
        validateLikeExists(id);
        // 删除
        likeMapper.deleteById(id);
    }

    private void validateLikeExists(Long id) {
        if (likeMapper.selectById(id) == null) {
            throw exception(LIKE_NOT_EXISTS);
        }
    }

    @Override
    public LikeDO getLike(Long id) {
        return likeMapper.selectById(id);
    }

    @Override
    public PageResult<LikeDO> getLikePage(LikePageReqVO pageReqVO) {
        return likeMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional
    public void deleteLikeByDataId(Long dataId, Integer type, Long loginUserId) {
        likeMapper.deleteLikeByDataId(dataId, type, loginUserId);

    }

    @Override
    public Boolean getLikeStatus(Long dataId, Long type, Long loginUserId) {
        LikeDO likeDO = likeMapper.selectOne(LikeDO::getDataId, dataId, LikeDO::getType, type, LikeDO::getUserId, loginUserId);
        return likeDO != null;
    }

    @Override
    public List<LikeDO> getLikeStatusByUserId(List<Integer> type, Long userId) {
        return likeMapper.selectListByUserId(type, userId);
    }

    @Override
    public List<LikeDO> getMemberLikes(Long memberId, String dataType, Integer limit, Long offset) {
        return likeMapper.selectList(new LambdaQueryWrapperX<LikeDO>()
                .eq(LikeDO::getUserId, memberId)
                .eq(LikeDO::getType, dataType)
                .lt(IdUtils.validate(offset), LikeDO::getId, offset)
                .orderByDesc(LikeDO::getId)
                .last("limit " + limit)
        );
    }

}