package cn.iocoder.yudao.module.cms.member.controller.app;


import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentDynamicDataVO;
import cn.iocoder.yudao.module.cms.member.domain.vo.ContentDynamicDataWithContributorVO;
import cn.iocoder.yudao.module.cms.member.domain.vo.ContributorVO;
import cn.iocoder.yudao.module.cms.service.ContentDynamicDataService;
import cn.iocoder.yudao.module.member.dal.dto.MemberCacheVO;
import cn.iocoder.yudao.module.member.fixed.MemberResourcePrefix;
import cn.iocoder.yudao.module.member.service.stat.MemberStatDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Stream;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;


@Tag(name = "用户APP - 会员收藏内容API接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("/cms/contentex")
public class ContentExApiController {

	private final MemberStatDataService memberStatDataService;

	private final ContentDynamicDataService contentDynamicDataService;

	/**
	 * 内容动态数据扩展，评论数、点赞数、收藏数、浏览数 + 作者信息
	 *
	 * @param contentIdsStr
	 * @return
	 */
	@GetMapping("/data")
	@Operation(summary = "内容动态数据扩展")
	@Parameter(name = "ids", description = "内容ID", required = true)
	public CommonResult<List<ContentDynamicDataWithContributorVO>> getContentDynamicData(@RequestParam("ids") String contentIdsStr) {
		if (StrUtils.isEmpty(contentIdsStr)) {
			return success(List.of());
		}
		List<String> contentIds = Stream.of(contentIdsStr.split(",")).toList();
		if (contentIds.isEmpty()) {
			return success(List.of());
		}
		List<ContentDynamicDataVO> list = this.contentDynamicDataService.getContentDynamicDataList(contentIds);
		List<ContentDynamicDataWithContributorVO> values = list.stream().map(data -> {
			ContentDynamicDataWithContributorVO vo = new ContentDynamicDataWithContributorVO(data);
			if (IdUtils.validate(vo.getContributorId())) {
				MemberCacheVO memberCache = this.memberStatDataService.getMemberCache(vo.getContributorId());
				ContributorVO contributor = new ContributorVO();
				contributor.setUid(memberCache.getMemberId());
				contributor.setDisplayName(memberCache.getDisplayName());
				contributor.setAvatar(memberCache.getAvatar());
				if (StrUtils.isNotEmpty(contributor.getAvatar())) {
					contributor.setAvatarSrc(MemberResourcePrefix.getValue() + memberCache.getAvatar());
				}
				contributor.setSlogan(memberCache.getSlogan());
				contributor.setStat(memberCache.getStat());
				vo.setContributor(contributor);
			}
			return vo;
		}).toList();
		return success(values);
	}
}
