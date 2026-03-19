package cn.iocoder.yudao.module.member.service.level.impl;

import cn.iocoder.yudao.module.member.service.level.IExpOperation;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 等级经验操作项：签到
 * @date 2025/3/22 11:59
 **/
@Component(IExpOperation.BEAN_PREFIX + SignInExpOperation.ID)
public class SignInExpOperation implements IExpOperation {
	
	public static final String ID = "SignIn";
	
	private static final String NAME = "签到";

	@Override
	public String getId() {
		return ID;
	}

	@Override
	public String getName() {
		return NAME;
	}
}
