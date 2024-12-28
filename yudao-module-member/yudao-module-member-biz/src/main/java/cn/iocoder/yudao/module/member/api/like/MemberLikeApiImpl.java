package cn.iocoder.yudao.module.member.api.like;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.api.like.dto.MemberLikeDTO;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikeSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.like.LikeDO;
import cn.iocoder.yudao.module.member.service.like.LikeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-19 17:43
 **/
@Service
@Validated
public class MemberLikeApiImpl implements MemberLikeApi {
    @Resource
    private LikeService likeService;

    @Override
    public void addLike(Long dataId, Integer type) {
        LikeSaveReqVO reqVO = new LikeSaveReqVO()
                .setUserId(getLoginUserId())
                .setDataId(dataId);
        if(type != null){
            reqVO.setType(type);
        }
        likeService.createLike(reqVO);
    }

    @Override
    public void removeLike(Long dataId, Integer type) {
        if(type == null){
            type = 0;
        }
        likeService.deleteLikeByDataId(dataId, type, getLoginUserId());
    }

    @Override
    public List<MemberLikeDTO> getLikeStatus(List<Integer> type, Long userId) {
        List<LikeDO> likes = likeService.getLikeStatusByUserId(type, userId);
        return BeanUtils.toBean(likes, MemberLikeDTO.class);
    }
}
