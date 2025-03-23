/*
 * Copyright 2022-2024 兮玥(190785909@qq.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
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
 * 栏目树展开方式
 *
 * @author 兮玥
 * @email 190785909@qq.com
 */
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
