package cn.iocoder.yudao.module.cms.service.comment;



import cn.iocoder.yudao.module.member.service.level.IExpOperation;
import org.springframework.stereotype.Component;


/**
 * @author Lilia
 * @Description 等级经验操作项：评论点赞
 * @date 2025/3/22 16:00
 **/
@Component(IExpOperation.BEAN_PREFIX + CommentLikeExpOperation.ID)
public class CommentLikeExpOperation implements IExpOperation {
	
	public static final String ID = "CommentLike";
	
	private static final String NAME = "评论点赞";

	@Override
	public String getId() {
		return ID;
	}

	@Override
	public String getName() {
		return NAME;
	}
}
