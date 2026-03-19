package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentAssignMapper;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.core.Environment;
import freemarker.template.SimpleNumber;
import freemarker.template.SimpleScalar;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;
import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：处理发布通道内容URL
 * @date 2025/3/18 02:54
 **/
@Component
@RequiredArgsConstructor
public class ContentUrlFunction extends AbstractFunc {

    private static final String FUNC_NAME = "contentUrl";

    private static final String DESC = "获取内容指定发布通道访问链接，例如：`${contentUrl(Content.contentId, 'h5')}`";

    private static final String ARG1_NAME = "内容ID";

    private static final String ARG2_NAME = "发布通道编码";

    private final CmsContentService contentService;

    private final CmsContentAssignMapper cmsContentAssignMapper;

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
        if (args.length != 2) {
            return StringUtils.EMPTY;
        }
        long contentId = ((SimpleNumber) args[0]).getAsNumber().longValue();
        CmsContentDO content = this.contentService.dao().getById(contentId);
        if (Objects.isNull(content)) {
            return StringUtils.EMPTY;
        }
        String publishPipeCode = ((SimpleScalar) args[1]).getAsString();
        TemplateContext context = FreeMarkerUtils.getTemplateContext(Environment.getCurrentEnvironment());

        List<Long> catalogIds = cmsContentAssignMapper.getCategoryIdsByContentId(content.getId());
        if(CollUtil.isEmpty(catalogIds)){
            return "该信息尚未分配栏目";
        }
        Long catalogId = catalogIds.getFirst();

        return contentService.getContentLink(content, 1, publishPipeCode, context.isPreview(), catalogId);
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(new FuncArg(ARG1_NAME, FuncArgType.Long, true),
                new FuncArg(ARG2_NAME, FuncArgType.String, true));
    }
}

