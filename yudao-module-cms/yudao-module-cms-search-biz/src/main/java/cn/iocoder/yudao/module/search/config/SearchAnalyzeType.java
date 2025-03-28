package cn.iocoder.yudao.module.search.config;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.infra.api.config.ConfigApi;
import cn.iocoder.yudao.module.search.fixed.WordAnalyzeType;
import cn.iocoder.yudao.module.system.fixed.FixedConfig;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 23:25
 **/
@Component(FixedConfig.BEAN_PREFIX + SearchAnalyzeType.ID)
public class SearchAnalyzeType extends FixedConfig {
    public static final String ID = "cms.word.analyze.type";

    private static final ConfigApi configApi = SpringUtils.getBean(ConfigApi.class);

    public static final List<String> ALLOWED_LIST = List.of(
            WordAnalyzeType.IKMaxWord,
            WordAnalyzeType.IKSmart
    );

    public SearchAnalyzeType() {
        super(ID, "索引分词方式", WordAnalyzeType.IKSmart,"支持：ik_smart/ik_max_word");
    }

    public static String getValue() {
        String configValue = configApi.getConfigValueByKey(ID);
        if (StringUtils.isBlank(configValue) || !ALLOWED_LIST.contains(configValue)) {
            return WordAnalyzeType.IKSmart;
        }
        return configValue;
    }
}
