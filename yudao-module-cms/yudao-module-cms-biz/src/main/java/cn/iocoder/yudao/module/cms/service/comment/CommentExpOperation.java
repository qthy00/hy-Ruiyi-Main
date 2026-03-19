package cn.iocoder.yudao.module.cms.service.comment;



import cn.iocoder.yudao.module.member.service.level.IExpOperation;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 等级经验操作项：评论
 * @date 2025/3/22 15:59
 **/
@Component(IExpOperation.BEAN_PREFIX + CommentExpOperation.ID)
public class CommentExpOperation implements IExpOperation {
	
	public static final String ID = "Comment";
	
	private static final String NAME = "评论";

	@Override
	public String getId() {
		return ID;
	}

	@Override
	public String getName() {
		return NAME;
	}
}
