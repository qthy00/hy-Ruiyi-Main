package cn.iocoder.yudao.module.cms.service.content;

/**
 * @author Lilia
 * @Description 文正正文文档格式
 * @date 2025/3/5 00:10
 **/
public interface IArticleBodyFormat {
    String BEAN_PREFIX = "ArticleBodyFormat_";

    /**
     * ID
     */
    String getId();

    /**
     * 名称
     */
    String getName();

    /**
     * 编辑器内容初始化处理
     */
    default String initEditor(String contentHtml) {
        return contentHtml;
    }

    /**
     * 文章正文内容发布预览处理
     */
    String deal(String contentHtml, long catalogId, String publishPipeCode, boolean isPreview);
}
