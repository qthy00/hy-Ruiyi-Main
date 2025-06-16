package cn.iocoder.yudao.module.cms.member.template.tag;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.TagContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsQuestionAssignMapper;
import cn.iocoder.yudao.module.cms.member.CmsMemberConstants;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.member.dal.dataobject.favorite.FavoriteDO;
import cn.iocoder.yudao.module.member.service.favorite.FavoriteService;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;

import freemarker.core.Environment;
import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CmsFavoriteContentTag extends AbstractListTag {

	public final static String TAG_NAME = "cms_favorite_content";
	public final static String NAME = "收藏内容列表标签";
	public final static String DESC = "获取收藏内容数据列表，内嵌`<#list DataList as content>${content.title}</#list>`遍历数据";
	public final static String ATTR_USAGE_UID = "会员ID";

	final static String ATTR_UID = "uid";

	private final CmsContentService contentService;

	private final FavoriteService memberFavoritesService;

	private final CmsQuestionAssignMapper questionAssignMapper;
	
	@Override
	public List<TagAttr> getTagAttrs() {
		List<TagAttr> tagAttrs = super.getTagAttrs();
		tagAttrs.add(new TagAttr(ATTR_UID, false, TagAttrDataType.INTEGER, ATTR_USAGE_UID));
		return tagAttrs;
	}

	@Override
	public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex) throws TemplateException {
		long uid = MapUtils.getLongValue(attrs, ATTR_UID);

		LambdaQueryWrapperX<FavoriteDO> wrapper = new LambdaQueryWrapperX<FavoriteDO>()
				.eq(FavoriteDO::getUserId, uid)
				.eq(FavoriteDO::getType, CmsMemberConstants.MEMBER_FAVORITES_DATA_TYPE)
				.orderByDesc(FavoriteDO::getId);
		PageParam pageParam = new PageParam().setPageNo(pageIndex).setPageSize(size);

		PageResult<FavoriteDO> pageResult = this.memberFavoritesService.selectPageByQuery(pageParam, wrapper);
		if (pageResult.getList().isEmpty()) {
			return TagPageData.of(List.of(), pageResult.getTotal());
		}

		List<Long> contentIds = pageResult.getList().stream().map(FavoriteDO::getDataId).toList();
		List<CmsContentDO> contents = this.contentService.dao().listByIds(contentIds);

		List<CmsQuestionAssignDO> assignDOS = questionAssignMapper.selectList(CmsQuestionAssignDO::getInfoId, contentIds);
		Map<Long, List<Long>> contentToCatalogMap = assignDOS.stream()
				.collect(Collectors.groupingBy(
						CmsQuestionAssignDO::getInfoId,
						Collectors.mapping(CmsQuestionAssignDO::getCategoryId, Collectors.toList())
				));

		TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
		List<TagContentVO> list = contents.stream().map(c -> {
			Long catalogId = contentToCatalogMap.get(c.getId()) != null ? contentToCatalogMap.get(c.getId()).getFirst() : null;
			TagContentVO dto = TagContentVO.newInstance(c, context.getPublishPipeCode(), context.isPreview());
			dto.setLink(this.contentService.getContentLink(c, 1, context.getPublishPipeCode(), context.isPreview(), catalogId));
			return dto;
		}).toList();
		return TagPageData.of(list, pageResult.getTotal());
	}

	@Override
	public Class<TagContentVO> getDataClass() {
		return TagContentVO.class;
	}

	@Override
	public String getTagName() {
		return TAG_NAME;
	}

	@Override
	public String getName() {
		return NAME;
	}
	
	@Override
	public String getDescription() {
		return DESC;
	}
}
