package cn.iocoder.yudao.module.cms.member.controller.app;

import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.CmsResourceSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.listener.event.AfterContentDeleteEvent;
import cn.iocoder.yudao.module.cms.listener.event.AfterContentSaveEvent;
import cn.iocoder.yudao.module.cms.listener.event.BeforeContentSaveEvent;
import cn.iocoder.yudao.module.cms.member.domain.dto.ArticleContributeDTO;
import cn.iocoder.yudao.module.cms.member.domain.vo.MemberContentVO;
import cn.iocoder.yudao.module.cms.member.properties.EnableContributeProperty;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.article.CmsArticleService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.content.impl.ArticleContent;
import cn.iocoder.yudao.module.cms.service.content.impl.ArticleContentType;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.CatalogUtils;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.PARAMS_NOT_EXISTS;
import static cn.iocoder.yudao.module.cms.utils.SortUtils.getDefaultSortValue;


@Tag(name = "用户APP - 会员个人中心")
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/account/contribute")
public class MemberContributeApiController {

	private final AdminUserApi adminUserApi;

	private final CmsContentService contentService;

	private final CmsSiteService siteService;

	private final CmsColumnService catalogService;

	private final CmsResourceService resourceService;

	private final CmsArticleService articleService;

	@Operation(summary = "删除投稿")
	@DeleteMapping
	public CommonResult<String> deleteContribute(@RequestParam("cid") Long contentId) {
		CmsContentDO xContent = this.contentService.dao().getById(contentId);
		if (xContent == null) {
			return success("内容不存在");
		}
		if (!ContentStatus.isDraft(xContent.getStatus())) {
			return error(1_030_404_001,"只能删除待审核的初稿");
		}
		Long userId = WebFrameworkUtils.getLoginUserId();
		if (!Objects.equals(xContent.getContributorId(), userId)) {
			return error(1_030_404_002,"内容ID错误");
		}

		IContentType contentType = ContentCoreUtils.getContentType(xContent.getContentType());
		IContent<?> content = contentType.loadContent(xContent);
		AdminUserRespDTO user = adminUserApi.getUser(userId);
		content.setOperator(user);
		content.delete();
		SpringUtil.publishEvent(new AfterContentDeleteEvent(this, content));
		return success("");
	}

