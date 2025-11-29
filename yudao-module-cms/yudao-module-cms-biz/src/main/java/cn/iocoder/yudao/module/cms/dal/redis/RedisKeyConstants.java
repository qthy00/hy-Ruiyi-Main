package cn.iocoder.yudao.module.cms.dal.redis;

/**
 * @author Lilia
 * @Description CMS中使用的 Redis Key 枚举类
 * @date 2024-09-17 5:41
 **/
public interface RedisKeyConstants {
    /**
     * 每日一练的缓存
     * KEY 格式：exercise_day:{date(YY-MM-DD):subjectId}
     * VALUE 数据格式 String, 题目合集
     */
    String EXERCISE_DAY = "exercise_day:";

    /**
     * 分类列表的缓存
     * KEY 格式：exercise_category: + subjectId
     * VALUE 数据格式 String, 列表
     */
    String EXERCISE_CATEGORY = "exercise_category";

    /**
     * 站点信息缓存
     * KEY 格式：cms:site:{siteId}
     * VALUE 数据格式
     */
    String CMS_SITE = "cms:site:%s";

    /**
     * 栏目信息缓存
     * KEY 格式：cms:catalog:id:{cateId}
     * VALUE 数据格式
     */
    String CMS_CATALOG_ID = "cms:catalog:id:%s";
    String CMS_CATALOG_ALIAS = "cms:catalog:alias:%s:%s";


    /**
     * 模板信息缓存
     * KEY 格式：cms:template:{key}
     * VALUE 数据格式
     */
    String CMS_TEMPLATE_MONITOR = "cms:template:%s";

    /**
     * 模板信息缓存
     * KEY 格式：cms:template:{key}
     * VALUE 数据格式
     */
    String CMS_DYNAMIC_PAGE_MONITOR = "cms:dynamic_page:%s";


    /**
     * 内容模型缓存
     * KEY 格式：cms:model:{modelId}
     * VALUE 数据格式
     */
    String CMS_MODEL_MONITOR = "cms:model:%s";

    /**
     * 广告跳转链接缓存
     * KEY 格式：cms:adv-id2url:{siteId}:{adId}
     * VALUE 数据格式
     */
    String CMS_AD_URL_MONITOR = "cms:adv-id2url:%s:%s";

    /**
     * 广告信息缓存
     * KEY 格式：cms:adv-id2name
     * VALUE 数据格式
     */
    String CMS_AD_NAME_MONITOR = "cms:adv-id2name";

    /**
     * 敏感词缓存
     * KEY 格式：cms:sensitive_word:{type}
     * VALUE 数据格式
     */
    String CMS_SENSITIVE_WORD_MONITOR = "cms:sensitive_word:%s";

    /**
     * 易错词缓存
     * KEY 格式：cms:err_prone_word
     * VALUE 数据格式
     */
    String CMS_ERR_PRONE_WORD_MONITOR = "cms:err_prone_word";

    /**
     * 易错词缓存
     * KEY 格式：cms:page_widget:{siteId}:{code}
     * VALUE 数据格式
     */
    String PAGE_WIDGET_MONITOR = "cms:page_widget:%s:%s";

    /**
     * 敏感词缓存
     * KEY 格式：cms:sensitive_word:{type}
     * VALUE 数据格式
     */
    String CMS_CUSTOM_FORM_CAPTCHA_MONITOR = "cms:custom_form_captcha:%s";


    /**
     * 工具使用次数
     * KEY 格式：cms:stat:tu:｛toolId｝:{yyyyMM}
     * VALUE 数据格式
     */
    String CMS_TOOL_USAGE_MONITOR = "cms:stat:tu:%s:%s";


    String CMS_FILE_PREVIEW_PDF_KEY = "cms:converted-preview-pdf-file";
    String CMS_FILE_PREVIEW_IMGS_KEY = "cms:converted-preview-imgs-file";  //压缩包内图片文件集合
    String CMS_FILE_PREVIEW_PDF_IMGS_KEY = "cms:converted-preview-pdfimgs-file";
    String CMS_FILE_PREVIEW_MEDIA_KEY = "cms:converted-preview-media-file";

}
