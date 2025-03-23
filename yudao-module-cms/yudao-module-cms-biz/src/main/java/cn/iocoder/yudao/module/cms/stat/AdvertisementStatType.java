package cn.iocoder.yudao.module.cms.stat;

import cn.iocoder.yudao.module.stat.core.IStatType;
import cn.iocoder.yudao.module.stat.core.StatMenu;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AdvertisementStatType implements IStatType {

	private final static List<StatMenu> STAT_MENU = List.of(new StatMenu("CmsAdv", "", "广告数据统计", 2),
			new StatMenu("CmsAdStat", "CmsAdv", "广告综合统计", 1),
			new StatMenu("CmsAdClickLog", "CmsAdv", "广告点击日志", 2),
			new StatMenu("CmsAdViewLog", "CmsAdv", "广告展现日志", 3));

	@Override
	public List<StatMenu> getStatMenus() {
		return STAT_MENU;
	}
}
