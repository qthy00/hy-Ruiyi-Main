package cn.iocoder.yudao.module.cms.service.dynamicPage;

import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description 动态页面类型
 * @date 2025/2/20 23:57
 **/
public interface CmsDynamicPageTypeService {
    String BEAN_PREFIX = "DynamicPageType_";

    RequestArg REQUEST_ARG_SITE_ID = new RequestArg("sid", "站点ID", RequestArgType.Parameter, true);
    RequestArg REQUEST_ARG_PUBLISH_PIPE_CODE = new RequestArg("pp", "发布通道编码", RequestArgType.Parameter, true);
    RequestArg REQUEST_ARG_PREVIEW = new RequestArg("preview", "是否预览模式", RequestArgType.Parameter, false, "false");

    /**
     * 类型
     */
    String getType();

    /**
     * 名称
     */
    String getName();

    /**
     * 描述
     * @return
     */
    default String getDesc() {
        return StringUtils.EMPTY;
    }

    /**
     * 访问路径
     */
    String getRequestPath();

    /**
     * 模板发布通道配置属性KEY
     */
    String getPublishPipeKey();

    /**
     * 请求参数
     */
    default List<RequestArg> getRequestArgs() {
        return List.of();
    }

    /**
     * 校验请求参数
     *
     * @param parameters
     */
    default void validate(Map<String, String> parameters) {

    }

    /**
     * 模板初始化数据
     *
     * @param parameters
     * @param templateContext
     */
    default void initTemplateData(Map<String, String> parameters, TemplateContext templateContext) {

    }

    @Getter
    @Setter
    class RequestArg {
        private String name;
        private String desc;
        private RequestArgType type;
        private boolean mandatory;
        private String defValue;

        public RequestArg(String name, String desc, RequestArgType type, boolean mandatory) {
            this(name, desc, type, mandatory, null);
        }

        public RequestArg(String name, String desc, RequestArgType type, boolean mandatory, String defValue) {
            this.name = name;
            this.desc = desc;
            this.type = type;
            this.mandatory = mandatory;
            this.defValue = defValue;
        }
    }

    enum RequestArgType {
        Parameter, Path
    }
}
