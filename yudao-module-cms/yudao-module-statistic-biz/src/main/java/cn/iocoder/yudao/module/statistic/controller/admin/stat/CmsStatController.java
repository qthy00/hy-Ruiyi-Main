package cn.iocoder.yudao.module.statistic.controller.admin.stat;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentPageReqVO;
import cn.iocoder.yudao.module.cms.dal.SortOrder;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.statistic.controller.admin.stat.vo.ContentDynamicStatDataVO;
import cn.iocoder.yudao.module.statistic.controller.admin.stat.vo.ContentStatByCatalogVO;
import cn.iocoder.yudao.module.statistic.dal.dataobject.catalogContentStat.CmsCatalogContentStatDO;
import cn.iocoder.yudao.module.statistic.dal.dataobject.siteVisitLog.CmsSiteVisitLogDO;
import cn.iocoder.yudao.module.statistic.dal.dataobject.userContentStat.CmsUserContentStatDO;
import cn.iocoder.yudao.module.statistic.dal.mysql.catalogContentStat.CmsCatalogContentStatMapper;
import cn.iocoder.yudao.module.statistic.dal.mysql.siteVisitLog.CmsSiteVisitLogMapper;
import cn.iocoder.yudao.module.statistic.dal.mysql.userContentStat.CmsUserContentStatMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description 统计数据
 * @date 2025/3/22 03:01
 **/
@Tag(name = "管理后台 - 统计数据")
@RestController
@RequiredArgsConstructor
@RequestMapping("/cms/stat")
@Validated
public class CmsStatController {

	private final CmsColumnService catalogService;

	private final CmsContentService contentService;

	private final CmsSiteVisitLogMapper siteVisitLogMapper;

	private final CmsCatalogContentStatMapper contentStatByCatalogMapper;

	private final CmsUserContentStatMapper contentStatByUserMapper;

	@GetMapping
	@Operation(summary = "获得站点浏览日志列表")
	@PreAuthorize("@ss.hasPermission('statistic:stat:query')")
	public CommonResult<PageResult<CmsSiteVisitLogDO>> getSiteVisitLogList(PageParam pageParam) {
		Long siteId = ServletUtils.getCurrentSite();
		LambdaQueryWrapper<CmsSiteVisitLogDO> wrapper = new LambdaQueryWrapper<CmsSiteVisitLogDO>()
				.eq(CmsSiteVisitLogDO::getSiteId, siteId)
				.orderByDesc(CmsSiteVisitLogDO::getEvtTime);
		PageResult<CmsSiteVisitLogDO> page = siteVisitLogMapper.selectPage(pageParam, wrapper);
		return success(page);
	}

	@GetMapping("/contentDynamicData")
	@Operation(summary = "内容动态统计数据")
	@PreAuthorize("@ss.hasPermission('statistic:stat:query')")
	public CommonResult<PageResult<ContentDynamicStatDataVO>> getContentDynamicData(@Valid CmsContentPageReqVO pageReqVO) {
		Long siteId = ServletUtils.getCurrentSite();

		LambdaQueryWrapperX<CmsContentDO> wrapper = new LambdaQueryWrapperX<CmsContentDO>()
				.eq(CmsContentDO::getSiteId, siteId)
				.likeIfPresent(CmsContentDO::getTitle, pageReqVO.getTitle());

		List<SortOrder> orders = SortOrder.build(pageReqVO.getSorts());
		if (orders != null && !orders.isEmpty()) {
			for (SortOrder order : orders) {
				SFunction<CmsContentDO, ?> func = CmsContentDO.getSFunction(order.getColumn());
				wrapper.orderBy(true, order.getDirection() == Sort.Direction.ASC, func);
			}
		} else {
			wrapper.orderByDesc(CmsContentDO::getViewCount);
		}
		PageParam param = new PageParam().setPageNo(pageReqVO.getPageNo()).setPageSize(pageReqVO.getPageSize());
		PageResult<CmsContentDO> page = contentService.getContentPageByQuery(param, wrapper);
		List<ContentDynamicStatDataVO> list = page.getList().stream().map(ContentDynamicStatDataVO::newInstance).toList();
		return success(new PageResult<>(list, page.getTotal()));
	}

	@GetMapping("/contentStatByCatalog")
	@Operation(summary = "栏目内容统计数据")
	@PreAuthorize("@ss.hasPermission('statistic:stat:query')")
	public CommonResult<List<ContentStatByCatalogVO>> getContentStatByCatalog() {
		Long siteId = ServletUtils.getCurrentSite();
		List<CmsCatalogContentStatDO> stats = this.contentStatByCatalogMapper.selectList(CmsCatalogContentStatDO::getSiteId, siteId);
		Map<Long, CmsCatalogContentStatDO> dataMap = stats
				.stream()
				.collect(Collectors.toMap(CmsCatalogContentStatDO::getCatalogId, stat -> stat));
		List<CmsColumnDO> catalogs = this.catalogService.selectListBySiteId(siteId);
		List<ContentStatByCatalogVO> list = catalogs.stream().map(catalog ->
					ContentStatByCatalogVO.newInstance(catalog, dataMap.get(catalog.getId()))
				).toList();
		return success(list);
	}

	@GetMapping("/contentStatByUser")
	@Operation(summary = "用户内容统计数据")
	@PreAuthorize("@ss.hasPermission('statistic:stat:query')")
	public CommonResult<List<CmsUserContentStatDO>> getContentStatByUser() {
		Long siteId = ServletUtils.getCurrentSite();
		List<CmsUserContentStatDO> list = contentStatByUserMapper.selectList(CmsUserContentStatDO::getSiteId, siteId);
		return success(list);
	}
}
