package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceType;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：处理Html文本内容中的文件资源链接，返回链接列表
 * @date 2025/3/18 03:10
 **/
@Component
@RequiredArgsConstructor
public class FileExtractorFunction extends AbstractFunc {

    static final String FUNC_NAME = "fileExtractor";

    private static final String DESC = "提取html文本中的文件资源链接";

    private static final String ARG1_NAME = "Html文本内容";

    private static final String ARG2_NAME = "文件类型/后缀";

    public static final Pattern FileATagPattern = Pattern.compile("<a\\s[^>]*class\\s*=\\s*['\"]art-body-file['\"][^>]*>.*?</a>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL | Pattern.MULTILINE);

    public static final Pattern HrefPattern = Pattern.compile("\\s*href\\s*=\\s*['\"]([^'\"]+)['\"]",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL | Pattern.MULTILINE);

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
        if (args.length < 1) {
            return StringUtils.EMPTY;
        }
        List<String> suffixArray = List.of();
        if (args.length == 2 && Objects.nonNull(args[1])) {
            String arg2 = args[1].toString();
            if (arg2.startsWith(StrUtils.DOT)) {
                String[] arr = StringUtils.split(arg2, StrUtils.COMMA);
                suffixArray = Stream.of(arr).map(s -> s.substring(1)).toList();
            } else {
                CmsResourceType resourceType = ContentCoreUtils.getResourceType(arg2.toLowerCase());
                suffixArray = Arrays.asList(resourceType.getUsableSuffix());
            }
        }
        String contentHtml = args[0].toString();
        Matcher matcher = FileATagPattern.matcher(contentHtml);
        ArrayList<String> fileLinks = new ArrayList<>();
        while (matcher.find()) {
            String tagStr = matcher.group();
            Matcher srcMatcher = HrefPattern.matcher(tagStr);
            if (srcMatcher.find()) {
                String src = srcMatcher.group(1);
                if (suffixArray.isEmpty() || suffixArray.contains(src)) {
                    fileLinks.add(src);
                }
            }
        }
        return fileLinks;
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(
                new FuncArg(ARG1_NAME, FuncArgType.String, true, null),
                new FuncArg(ARG2_NAME, FuncArgType.String, false, null)
        );
    }
}
