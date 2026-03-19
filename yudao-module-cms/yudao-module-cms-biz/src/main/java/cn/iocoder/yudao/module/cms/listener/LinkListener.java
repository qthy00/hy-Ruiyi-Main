package cn.iocoder.yudao.module.cms.listener;

import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkGroupDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.mysql.link.CmsLinkGroupMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.link.CmsLinkMapper;
import cn.iocoder.yudao.module.cms.listener.event.BeforeSiteDeleteEvent;
import cn.iocoder.yudao.module.cms.service.link.CmsLinkGroupService;
import cn.iocoder.yudao.module.cms.service.link.CmsLinkService;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LinkListener {

	private final CmsLinkGroupMapper linkGroupMapper;

	private final CmsLinkMapper linkMapper;

	@EventListener
	public void beforeSiteDelete(BeforeSiteDeleteEvent event) {
		Long siteId = event.getSite().getId();
		int pageSize = 500;
		try {
			// 删除友链数据
			long total = this.linkMapper.selectCount(CmsLinkDO::getSiteId, siteId);
			for (long i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
						"正在删除友链数据：" + (i * pageSize) + "/" + total);
				this.linkMapper.delete(new LambdaQueryWrapper<CmsLinkDO>().eq(CmsLinkDO::getSiteId, siteId)
						.last("limit " + pageSize));
			}
			// 删除友链分组数据
			total = this.linkGroupMapper.selectCount(CmsLinkGroupDO::getSiteId, siteId);
			for (long i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
						"正在删除友链分组数据：" + (i * pageSize) + "/" + total);
				this.linkGroupMapper.delete(new LambdaQueryWrapper<CmsLinkGroupDO>()
						.eq(CmsLinkGroupDO::getSiteId, siteId).last("limit " + pageSize));
			}
		} catch (Exception e) {
			AsyncTaskManager.addErrMessage("删除友链数据错误：" + e.getMessage());
			log.error("Delete friend links failed on site[{}] delete.", siteId);
		}
	}
}
