package cn.iocoder.yudao.module.search.controller.admin;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.search.constant.CmsSearchConstant;
import cn.iocoder.yudao.module.search.controller.admin.log.vo.SearchLogPageReqVO;
import cn.iocoder.yudao.module.search.controller.admin.log.vo.SearchLogRespVO;
import cn.iocoder.yudao.module.search.dal.dataobject.log.SearchLogDO;
import cn.iocoder.yudao.module.search.service.log.SearchLogService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 全文检索操作日志")
@RequiredArgsConstructor
@RestController
@Validated
@RequestMapping("/cms/search/log")
public class CmsSearchLogController {

	private final SearchLogService searchLogService;

	@GetMapping
	@Operation(summary = "全文检索操作日志分页列表")
	@PreAuthorize("@ss.hasPermission('cms:search:query')")
	public CommonResult<PageResult<SearchLogRespVO>> getPageList(@Valid SearchLogPageReqVO reqVO) {
		Long siteId = ServletUtils.getCurrentSite();
		PageParam pageParam = new PageParam()
				.setPageNo(reqVO.getPageNo())
				.setPageSize(reqVO.getPageSize());
		LambdaQueryWrapper<SearchLogDO> wrapper = new LambdaQueryWrapperX<SearchLogDO>()
				.eq(SearchLogDO::getSource, CmsSearchConstant.generateSearchSource(siteId))
				.likeIfPresent(SearchLogDO::getWord, reqVO.getWord())
				.orderByDesc(SearchLogDO::getId);
		PageResult<SearchLogDO> pageResult = searchLogService.getLogPageByQuery(pageParam, wrapper);
		return success(BeanUtils.toBean(pageResult, SearchLogRespVO.class));
	}
}