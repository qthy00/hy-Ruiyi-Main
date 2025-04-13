package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.MetaModel;
import cn.iocoder.yudao.module.cms.service.model.IMetaControlType;
import cn.iocoder.yudao.module.cms.service.model.IModelDataService;
import cn.iocoder.yudao.module.cms.service.model.impl.CmsExtendMetaModelType;
import cn.iocoder.yudao.module.staticize.StaticizeConstants;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import cn.iocoder.yudao.module.staticize.tag.TagAttrOption;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import freemarker.template.TemplateModel;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.INVALID_ATTR_VALUE;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 12:29
 **/
@Component
@RequiredArgsConstructor
public class CmsModelDataTag extends AbstractTag {

    public final static String TAG_NAME = "cms_model_data";
    public final static String NAME = "扩展模型数据标签";
    public final static String DESC = "获取扩展模型数据，标签内部通过`${Data.xxx}`获取数据展示";
    public final static String ATTR_USAGE_MODEL_ID = "模型ID";
    public final static String ATTR_USAGE_DATA_TYPE = "数据类型";
    public final static String ATTR_USAGE_DATA_ID = "数据ID";
    public final static String ATTR_OPTION_DATA_TYPE_SITE = "站点";
    public final static String ATTR_OPTION_DATA_TYPE_CATALOG = "栏目";
    public final static String ATTR_OPTION_DATA_TYPE_CONTENT = "内容";

    public final static String ATTR_MODEL_ID = "modelId";
    public final static String ATTR_DATA_TYPE = "dataType";
    public final static String ATTR_DATA_ID = "dataId";

    private final IModelDataService modelDataService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = new ArrayList<>();
        tagAttrs.add(new TagAttr(ATTR_MODEL_ID, true, TagAttrDataType.INTEGER, ATTR_USAGE_MODEL_ID));
        tagAttrs.add(new TagAttr(ATTR_DATA_TYPE, true, TagAttrDataType.STRING, ATTR_USAGE_DATA_TYPE, XModelDataTagType.toTagAttrOptions()));
        tagAttrs.add(new TagAttr(ATTR_DATA_ID, true, TagAttrDataType.STRING, ATTR_USAGE_DATA_ID));
        return tagAttrs;
    }

    @Override
    public Map<String, TemplateModel> execute0(Environment env, Map<String, String> attrs)
            throws TemplateException {
        long modelId = MapUtils.getLongValue(attrs, ATTR_MODEL_ID);
        if (!IdUtils.validate(modelId)) {
            throw exception(INVALID_ATTR_VALUE, getTagName(), ATTR_MODEL_ID, String.valueOf(modelId));
        }
        String dataType = MapUtils.getString(attrs, ATTR_DATA_TYPE);
        String dataId = MapUtils.getString(attrs, ATTR_DATA_ID);
        Map<String, Object> modelData = this.modelDataService.getModelDataByPkValue(modelId,
                Map.of(
                        CmsExtendMetaModelType.FIELD_MODEL_ID.getCode(), modelId,
                        CmsExtendMetaModelType.FIELD_DATA_TYPE.getCode(), dataType,
                        CmsExtendMetaModelType.FIELD_DATA_ID.getCode(), dataId
                ));

        //MetaModel model = this.modelService.getMetaModel(modelId);
        //modelData.entrySet().forEach(entry -> {
        //    model.getFields().stream().filter(field -> field.getCode().equals(entry.getKey()))
        //            .findFirst().ifPresent(field -> {
        //                IMetaControlType controlType = controlTypeMap.get(IMetaControlType.BEAN_PREFIX + field.getControlType());
        //                if (controlType != null) {
        //                    Object v = controlType.stringAsValue(ConvertUtils.toStr(entry.getValue()));
        //                    entry.setValue(v);
        //                }
        //            });
        //});

        return Map.of(StaticizeConstants.TemplateVariable_Data, this.wrap(env, modelData));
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

    private enum XModelDataTagType {
        // 所有站点
        site(ATTR_OPTION_DATA_TYPE_SITE),
        // 当前站点
        catalog(ATTR_OPTION_DATA_TYPE_CATALOG),
        // 子站点
        content(ATTR_OPTION_DATA_TYPE_CONTENT);

        private final String desc;

        XModelDataTagType(String desc) {
            this.desc = desc;
        }

        static List<TagAttrOption> toTagAttrOptions() {
            return List.of(
                    new TagAttrOption(site.name(), site.desc),
                    new TagAttrOption(catalog.name(), catalog.desc),
                    new TagAttrOption(content.name(), content.desc)
            );
        }
    }
}
