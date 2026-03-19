package cn.iocoder.yudao.module.cms.member.template.tag;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;

import cn.iocoder.yudao.module.member.dal.dataobject.follow.FollowDO;
import cn.iocoder.yudao.module.member.dal.dto.MemberCacheVO;
import cn.iocoder.yudao.module.member.service.follow.FollowService;
import cn.iocoder.yudao.module.member.service.stat.MemberStatDataService;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import cn.iocoder.yudao.module.staticize.tag.TagAttrOption;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CmsMemberFollowTag extends AbstractListTag {

	public final static String TAG_NAME = "cms_member_follow";

	public final static String NAME = "关注/粉丝列表标签";
	public final static String DESC = "获取关注/粉丝数据列表，内嵌`<#list DataList as member>${member.displayName}</#list>`遍历数据";
	public final static String ATTR_USAGE_UID = "会员ID";
	public final static String ATTR_USAGE_TYPE = "类型";
	public final static String ATTR_OPTION_TYPE_FOLLOW = "关注";
	public final static String ATTR_OPTION_TYPE_FOLLOWER = "粉丝";

	public final static String ATTR_UID = "uid";
	public final static String ATTR_TYPE = "type";

	private final MemberStatDataService memberStatDataService;

	private final FollowService memberFollowService;

	@Override
	public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex) throws TemplateException {
		long uid = MapUtils.getLongValue(attrs, ATTR_UID);
		String type = attrs.get(ATTR_TYPE);

		LambdaQueryWrapperX<FollowDO> wrapper = new LambdaQueryWrapperX<FollowDO>()
				.eq(MemberFollowTagType.isFollow(type), FollowDO::getMemberId, uid)
				.eq(MemberFollowTagType.isFollower(type), FollowDO::getMemberId, uid)
				.orderByDesc(FollowDO::getId);
		PageParam pageParam = new PageParam().setPageNo(pageIndex).setPageSize(size);

		PageResult<FollowDO> pageResult = this.memberFollowService.selectPageByQuery(pageParam, wrapper);


		if (pageResult.getList().isEmpty()) {
			return TagPageData.of(List.of(), pageResult.getTotal());
		}
		List<MemberCacheVO> list = pageResult.getList().stream().map(mf -> {
			if (MemberFollowTagType.isFollow(type)) {
				return this.memberStatDataService.getMemberCache(mf.getMemberId());
			} else {
				return this.memberStatDataService.getMemberCache(mf.getId());
			}
		}).toList();
		return TagPageData.of(list, pageResult.getTotal());
	}

	@Override
	public Class<MemberCacheVO> getDataClass() {
		return MemberCacheVO.class;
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


	@Override
	public List<TagAttr> getTagAttrs() {
		List<TagAttr> tagAttrs = super.getTagAttrs();
		tagAttrs.add(new TagAttr(ATTR_UID, false, TagAttrDataType.INTEGER, ATTR_USAGE_UID));
		tagAttrs.add(new TagAttr(ATTR_TYPE, true, TagAttrDataType.STRING, ATTR_USAGE_TYPE, MemberFollowTagType.toTagAttrOptions()));
		return tagAttrs;
	}

	private enum MemberFollowTagType {
		follow(ATTR_OPTION_TYPE_FOLLOW),
		follower(ATTR_OPTION_TYPE_FOLLOWER);

		private final String desc;

		MemberFollowTagType(String desc) {
			this.desc = desc;
		}

		public static boolean isFollow(String v) {
			return follow.name().equalsIgnoreCase(v);
		}

		public static boolean isFollower(String v) {
			return follower.name().equalsIgnoreCase(v);
		}

		static List<TagAttrOption> toTagAttrOptions() {
			return List.of(
					new TagAttrOption(follow.name(), follow.desc),
					new TagAttrOption(follower.name(), follower.desc)
			);
		}
	}
}
