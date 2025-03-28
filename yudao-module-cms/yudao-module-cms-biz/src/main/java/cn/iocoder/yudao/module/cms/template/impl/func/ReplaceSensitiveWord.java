package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.module.cms.enums.WordConstants;
import cn.iocoder.yudao.module.cms.service.words.CmsSensitiveWordService;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.template.SimpleScalar;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;
import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数，替换敏感词
 * @date 2025/3/18 03:24
 **/
@Component
@RequiredArgsConstructor
public class ReplaceSensitiveWord extends AbstractFunc {

    private final CmsSensitiveWordService sensitiveWordService;

    static final String FUNC_NAME = "replaceSensitiveWord";

    private static final String DESC = "替换敏感词，例如：`${replaceSensitiveWord(content, 'xxx')}`";

    private static final String ARG1_NAME = "待处理字符串";

    private static final String ARG2_NAME = "替换字符串";

    @Override
    public String getFuncName() {
        return FUNC_NAME;
    }

    @Override
    public String getDesc() {
        return DESC;
    }

    @Override
    public Object exec0(Object... args) throws TemplateModelException {
        if (args.length < 1 || Objects.isNull(args[0])) {
            return StringUtils.EMPTY;
        }
        String text = ((SimpleScalar) args[0]).getAsString();
        String replacement = WordConstants.SENSITIVE_WORD_REPLACEMENT;
        if (args.length > 1) {
            replacement = ObjectUtils.toStr(args[1]);
        }
        return this.sensitiveWordService.replaceSensitiveWords(text, replacement);
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(new FuncArg(ARG1_NAME, FuncArgType.String, true, null),
                new FuncArg(ARG2_NAME, FuncArgType.String, false, null, WordConstants.SENSITIVE_WORD_REPLACEMENT));
    }
}
