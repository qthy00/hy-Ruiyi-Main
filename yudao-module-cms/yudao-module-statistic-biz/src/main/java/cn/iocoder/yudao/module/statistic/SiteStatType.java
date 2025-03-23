
package cn.iocoder.yudao.module.statistic;


import cn.iocoder.yudao.module.stat.core.IStatType;
import cn.iocoder.yudao.module.stat.core.StatMenu;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SiteStatType implements IStatType {

	private final static List<StatMenu> STAT_MENU = List.of(
			new StatMenu("CmsSiteStat", "", "网站访问统计", 1),
			new StatMenu("BdSiteTrendOverview", "CmsSiteStat", "网站概况", 1),
			new StatMenu("BdSiteTimeTrend", "CmsSiteStat", "趋势分析", 2),
			new StatMenu("BdSiteVisitSource", "CmsSiteStat", "访问来源", 3),
			new StatMenu("BdSiteEngineSource", "CmsSiteStat", "搜索引擎来源", 4),
			new StatMenu("BdSiteSearchWordSource", "CmsSiteStat", "搜索词来源", 5),
			new StatMenu("CmsContentStat", "", "内容统计", 2),
			new StatMenu("ContentDynamicStat", "CmsContentStat", "内容动态数据统计", 1),
			new StatMenu("ContentStatByCatalog", "CmsContentStat", "栏目发布统计", 2),
			new StatMenu("ContentStatByUser", "CmsContentStat", "用户发布统计", 3)
		);

	@Override
	public List<StatMenu> getStatMenus() {
		return STAT_MENU;
	}
}
