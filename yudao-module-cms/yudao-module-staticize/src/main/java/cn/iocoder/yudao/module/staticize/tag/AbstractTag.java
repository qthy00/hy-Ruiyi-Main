package cn.iocoder.yudao.module.staticize.tag;

import cn.hutool.core.map.CaseInsensitiveMap;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import freemarker.core.Environment;
import freemarker.template.*;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.staticize.enums.ErrorCodeConstants.*;

/**
 * @author Lilia
 * @Description 自定义标签会作为共享变量添加到Configuration中。非线程安全！！！
 * @date 2025/2/20 16:39
 **/
public abstract class AbstractTag implements ITag, TemplateDirectiveModel {

    /**
     * 执行标签逻辑，返回标签变量
     *
     * @param env 模板环境
     * @param attrs 标签属性
     * @return 标签变量
     * @throws TemplateException 模板异常
     * @throws IOException IO异常
     */
    public abstract Map<String, TemplateModel> execute0(Environment env, Map<String, String> attrs)
            throws Exception;


    /**
     * 执行标签逻辑，返回标签变量
     *
     * @param env template的运行环境
     * @param params 标签属性，即指令的参数
     * @param loopVars 循环变量，即‘;’号后面的变量，可以多个
     * @param body 指令标签中间的内容
     * @throws TemplateException 模板异常
     * @throws IOException IO异常
     */
    @Override
    public void execute(Environment env, Map params, TemplateModel[] loopVars, TemplateDirectiveBody body) throws TemplateException, IOException {
        // 校验标签属性
        Map<String, String> tagAttrs = this.validTagAttributes(env, params);

        // 执行标签逻辑
        this.onTagStart(env, tagAttrs, body);
        Map<String, TemplateModel> tagVariables = null;
        try {
            tagVariables = this.execute0(env, tagAttrs);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.onTagEnd(env, tagAttrs, body, tagVariables);
    }

    /**
     * execute0之前执行
     *
     * @param env 模板环境
     * @param tagAttrs 标签属性
     * @param body 标签内容
     * @throws TemplateException 模板异常
     */
    public void onTagStart(Environment env, Map<String, String> tagAttrs, TemplateDirectiveBody body)
            throws TemplateException {
    }

    /**
     * execute0之后执行
     *
     * @param env 模板环境
     * @param tagAttrs 标签属性
     * @param body 标签内容
     * @param tagVariables 标签变量
     * @throws TemplateException 模板异常
     * @throws IOException IO异常
     */
    public void onTagEnd(Environment env, Map<String, String> tagAttrs, TemplateDirectiveBody body,
                         Map<String, TemplateModel> tagVariables) throws TemplateException, IOException {
        if (body != null) {
             if (tagVariables != null) {
                // 保存冲突变量，render后恢复
                Map<String, TemplateModel> conflictVariables = FreeMarkerUtils.setVariables(env, tagVariables);
                body.render(env.getOut());
                tagVariables.forEach((k, v) -> env.setVariable(k, null));
                conflictVariables.forEach(env::setVariable);
            } else {
                body.render(env.getOut());
            }
        }
    }

    /**
     * 校验标签属性并返回处理过的标签属性
     *
     * @param env 模板环境
     * @param _attrs 标签属性
     * @throws TemplateException 模板异常
     */
    Map<String, String> validTagAttributes(Environment env, Map<String, TemplateModel> _attrs) throws TemplateException {
        CaseInsensitiveMap<String, String> map = null;
        List<TagAttr> tagAttrs = this.getTagAttrs();
        if (tagAttrs != null) {
            CaseInsensitiveMap<String, TemplateModel> attrs = new CaseInsensitiveMap<>();
            attrs.putAll(_attrs);
            map = new CaseInsensitiveMap<>();
            for (TagAttr tagAttr : tagAttrs) {
                String attrValue = FreeMarkerUtils.getStringFrom(attrs, tagAttr.getName());
                if (tagAttr.isMandatory() && StringUtils.isEmpty(attrValue)) {
                    throw exception(FREEMARKER_ERR_MISSING_ATTR, this.getTagName(), tagAttr.getName());
                }
                if (tagAttr.getDataType() == TagAttrDataType.INTEGER && StringUtils.isNotEmpty(attrValue)
                        && !NumberUtils.isCreatable(attrValue)) {
                    throw exception(FREEMARKER_ERR_INVALID_ATTR_TYPE, this.getTagName(), tagAttr.getName(),
                            tagAttr.getDataType(), attrValue);
                }
                if (tagAttr.getOptions() != null && StringUtils.isNotEmpty(attrValue)) {
                    String[] optionValues = tagAttr.getOptions().stream().map(TagAttrOption::lowerCaseValue).toArray(String[]::new);
                    if (!ArrayUtils.contains(optionValues, attrValue.toLowerCase())) {
                        throw exception(FREEMARKER_ERR_INVALID_ATTR_VALUE2, this.getTagName(), tagAttr.getName(), attrValue,
                                Arrays.toString(optionValues));
                    }
                }
                if (StringUtils.isEmpty(attrValue) && StringUtils.isNotEmpty(tagAttr.getDefaultValue())) {
                    attrValue = tagAttr.getDefaultValue();
                }
                map.put(tagAttr.getName(), attrValue);
            }
        }
        return map;
    }

    /**
     * 构造模板变量
     *
     * @param env 模板环境
     * @param o 变量值
     * @return 模板变量
     * @throws TemplateModelException 模板异常
     */
    public TemplateModel wrap(Environment env, Object o) throws TemplateModelException {
        return env.getObjectWrapper().wrap(o);
    }
}
