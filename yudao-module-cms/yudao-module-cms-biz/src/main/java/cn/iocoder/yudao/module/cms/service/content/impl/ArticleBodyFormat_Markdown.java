package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.iocoder.yudao.module.cms.service.content.IArticleBodyFormat;
import cn.iocoder.yudao.module.cms.utils.ArticleUtils;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 文章正文文档格式：富文本
 * @date 2025/3/5 00:11
 **/
@Component(IArticleBodyFormat.BEAN_PREFIX + ArticleBodyFormat_Markdown.ID)
public class ArticleBodyFormat_Markdown implements IArticleBodyFormat {

    public static final String ID = "markdown";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return "Markdown";
    }

    @Override
    public String initEditor(String contentHtml) {
        return InternalUrlUtils.dealResourceInternalUrl(contentHtml);
    }

    @Override
    public String deal(String contentHtml, long catalogId, String publishPipeCode, boolean isPreview) {
        // 处理内容扩展模板占位符
        contentHtml = ArticleUtils.dealContentEx(contentHtml, catalogId, publishPipeCode, isPreview);
        // 处理正文内部链接
        contentHtml = InternalUrlUtils.dealInternalUrl(contentHtml, publishPipeCode, isPreview);
        return contentHtml;
    }
}
