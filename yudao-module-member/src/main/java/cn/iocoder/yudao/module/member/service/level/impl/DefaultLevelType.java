package cn.iocoder.yudao.module.member.service.level.impl;

import cn.iocoder.yudao.module.member.service.level.ILevelType;
import org.springframework.stereotype.Component;

@Component(ILevelType.BEAN_PREFIX + DefaultLevelType.ID)
public class DefaultLevelType implements ILevelType {

	public static final String ID = "Default";
	
	private static final String NAME = "默认等级类型";
	
	@Override
	public String getId() {
		return ID;
	}

	@Override
	public String getName() {
		return NAME;
	}
}
