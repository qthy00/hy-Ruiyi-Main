package cn.iocoder.yudao.module.cms.api;

import cn.iocoder.yudao.module.cms.api.comment.CmsCommentApi;
import cn.iocoder.yudao.module.cms.service.comment.CmsCommentReplyService;
import cn.iocoder.yudao.module.cms.service.comment.CmsCommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 08:28
 **/
@Service
@RequiredArgsConstructor
public class CmsCommentApiImpl implements CmsCommentApi {


    private final CmsCommentService cmsCommentService;
    private final CmsCommentReplyService cmsCommentReplyService;




    @Override
    public void updateCommentLikeCount(Long dataId, Integer voteType, Integer oldVoteType) {
        cmsCommentService.updateLikeCount(dataId, voteType, oldVoteType);


    }

    @Override
    public void updateCommentReplyLikeCount(Long dataId, Integer voteType, Integer oldVoteType) {
        cmsCommentReplyService.updateLikeCount(dataId, voteType, oldVoteType);
    }


}
