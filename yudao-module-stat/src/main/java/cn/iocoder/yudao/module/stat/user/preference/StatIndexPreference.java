package cn.iocoder.yudao.module.stat.user.preference;


import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.system.preference.IUserPreference;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 统计默认打开菜单配置
 * @date 2025/3/22 03:34
 **/
@Component
@RequiredArgsConstructor
public class StatIndexPreference implements IUserPreference {
	
	public static final String ID = "CmsStatIndex";
	
	static final String DEFAULT_VALUE = "BdSiteTrendOverview";
	
	@Override
	public String getId() {
		return ID;
	}

	@Override
	public String getName() {
		return "统计默认菜单";
	}

	@Override
	public boolean validate(Object config) {
		return Objects.nonNull(config);
	}
	
	@Override
	public String getDefaultValue() {
		return DEFAULT_VALUE;
	}

	public static String getValue(Map<String, Object> preferences) {
		String value = MapUtils.getString(preferences, ID);
		if (StrUtils.isNotEmpty(value)) {
			return value;
		}
		return DEFAULT_VALUE;
	}
}
