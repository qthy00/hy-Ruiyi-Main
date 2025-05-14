package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.utils.SafeConditionParser;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelFieldDO;
import cn.iocoder.yudao.module.cms.dal.mysql.model.CmsModelFieldMapper;
import cn.iocoder.yudao.module.cms.service.model.CmsModelService;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.INVALID_ATTR_VALUE;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.MODEL_FIELD_NOT_EXISTS;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 12:33
 **/
@Component
@RequiredArgsConstructor
public class CmsModelFieldTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_model_field";
    public final static String NAME = "扩展模型字段列表标签";
    public final static String DESC = "获取模型字段列表数据，内嵌`<#list DataList as field>${field.name}</#list>`遍历数据，可内嵌于`<@cms_xmodel_data>`使用`${Data[field.fieldName]}`获取字段数据";
    public final static String ATTR_USAGE_MODEL_ID = "模型ID";

    public final static String ATTR_MODEL_ID = "modelId";

    private final CmsModelService modelService;

    private final CmsModelFieldMapper modelFieldMapper;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = super.getTagAttrs();
        tagAttrs.add(new TagAttr(ATTR_MODEL_ID, true, TagAttrDataType.INTEGER, ATTR_USAGE_MODEL_ID));
        return tagAttrs;
    }

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex) throws TemplateException {
        long modelId = MapUtils.getLongValue(attrs, ATTR_MODEL_ID);
        if (!IdUtils.validate(modelId)) {
            throw exception(INVALID_ATTR_VALUE, getTagName(), ATTR_MODEL_ID, String.valueOf(modelId));
        }
        CmsModelDO model = this.modelService.getModel(modelId);
        if (model == null) {
            throw exception(MODEL_FIELD_NOT_EXISTS);
        }

        LambdaQueryWrapper<CmsModelFieldDO> q = new LambdaQueryWrapper<>();
        q.eq(CmsModelFieldDO::getModelId, modelId);
        String condition = MapUtils.getString(attrs, TagAttr.AttrName_Condition);
        q.apply(SafeConditionParser.isSafe(condition), condition);
        Page<CmsModelFieldDO> pageResult = this.modelFieldMapper.selectPage(new Page<>(pageIndex, size, page), q);
        return TagPageData.of(pageResult.getRecords(), pageResult.getTotal());
    }

    @Override
    public Class<CmsModelFieldDO> getDataClass() {
        return CmsModelFieldDO.class;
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
