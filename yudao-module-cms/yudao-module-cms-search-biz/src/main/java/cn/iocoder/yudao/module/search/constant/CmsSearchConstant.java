package cn.iocoder.yudao.module.search.constant;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/20 22:56
 **/
public interface CmsSearchConstant {
    // 索引库名前缀
    public static final String SEARCH_SOURCE_PREFIX = "cms:";

    // 索引库名
    public static final String QUESTION_INDEX_NAME = "question";

    // 查询字段
    public static final String QUESTION_FIELD_CONTENT = "content";

    public static final String DELETED_FIELD = "deleted";
    public static final String CATEGORY_ID_FIELD = "categories.categoryId";


    // 分桶时使用的分段数（建议 4 段，每段 16 位）
    public static final int SEGMENTS = 4;
    // 64 位指纹每段位数
    public static final int BITS_PER_SEGMENT = 16;

    String IKAnalyzeType_Smart = "ik_smart";

    static String indexName(String uniqueId) {
        return "cc_" + uniqueId;
    }

    static String generateSearchSource(Long siteId) {
        return SEARCH_SOURCE_PREFIX + siteId;
    }

}