	/**
	 * 投稿
	 */
	@Operation(summary = "新增投稿")
	@PostMapping
	public CommonResult<String> articleContribute(@RequestBody @Validated ArticleContributeDTO dto) {
		CmsColumnDO catalog = this.catalogService.getCatalog(dto.getCatalogId());
		if (catalog == null) {
			return error(1_030_404_003,"参数`catalogId`错误：" + dto.getCatalogId());
		}
		if (!EnableContributeProperty.getValue(catalog.getConfigProps())) {
			return error(1_030_404_004,"参数`catalogId`异常：" + dto.getCatalogId());
		}
		Long userId = WebFrameworkUtils.getLoginUserId();
		AdminUserRespDTO user = adminUserApi.getUser(userId);
		if (IdUtils.validate(dto.getContentId())) {
			CmsContentDO cmsContent = this.contentService.dao().getById(dto.getContentId());
			if (!userId.equals(cmsContent.getContributorId())) {
				return error(1_030_404_002,"内容ID错误");
			}
			if (!ContentStatus.isDraft(cmsContent.getStatus())) {
				return error(1_030_404_005,"只能编辑待审核的初稿文章");
			}
			cmsContent.setTitle(dto.getTitle());
			cmsContent.setSummary(dto.getSummary());
			if (StrUtils.isNotEmpty(dto.getLogo())) {
				cmsContent.setImages(List.of(dto.getLogo()));
			} else {
				cmsContent.setImages(List.of());
			}
			cmsContent.setTags(dto.getTags().toArray(String[]::new));
			// 重置发布状态
			cmsContent.setStatus(ContentStatus.DRAFT);
			if (!dto.getCatalogId().equals(cmsContent.getCatalogId())) {
				CmsColumnDO fromCatalog = this.catalogService.getCatalog(cmsContent.getCatalogId());
				CmsColumnDO toCatalog = this.catalogService.getCatalog(dto.getCatalogId());
				cmsContent.setCatalogId(toCatalog.getId());
				cmsContent.setCatalogAncestors(toCatalog.getParentList());
				cmsContent.setTopCatalog(CatalogUtils.getTopCatalog(toCatalog));
				cmsContent.setSortFlag(getDefaultSortValue());
				// 目标栏目内容数量+1
				this.catalogService.changeContentCount(toCatalog.getId(), 1);
				// 源栏目内容数量-1
				this.catalogService.changeContentCount(fromCatalog.getId(), -1);
			}
			CmsArticleDO articleDetail = this.articleService.dao().getById(cmsContent.getId());
			articleDetail.setContentHtml(dto.getContentHtml());

			ArticleContent content = new ArticleContent();
			content.setContentEntity(cmsContent);
			content.setExtendEntity(articleDetail);
			content.setOperator(user);
			SpringUtil.publishEvent(new BeforeContentSaveEvent(this, content, false));
			content.save();
			SpringUtil.publishEvent(new AfterContentSaveEvent(this, content, false));
		} else {
			CmsContentDO contentEntity = new CmsContentDO();
			contentEntity.setContentType(ArticleContentType.ID);
			contentEntity.setId(IdUtils.getSnowflakeId());
			contentEntity.setCatalogId(dto.getCatalogId());
			contentEntity.setTitle(dto.getTitle());
			contentEntity.setSummary(dto.getSummary());
			contentEntity.setSiteId(catalog.getSiteId());
			contentEntity.setLinkFlag(YesOrNo.NO);
			contentEntity.setIsLock(YesOrNo.NO);
			if (StrUtils.isNotEmpty(dto.getLogo())) {
				contentEntity.setImages(List.of(dto.getLogo()));
			} else {
				contentEntity.setImages(List.of());
			}
			if (StrUtils.isNotEmpty(dto.getTags())) {
				contentEntity.setTags(dto.getTags().toArray(String[]::new));
			}
			contentEntity.setContributorId(userId);

			CmsArticleDO extendEntity = new CmsArticleDO();
			extendEntity.setContentId(contentEntity.getId());
			extendEntity.setSiteId(contentEntity.getSiteId());
			extendEntity.setContentHtml(dto.getContentHtml());
			extendEntity.setDownloadRemoteImage(YesOrNo.NO);

			ArticleContent content = new ArticleContent();
			content.setContentEntity(contentEntity);
			content.setExtendEntity(extendEntity);
			if (content.hasExtendEntity() && StrUtils.isEmpty(extendEntity.getContentHtml())) {
				throw exception(PARAMS_NOT_EXISTS, "contentHtml");
			}
			content.setOperator(user);
			SpringUtil.publishEvent(new BeforeContentSaveEvent(this, content, true));
			content.add();
			SpringUtil.publishEvent(new AfterContentSaveEvent(this, content, true));
		}
		return success("");
	}

	@Operation(summary = "上传图片")
	@PostMapping("/upload_image")
	public CommonResult<?> uploadFile(@RequestParam("file") MultipartFile multipartFile,
						   @RequestParam("sid") Long siteId) throws Exception {
		if(multipartFile == null){
			throw exception(PARAMS_NOT_EXISTS, "file");
		}
		Long userId = WebFrameworkUtils.getLoginUserId();
		AdminUserRespDTO user = adminUserApi.getUser(userId);
		CmsSiteDO site = this.siteService.getSite(siteId);
		if (site == null) {
			return error(1_030_404_006,"Invalid parameter sid: "+ siteId);
		}
		CmsResourceSaveReqVO dto = CmsResourceSaveReqVO.builder().site(site).file(multipartFile).build();
		CmsResourceDO resource = this.resourceService.createResource(dto);
		return success(Map.of("url", resource.getPath(), "iurl", resource.getInternalUrl()));
	}

	/**
	 * 会员发表的内容数据
	 */
	@GetMapping("/{memberId}")
	@Operation(summary = "会员发表的内容数据")
	public CommonResult<PageResult<MemberContentVO>> getMemberContentList(@PathVariable Long memberId,
									 @RequestParam(required = false, defaultValue = "16") @Min(1) Integer limit,
									 @RequestParam(required = false, defaultValue = "1") @Min(0) Long offset) {
		LambdaQueryWrapper<CmsContentDO> q = new LambdaQueryWrapper<CmsContentDO>()
				.eq(CmsContentDO::getStatus, ContentStatus.PUBLISHED)
				.eq(CmsContentDO::getContributorId, memberId)
				.lt(offset > 0, CmsContentDO::getPublishDate, LocalDateTime.ofInstant(Instant.ofEpochMilli(offset), ZoneId.systemDefault()))
				.orderByDesc(CmsContentDO::getPublishDate);
		Page<CmsContentDO> page = contentService.dao().page(new Page<>(1, limit, false), q);
		List<MemberContentVO> list = page.getRecords().stream().map(MemberContentVO::newInstance).toList();
		return success(new PageResult<>(list, page.getTotal()));
	}

}

