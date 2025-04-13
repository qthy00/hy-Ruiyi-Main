package cn.iocoder.yudao.module.cms.service.userPreference;


import cn.hutool.extra.spring.SpringUtil;
import org.apache.commons.lang3.StringUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.preference.IUserPreference;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;


/**
 * @author Lilia
 * @Description 栏目树展开方式
 * @date 2025/4/12 05:57
 **/
@Component
@RequiredArgsConstructor
public class CatalogTreeExpandModePreference implements IUserPreference {
	
	public static final String ID = "CmsCatalogTreeExpandMode";

	private static final AdminUserApi adminUserApi = SpringUtil.getBean(AdminUserApi.class);

	@Override
	public String getId() {
		return ID;
	}

	@Override
	public String getName() {
		return "栏目树展开模式";
	}

	public static String getValue(Long userId) {
		AdminUserRespDTO user = adminUserApi.getUser(userId);
		return MapUtils.getString(user.getPreferences(), ID, StringUtils.EMPTY);
	}
}
