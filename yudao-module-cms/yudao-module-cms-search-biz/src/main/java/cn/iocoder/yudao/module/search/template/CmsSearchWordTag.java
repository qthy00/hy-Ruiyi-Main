package cn.iocoder.yudao.module.search.template;

import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.search.constant.CmsSearchConstant;
import cn.iocoder.yudao.module.staticize.tag.AbstractListTag;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import freemarker.core.Environment;
import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 12:14
 **/
@Component
@RequiredArgsConstructor
public class CmsSearchWordTag extends AbstractListTag {

    public final static String TAG_NAME = "cms_search_word";

    public final static String NAME = "搜索热词标签";
    public final static String DESC = "搜索热词标签";

    //private final CmsSearchWordService searchWordService;

    @Override
    public TagPageData prepareData(Environment env, Map<String, String> attrs, boolean page, int size, int pageIndex) throws TemplateException {
        Long siteId = TemplateUtils.evalSiteId(env);
        String source = CmsSearchConstant.generateSearchSource(siteId);
        //Page<SearchWord> pageResult = this.searchWordService.lambdaQuery()
        //        .eq(SearchWord::getSource, source)
        //        .orderByDesc(SearchWord::getTopFlag, SearchWord::getSearchTotal)
        //        .page(new Page<>(pageIndex, size, page));
        //return TagPageData.of(pageResult.getRecords(), pageResult.getTotal());
        return null;
    }

    //@Override
    //public Class<SearchWord> getDataClass() {
    //    return SearchWord.class;
    //}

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
