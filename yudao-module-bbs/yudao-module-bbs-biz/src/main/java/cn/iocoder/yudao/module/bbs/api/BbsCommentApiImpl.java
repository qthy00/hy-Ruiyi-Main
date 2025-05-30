package cn.iocoder.yudao.module.bbs.api;


import cn.iocoder.yudao.module.bbs.api.comment.BbsCommentApi;
import cn.iocoder.yudao.module.bbs.service.comment.ForumCommentService;
import cn.iocoder.yudao.module.bbs.service.reply.ForumReplyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 08:28
 **/
@Service
@RequiredArgsConstructor
public class BbsCommentApiImpl implements BbsCommentApi {


    private final ForumCommentService bbsCommentService;
    private final ForumReplyService bbsReplyService;




    @Override
    public void updateCommentLikeCount(Long dataId, Integer voteType, Integer oldVoteType) {
        bbsCommentService.updateLikeCount(dataId, voteType, oldVoteType);


    }

    @Override
    public void updateCommentReplyLikeCount(Long dataId, Integer voteType, Integer oldVoteType) {
        bbsReplyService.updateLikeCount(dataId, voteType, oldVoteType);
    }


}
