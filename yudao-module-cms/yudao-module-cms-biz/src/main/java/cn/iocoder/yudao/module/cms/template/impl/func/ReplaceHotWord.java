package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.enums.WordConstants;
import cn.iocoder.yudao.module.cms.service.words.CmsHotWordService;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.core.Environment;
import freemarker.template.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数，添加热词链接
 * @date 2025/3/18 03:20
 **/
@Component
@RequiredArgsConstructor
public class ReplaceHotWord extends AbstractFunc {

    private final CmsHotWordService hotWordService;

    static final String FUNC_NAME = "replaceHotWord";

    private static final String DESC = "替换热词链接，例如：`${replaceHotWord(content, 'default', '[a href='\\{0\\}' target='\\{2\\}']\\{1\\}[/a]')}`";

    private static final String ARG1_NAME = "待处理字符串";

    private static final String ARG2_NAME = "热词分组编码";

    private static final String ARG3_NAME = "自定义替换模板";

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
        if (args.length < 2 || ObjectUtils.isAnyNull(args[0], args[1])) {
            return StringUtils.EMPTY;
        }
        String text = ((SimpleScalar) args[0]).getAsString();
        if (StringUtils.isEmpty(text)) {
            return StringUtils.EMPTY;
        }
        String groupCode = ((SimpleScalar) args[1]).getAsString();
        if (StringUtils.isEmpty(groupCode)) {
            return text;
        }
        ArrayList<String> hotGroupCodes = getHotGroupCodes(args[1]);
        Long siteId = TemplateUtils.evalSiteId(Environment.getCurrentEnvironment());

        String replacementTemplate = null;
        if (args.length == 3) {
            replacementTemplate = ObjectUtils.toStr(args[2]);
        }
        return this.hotWordService.replaceHotWords(text, siteId.toString(),
                hotGroupCodes.toArray(String[]::new), null, replacementTemplate);
    }

    private ArrayList<String> getHotGroupCodes(Object arg) throws TemplateModelException {
        ArrayList<String> groupCodes = new ArrayList<>();
        if (arg instanceof SimpleScalar simpleScalar) {
            String[] split = StringUtils.split(simpleScalar.getAsString(), StrUtils.COMMA);
            groupCodes.addAll(Arrays.asList(split));
        } else if (arg instanceof SimpleSequence simpleSequence) {
            for (int j = 0; j < simpleSequence.size(); j++) {
                if (simpleSequence.get(j) instanceof SimpleScalar simpleScalar) {
                    groupCodes.add(simpleScalar.getAsString());
                }
            }
        } else if (arg instanceof SimpleCollection simpleCollection) {
            TemplateModelIterator iterator = simpleCollection.iterator();
            while (iterator.hasNext()) {
                TemplateModel next = iterator.next();
                if (next instanceof SimpleScalar simpleScalar) {
                    groupCodes.add(simpleScalar.getAsString());
                }
            }
        }
        return groupCodes;
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(new FuncArg(ARG1_NAME, FuncArgType.String, true, null),
                new FuncArg(ARG2_NAME, FuncArgType.String, true),
                new FuncArg(ARG3_NAME, FuncArgType.String, false, null, WordConstants.HOT_WORD_REPLACEMENT));
    }
}
