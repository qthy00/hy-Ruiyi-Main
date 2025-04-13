package cn.iocoder.yudao.module.system.service.user;

import cn.iocoder.yudao.module.system.preference.IUserPreference;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * @author Lilia
 * @Description 一键导航配置
 * @date 2025/4/12 05:59
 **/
@Component
@RequiredArgsConstructor
public class ShortcutUserPreference implements IUserPreference {
	
	public static final String ID = "CmsShortcut";
	
	@Override
	public String getId() {
		return ID;
	}

	@Override
	public String getName() {
		return "快捷导航";
	}

	@Override
	public boolean validate(Object config) {
		return Objects.nonNull(config) && config instanceof List;
	}
	
	@Override
	public Object getDefaultValue() {
		return List.of();
	}

	public static List<Long> getValue(Map<String, Object> preferences) {
		if (preferences != null) {
			Object value = preferences.get(ID);
			if (value instanceof List<?> menuIds) {
				return menuIds.stream().map(o -> Long.valueOf(o.toString())).toList();
			}
		}
		return List.of();
	}
}
