package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.datasource.utils.SafeConditionParser;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;

import cn.iocoder.yudao.module.cms.service.words.CmsTagWordService;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import cn.iocoder.yudao.module.staticize.tag.TagAttrOption;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import freemarker.core.Environment;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentAttribute;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.MISSION_TAG_CATALOG;

/**
 * @author Lilia
 * @Description 内容列表标签
 * @date 2025/3/3 10:09
 **/
@Component
@RequiredArgsConstructor
public class CmsContentTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_content";
    public final static String NAME = "内容列表标签";
    public final static String DESC = "获取内容数据列表，内嵌`<#list DataList as content>${content.name}</#list>`遍历数据";

    public final static String ATTR_USAGE_CATALOG_ID = "栏目ID";
    public final static String ATTR_USAGE_CATALOG_ALIAS = "栏目别名";

    public final static String ATTR_USAGE_LEVEL = "数据获取范围，值为`Root`时忽略属性`catalogId`、`catalogAlias`";
    public final static String ATTR_OPTION_LEVEL_ROOT = "所有栏目";
    public final static String ATTR_OPTION_LEVEL_CURRENT = "当前栏目";
    public final static String ATTR_OPTION_LEVEL_CHILD = "子栏目";
    public final static String ATTR_OPTION_LEVEL_CURRENT_AND_CHILD = "当前栏目及子栏目";

    public final static String ATTR_USAGE_CONTENT_TYPE = "数据内容类型";
    public final static String ATTR_OPTION_CONTENT_ARTICLE = "文章";
    public final static String ATTR_OPTION_CONTENT_APPLICATION = "应用";
    public final static String ATTR_OPTION_CONTENT_QUESTION = "题目";
    public final static String ATTR_OPTION_CONTENT_IMAGE = "图片";
    public final static String ATTR_OPTION_CONTENT_VIDEO = "视频";
    public final static String ATTR_OPTION_CONTENT_AUDIO = "音频";

    public final static String ATTR_USAGE_SORT = "排序方式";
    public final static String ATTR_OPTION_SORT_RECENT = "发布时间降序";
    public final static String ATTR_OPTION_SORT_VIEWS = "浏览量降序";
    public final static String ATTR_OPTION_SORT_DEFAULT = "排序字段降序（默认）";

    public final static String ATTR_USAGE_HAS_ATTRIBUTE = "包含内容属性，多个属性英文逗号分隔";
    public final static String ATTR_USAGE_NO_ATTRIBUTE = "不包含内容属性，多个属性英文逗号分隔";

    public final static String ATTR_USAGE_STATUS = "状态，'-1'表示不限制状态";
    public final static String ATTR_OPTION_STATUS_ALL = "不限状态";
    public final static String ATTR_OPTION_STATUS_DRAFT = "初稿";
    public final static String ATTR_OPTION_STATUS_TO_PUBLISH = "待发布";
    public final static String ATTR_OPTION_STATUS_PUBLISHED = "已发布";
    public final static String ATTR_OPTION_STATUS_OFFLINE = "已下线";
    public final static String ATTR_OPTION_STATUS_EDITED = "重新编辑";

    public final static String ATTR_USAGE_TOP_FLAG = "是否允许置顶";
    public final static String ATTR_USAGE_TAGS = "标签编码";

    public final static String ATTR_CATALOG_ID = "catalogId";
    public final static String ATTR_CATALOG_ALIAS = "catalogAlias";
    public final static String ATTR_LEVEL = "level";
    public final static String ATTR_CONTENT_TYPE = "contentType";
    public final static String ATTR_SORT = "sort";
    public final static String ATTR_HAS_ATTRIBUTE = "hasAttr";
    public final static String ATTR_NO_ATTRIBUTE = "noAttr";
    public final static String ATTR_STATUS = "status";
    public final static String ATTR_TOP_FLAG = "top";
    public final static String ATTR_TAGS = "tags";


    private final CmsContentService contentService;

    private final CmsColumnService catalogService;

    private final CmsTagWordService tagService;




    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_CATALOG_ID, false, TagAttrDataType.INTEGER, ATTR_USAGE_CATALOG_ID));
        tagAttrs.add(new TagAttr(ATTR_CATALOG_ALIAS, false, TagAttrDataType.STRING, ATTR_USAGE_CATALOG_ALIAS));
        tagAttrs.add(new TagAttr(ATTR_LEVEL, false, TagAttrDataType.STRING, ATTR_USAGE_LEVEL,
                LevelTagAttr.toTagAttrOptions(), LevelTagAttr.Current.name()));
        tagAttrs.add(new TagAttr(ATTR_CONTENT_TYPE, false, TagAttrDataType.STRING, ATTR_USAGE_CONTENT_TYPE,
                ContentTypeTagAttr.toTagAttrOptions()));
        tagAttrs.add(new TagAttr(ATTR_SORT, false, TagAttrDataType.STRING, ATTR_USAGE_SORT,
                SortTagAttr.toTagAttrOptions(), SortTagAttr.Default.name()));
        tagAttrs.add(new TagAttr(ATTR_HAS_ATTRIBUTE, false, TagAttrDataType.STRING, ATTR_USAGE_HAS_ATTRIBUTE));
        tagAttrs.add(new TagAttr(ATTR_NO_ATTRIBUTE, false, TagAttrDataType.STRING, ATTR_USAGE_NO_ATTRIBUTE));
        tagAttrs.add(new TagAttr(ATTR_STATUS, false, TagAttrDataType.STRING, ATTR_USAGE_STATUS,
                StatusTagAttr.toTagAttrOptions(), StatusTagAttr.Published.value));
        tagAttrs.add(new TagAttr(ATTR_TOP_FLAG, false, TagAttrDataType.BOOLEAN, ATTR_USAGE_TOP_FLAG,
                Boolean.TRUE.toString()));
        tagAttrs.add(new TagAttr(ATTR_TAGS, false, TagAttrDataType.STRING, ATTR_USAGE_TAGS));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex)
            throws Exception {
        CmsColumnDO catalog = null;
        long catalogId = MapUtils.getLongValue(attrs, ATTR_CATALOG_ID);
        if (IdUtils.validate(catalogId)) {
            catalog = this.catalogService.getCatalog(catalogId);
        }

        long siteId = TemplateUtils.evalSiteId(env);
        String alias = MapUtils.getString(attrs, ATTR_CATALOG_ALIAS);
        if (Objects.isNull(catalog) && StringUtils.isNotEmpty(alias)) {
            catalog = this.catalogService.getCatalogByAlias(siteId, alias);
        }

        String level = MapUtils.getString(attrs, ATTR_LEVEL);
        if (!LevelTagAttr.isRoot(level) && Objects.isNull(catalog)) {
            throw exception(MISSION_TAG_CATALOG, getTagName(), catalogId, alias);
        }
        String condition = MapUtils.getString(attrs, TagAttr.AttrName_Condition);

        String status = MapUtils.getString(attrs, ATTR_STATUS, ContentStatus.PUBLISHED);

        MPJLambdaWrapper<CmsContentDO> q= new MPJLambdaWrapper<CmsContentDO>()
                .eq(CmsContentDO::getSiteId, siteId)
                .eq(!"-1".equals(status), CmsContentDO::getStatus, status);


        if (Objects.nonNull(catalog)) {
            q.leftJoin(CmsContentAssignDO.class, CmsContentAssignDO::getInfoId, CmsContentDO::getId);

            catalogId = catalog.getId();

            if (LevelTagAttr.isCurrent(level)) {
                q.eq(CmsContentAssignDO::getCategoryId, catalog.getId());
            } else if (LevelTagAttr.isChild(level) || LevelTagAttr.isCurrentAndChild(level)) {
                Set<Long> catalogIds = new HashSet<>();

                if (!catalog.getIsLast()) {
                    List<CmsColumnDO> subCatalogs = catalogService.selectListByQuery(new LambdaQueryWrapper<CmsColumnDO>()
                            .like(CmsColumnDO::getParentList, catalogId)
                            .eq(CmsColumnDO::getVisibleFlag, YesOrNo.YES)
                            .eq(CmsColumnDO::getIsLast, YesOrNo.YES));

                    catalogIds.addAll(subCatalogs.stream()
                            .map(CmsColumnDO::getId)
                            .collect(Collectors.toSet()));
                }

                if (LevelTagAttr.isCurrentAndChild(level)) {
                    catalogIds.add(catalogId);
                }

                if (!catalogIds.isEmpty()) {
                    q.in(CmsContentAssignDO::getCategoryId, catalogIds);
                }
            }
        }


        String contentType = MapUtils.getString(attrs, ATTR_CONTENT_TYPE);
        if (StringUtils.isNotEmpty(contentType)) {
            q.eq(CmsContentDO::getContentType, contentType);
        }

        String hasAttribute = MapUtils.getString(attrs, ATTR_HAS_ATTRIBUTE);
        if (StringUtils.isNotEmpty(hasAttribute)) {
            int attrTotal = ContentAttribute.convertInt(hasAttribute.split(","));
            q.apply(attrTotal > 0, "attributes&{0}={1}", attrTotal, attrTotal);
        }
        String noAttribute = MapUtils.getString(attrs, ATTR_NO_ATTRIBUTE);
        if (StringUtils.isNotEmpty(noAttribute)) {
            String[] contentAttrs = noAttribute.split(",");
            int attrTotal = ContentAttribute.convertInt(contentAttrs);
            for (String attr : contentAttrs) {
                int bit = ContentAttribute.bit(attr);
                q.apply(bit > 0, "attributes&{0}<>{1}", attrTotal, bit);
            }
        }

        String attrsTags = MapUtils.getString(attrs, ATTR_TAGS);
        if (StringUtils.isNotEmpty(attrsTags)) {
            List<String> tagList = Arrays.stream(attrsTags.split(","))
                    .map(String::trim)
                    .filter(StringUtils::isNotEmpty)
                    .distinct()
                    .toList();

            if(CollUtil.isNotEmpty(tagList)){
                Set<Long> tagIds = tagService.getTagIds(tagList);
                if(CollUtil.isNotEmpty(tagIds)){
                    q.and(wrapper -> {
                        for (Long tagId : tagIds) {
                            wrapper.or().apply("FIND_IN_SET({0}, tags)", tagId.toString());
//                            wrapper.or().like(CmsContentDO::getTags, tagId.toString());
                        }
                    });
                }
            }
        }

        q.apply(SafeConditionParser.isSafe(condition), condition);

        String sortType = MapUtils.getString(attrs, ATTR_SORT);
        q.orderByDesc(MapUtils.getBooleanValue(attrs, ATTR_TOP_FLAG, true), CmsContentDO::getTopFlag);
        if (SortTagAttr.isRecent(sortType)) {
            q.orderByDesc(CmsContentDO::getPublishDate);
        } else if(SortTagAttr.isViews(sortType)) {
            q.orderByDesc(CmsContentDO::getViewCount);
        } else {
            q.orderByDesc(CmsContentDO::getSortFlag);
        }

        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        PageParam pageParam = new PageParam().setPageNo(pageIndex).setPageSize(size);
        PageResult<CmsContentDO> pageResult = this.contentService.getContentPageByQuery(pageParam, q);
        List<CmsContentRespVO> list = new ArrayList<>();
        long finalCatalogId = catalogId;
        pageResult.getList().forEach(c -> {
            CmsContentRespVO dto = CmsContentRespVO.newInstance(c, context.getPublishPipeCode(), context.isPreview());
            dto.setLink(this.contentService.getContentLink(c, 1, context.getPublishPipeCode(), context.isPreview(), finalCatalogId));
            list.add(dto);
        });
        return TagPageData.of(list, pageResult.getTotal());
    }

    @Override
    public Class<CmsContentRespVO> getDataClass() {
        return CmsContentRespVO.class;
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

    public enum LevelTagAttr {
        Root(ATTR_OPTION_LEVEL_ROOT),
        Current(ATTR_OPTION_LEVEL_CURRENT),
        Child(ATTR_OPTION_LEVEL_CHILD),
        CurrentAndChild(ATTR_OPTION_LEVEL_CURRENT_AND_CHILD);

        private final String desc;

        LevelTagAttr(String desc){
            this.desc = desc;
        }

        public static List<TagAttrOption> toTagAttrOptions() {
            return List.of(
                    new TagAttrOption(Root.name(), Root.desc),
                    new TagAttrOption(Current.name(), Current.desc),
                    new TagAttrOption(Child.name(), Child.desc),
                    new TagAttrOption(CurrentAndChild.name(), CurrentAndChild.desc)
            );
        }

        public static boolean isCurrent(String v) {
            return Current.name().equalsIgnoreCase(v);
        }

        public static boolean isCurrentAndChild(String v) {
            return CurrentAndChild.name().equalsIgnoreCase(v);
        }

        public static boolean isChild(String v) {
            return Child.name().equalsIgnoreCase(v);
        }

        public static boolean isRoot(String v) {
            return Root.name().equalsIgnoreCase(v);
        }
    }

    public enum SortTagAttr {
        Recent(ATTR_OPTION_SORT_RECENT),
        Views(ATTR_OPTION_SORT_VIEWS),
        Default(ATTR_OPTION_SORT_DEFAULT);

        private final String desc;

        SortTagAttr(String desc){
            this.desc = desc;
        }

        public static List<TagAttrOption> toTagAttrOptions() {
            return List.of(
                    new TagAttrOption(Recent.name(), Recent.desc),
                    new TagAttrOption(Views.name(), Views.desc),
                    new TagAttrOption(Default.name(), Default.desc)
            );
        }

        public static boolean isRecent(String v) {
            return Recent.name().equalsIgnoreCase(v);
        }

        public static boolean isViews(String v) {
            return Views.name().equalsIgnoreCase(v);
        }
    }

    public enum ContentTypeTagAttr {
        Article(ATTR_OPTION_CONTENT_ARTICLE),
        Application(ATTR_OPTION_CONTENT_APPLICATION),
        Question(ATTR_OPTION_CONTENT_QUESTION),
        Image(ATTR_OPTION_CONTENT_IMAGE),
        Video(ATTR_OPTION_CONTENT_VIDEO),
        Audio(ATTR_OPTION_CONTENT_AUDIO);

        private final String desc;

        ContentTypeTagAttr(String desc){
            this.desc = desc;
        }

        public static List<TagAttrOption> toTagAttrOptions() {
            return List.of(
                    new TagAttrOption(Article.name(), Article.desc),
                    new TagAttrOption(Application.name(), Application.desc),
                    new TagAttrOption(Question.name(), Question.desc),
                    new TagAttrOption(Image.name(), Image.desc),
                    new TagAttrOption(Video.name(), Video.desc),
                    new TagAttrOption(Audio.name(), Audio.desc)
            );
        }

        public static boolean isArticle(String v) {
            return Article.name().equalsIgnoreCase(v);
        }

        public static boolean isApplication(String v) {
            return Application.name().equalsIgnoreCase(v);
        }

        public static boolean isQuestion(String v) {
            return Question.name().equalsIgnoreCase(v);
        }

        public static boolean isImage(String v) {
            return Image.name().equalsIgnoreCase(v);
        }

        public static boolean isVideo(String v) {
            return Video.name().equalsIgnoreCase(v);
        }

        public static boolean isAudio(String v) {
            return Audio.name().equalsIgnoreCase(v);
        }
    }

    public enum StatusTagAttr {

        ALL(ATTR_OPTION_STATUS_ALL, "-1"),
        Draft(ATTR_OPTION_STATUS_DRAFT, ContentStatus.DRAFT),
        ToPublish(ATTR_OPTION_STATUS_TO_PUBLISH, ContentStatus.TO_PUBLISHED),
        Published(ATTR_OPTION_STATUS_PUBLISHED, ContentStatus.PUBLISHED),
        Offline(ATTR_OPTION_STATUS_OFFLINE, ContentStatus.OFFLINE),
        Edited(ATTR_OPTION_STATUS_EDITED, ContentStatus.EDITING);

        private final String desc;

        private final String value;

        StatusTagAttr(String desc, String value){
            this.desc = desc;
            this.value = value;
        }

        public static List<TagAttrOption> toTagAttrOptions() {
            return List.of(
                    new TagAttrOption(ALL.value, ALL.desc),
                    new TagAttrOption(Draft.value, Draft.desc),
                    new TagAttrOption(ToPublish.value, ToPublish.desc),
                    new TagAttrOption(Published.value, Published.desc),
                    new TagAttrOption(Offline.value, Offline.desc),
                    new TagAttrOption(Edited.value, Edited.desc)
            );
        }

        public static boolean isDraft(String v) {
            return ContentStatus.DRAFT.equalsIgnoreCase(v);
        }

        public static boolean isToPublish(String v) {
            return ContentStatus.TO_PUBLISHED.equalsIgnoreCase(v);
        }

        public static boolean isPublished(String v) {
            return ContentStatus.PUBLISHED.equalsIgnoreCase(v);
        }

        public static boolean isOffline(String v) {
            return ContentStatus.OFFLINE.equalsIgnoreCase(v);
        }

        public static boolean isEdited(String v) {
            return ContentStatus.EDITING.equalsIgnoreCase(v);
        }
    }
}
