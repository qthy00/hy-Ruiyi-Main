package cn.iocoder.yudao.module.member.service.like;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bbs.api.comment.BbsCommentApi;
import cn.iocoder.yudao.module.cms.api.comment.CmsCommentApi;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikePageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikeSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.like.MemberLikeDO;
import cn.iocoder.yudao.module.member.dal.mysql.like.MemberLikeMapper;
import cn.iocoder.yudao.module.member.enums.like.MemberLikeVoteTypeEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.LIKE_NOT_EXISTS;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.UNSUPPORTED_DATATYPE;

/**
 * 用户点赞表 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class MemberLikeServiceImpl implements MemberLikeService {

    @Resource
    private MemberLikeMapper memberLikeMapper;

    @Resource
    private CmsContentApi cmsContentApi;

    @Resource
    private CmsCommentApi cmsCommentApi;

    @Resource
    private BbsCommentApi bbsCommentApi;

    @Override
    public Long createLike(LikeSaveReqVO createReqVO) {
        // 插入
        MemberLikeDO like = BeanUtils.toBean(createReqVO, MemberLikeDO.class);
        memberLikeMapper.insert(like);
        // 返回
        return like.getId();
    }


    @Override
    public void deleteLike(Long id) {
        // 校验存在
        validateLikeExists(id);
        // 删除
        memberLikeMapper.deleteById(id);
    }

    private void validateLikeExists(Long id) {
        if (memberLikeMapper.selectById(id) == null) {
            throw exception(LIKE_NOT_EXISTS);
        }
    }

    @Override
    public MemberLikeDO getLike(Long id) {
        return memberLikeMapper.selectById(id);
    }

    @Override
    public PageResult<MemberLikeDO> getLikePage(LikePageReqVO pageReqVO) {
        return memberLikeMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional
    public void deleteLikeByDataId(Long dataId, Integer type, Long loginUserId) {
        memberLikeMapper.deleteLikeByDataId(dataId, type, loginUserId);

    }

    @Override
    public Boolean getLikeStatus(Long dataId, Long type, Long loginUserId) {
        MemberLikeDO memberLikeDO = memberLikeMapper.selectOne(MemberLikeDO::getDataId, dataId, MemberLikeDO::getDataType, type, MemberLikeDO::getUserId, loginUserId);
        return memberLikeDO != null;
    }

    @Override
    public List<MemberLikeDO> getLikeStatusByUserId(List<Integer> type, Long userId) {
        return memberLikeMapper.selectListByUserId(type, userId);
    }

    @Override
    public List<MemberLikeDO> getMemberLikes(Long memberId, String dataType, Integer limit, Long offset) {
        return memberLikeMapper.selectList(new LambdaQueryWrapperX<MemberLikeDO>()
                .eq(MemberLikeDO::getUserId, memberId)
                .eq(MemberLikeDO::getDataType, dataType)
                .lt(IdUtils.validate(offset), MemberLikeDO::getId, offset)
                .orderByDesc(MemberLikeDO::getId)
                .last("limit " + limit)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleLikeOrDislike(String dataType, Long dataId, Integer voteType, Long memberId) {

        MemberLikeDO memberLikeDO = memberLikeMapper.selectOne(
                MemberLikeDO::getUserId, memberId,
                MemberLikeDO::getDataType, dataType,
                MemberLikeDO::getDataId, dataId);

        Integer oldVoteType = MemberLikeVoteTypeEnum.CANCEL.getCode();
        if(memberLikeDO != null){
            oldVoteType = memberLikeDO.getVoteType();
            if(!oldVoteType.equals(voteType)) {
                memberLikeDO.setVoteType(voteType).setUpdater(memberId.toString());
                memberLikeMapper.updateById(memberLikeDO);
            }
        }else{
            memberLikeDO = new MemberLikeDO()
                    .setDataType(dataType)
                    .setDataId(dataId)
                    .setUserId(memberId)
                    .setVoteType(voteType);
            memberLikeDO.setCreator(memberId.toString()).setUpdater("");
            memberLikeMapper.insert(memberLikeDO);
        }

        // 如果没有变化，直接返回
        if (oldVoteType.equals(voteType)) return;

        switch (dataType) {
            case "cms_comment":
                cmsCommentApi.updateCommentLikeCount(dataId, voteType, oldVoteType);
                break;
            case "cms_reply":
                cmsCommentApi.updateCommentReplyLikeCount(dataId, voteType, oldVoteType);
                break;
            case "cms_content":
                cmsContentApi.updateArticleLikeCount(dataId, voteType, oldVoteType);
                break;
            case "post_comment":
                bbsCommentApi.updateCommentLikeCount(dataId, voteType, oldVoteType);
                break;
            case "post_reply":
                bbsCommentApi.updateCommentReplyLikeCount(dataId, voteType, oldVoteType);
                break;
            case "product_review":
            case "post":
            case "answer":
                // TODO 待实现
                break;
            default:
                throw exception(UNSUPPORTED_DATATYPE ,dataType);
        }

    }

    @Override
    public List<MemberLikeDO> getLikeListByCurrentUser(Long userId, String dateType, List<Long> commentIds) {
        if(CollUtil.isEmpty(commentIds)) return new ArrayList<>();
        return memberLikeMapper.selectList(
                new LambdaQueryWrapperX<MemberLikeDO>()
                        .eq(MemberLikeDO::getUserId, userId)
                        .eq(MemberLikeDO::getDataType, dateType)
                        .in(MemberLikeDO::getDataId, commentIds)
        );
    }

    @Override
    public Map<Long, Integer> getUserLikeStatusMap(Long userId, String dataType, List<Long> dataIds) {
        List<MemberLikeDO> likeList = getLikeListByCurrentUser(userId, dataType, dataIds);
        if( likeList.isEmpty()) return Collections.emptyMap();
        return likeList.stream().collect(Collectors.toMap(MemberLikeDO::getDataId, MemberLikeDO::getVoteType));
    }

}