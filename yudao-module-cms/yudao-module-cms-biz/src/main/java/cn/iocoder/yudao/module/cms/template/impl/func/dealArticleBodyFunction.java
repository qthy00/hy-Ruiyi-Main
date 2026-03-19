package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.service.content.article.CmsArticleService;
import cn.iocoder.yudao.module.cms.service.content.IArticleBodyFormat;
import cn.iocoder.yudao.module.cms.service.content.impl.ArticleBodyFormat_RichText;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.core.Environment;
import freemarker.template.SimpleScalar;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;
import cn.hutool.core.lang.Assert;
import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：处理Html文本内容中的内部链接
 * @date 2025/3/18 03:32
 **/
@Component
@RequiredArgsConstructor
public class dealArticleBodyFunction extends AbstractFunc {

    static final String FUNC_NAME = "dealArticleBody";

    private static final String DESC = "文章正文处理函数，主要用来处理文章内容中的内部链接和扩展模板占位符";

    private static final String ARG1_NAME = "文章正文内容";

    private static final String ARG2_NAME = "当前栏目ID";

    private static final String ARG3_NAME = "文章正文格式";



    private final CmsArticleService articleService;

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
        if (args.length < 2) {
            return StringUtils.EMPTY;
        }
        long catalogId;
        try{
            catalogId = Long.parseLong(((SimpleScalar) args[1]).getAsString());
        }catch (NumberFormatException  e){
            return "参数[当前栏目ID]不是合法的数字";
        }
        if(!IdUtils.validate(catalogId)){
            return "参数[当前栏目ID]不是合法的数字";
        }
        String format;
        if (args.length > 2) {
            String _format = ((SimpleScalar) args[2]).getAsString();
            if (StringUtils.isEmpty(_format)) {
                _format = ArticleBodyFormat_RichText.ID;
            }
            format = _format;
        } else {
            format = ArticleBodyFormat_RichText.ID;
        }
        TemplateContext context = FreeMarkerUtils.getTemplateContext(Environment.getCurrentEnvironment());
        SimpleScalar simpleScalar = (SimpleScalar) args[0];
        String contentHtml = simpleScalar.getAsString();
        IArticleBodyFormat articleBodyFormat = articleService.getArticleBodyFormat(format);
        Assert.notNull(articleBodyFormat, () -> new TemplateModelException("Unsupported article body format: " + format));
        if (Objects.isNull(articleBodyFormat)) {
            articleBodyFormat = articleService.getArticleBodyFormat(ArticleBodyFormat_RichText.ID);
        }
        contentHtml = articleBodyFormat.deal(contentHtml, catalogId, context.getPublishPipeCode(), context.isPreview());
        return contentHtml;
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(
                new FuncArg(ARG1_NAME, FuncArgType.String, true, null),
                new FuncArg(ARG2_NAME, FuncArgType.String, true, null),
                new FuncArg(ARG3_NAME, FuncArgType.String, false, null, ArticleBodyFormat_RichText.ID)
        );
    }
}
