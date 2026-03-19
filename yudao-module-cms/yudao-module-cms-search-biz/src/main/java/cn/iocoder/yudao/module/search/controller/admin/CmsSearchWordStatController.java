package cn.iocoder.yudao.module.search.controller.admin;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.search.constant.CmsSearchConstant;
import cn.iocoder.yudao.module.search.controller.admin.word.vo.SearchWordPageReqVO;
import cn.iocoder.yudao.module.search.controller.admin.word.vo.SearchWordRespVO;
import cn.iocoder.yudao.module.search.controller.admin.word.vo.SearchWordSaveReqVO;
import cn.iocoder.yudao.module.search.dal.dataobject.word.SearchWordDO;
import cn.iocoder.yudao.module.search.service.word.SearchWordService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 全文检索搜索词")
@RequiredArgsConstructor
@RestController
@Validated
@RequestMapping("/cms/search/word")
public class CmsSearchWordStatController {


	private final SearchWordService wordService;
	
	@GetMapping
	@Operation(summary = "搜索词列表")
	@PreAuthorize("@ss.hasPermission('cms:search-word:query')")
	public CommonResult<PageResult<SearchWordRespVO>> getPageList(@Valid SearchWordPageReqVO reqVO) {

		Long siteId = ServletUtils.getCurrentSite();
		PageParam pageParam = new PageParam()
				.setPageNo(reqVO.getPageNo())
				.setPageSize(reqVO.getPageSize());
		LambdaQueryWrapper<SearchWordDO> wrapper = new LambdaQueryWrapperX<SearchWordDO>()
				.eq(SearchWordDO::getSource, CmsSearchConstant.generateSearchSource(siteId))
				.likeIfPresent(SearchWordDO::getWord, reqVO.getWord())
				.orderByDesc(SearchWordDO::getTopFlag, SearchWordDO::getSearchTotal);
		PageResult<SearchWordDO> pageResult = wordService.getWordPageByQuery(pageParam, wrapper);

		return success(BeanUtils.toBean(pageResult, SearchWordRespVO.class));
	}

	@PostMapping
	@Operation(summary = "新增搜索词")
	@PreAuthorize("@ss.hasPermission('cms:search-word:create')")
	public CommonResult<Long> createWord(@Valid @RequestBody SearchWordSaveReqVO createReqVO) {
		Long siteId = ServletUtils.getCurrentSite();
		createReqVO.setSource(CmsSearchConstant.generateSearchSource(siteId));
		return success(wordService.createWord(createReqVO));
	}
}