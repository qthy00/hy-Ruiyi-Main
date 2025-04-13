package cn.iocoder.yudao.module.cms.service.userPreference;

import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import cn.iocoder.yudao.module.system.preference.IUserPreference;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

/**
 * 是否默认显示内容副标题
 */
@Component
@RequiredArgsConstructor
public class ShowContentSubTitlePreference implements IUserPreference {
	
	public static final String ID = "CmsShowContentSubTitle";

	private static final AdminUserApi adminUserApi = SpringUtil.getBean(AdminUserApi.class);

	@Override
	public String getId() {
		return ID;
	}

	@Override
	public String getName() {
		return "默认显示内容副标题";
	}
	
	@Override
	public boolean validate(Object config) {
		return YesOrNo.YES.equals(config) || YesOrNo.NO.equals(config);
	}
	
	@Override
	public Object getDefaultValue() {
		return YesOrNo.NO;
	}

	public static boolean getValue(Long userId) {
		AdminUserRespDTO user = adminUserApi.getUser(userId);
		String value = MapUtils.getString(user.getPreferences(), ID, "N");
		return YesOrNo.isYes(Boolean.valueOf(value));
	}
}
