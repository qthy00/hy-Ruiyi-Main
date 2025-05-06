package cn.iocoder.yudao.module.cms.enums;
import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * @author 好游-叶福东
 * @date 2024年04月16日 16:18
 *
 *  代码说明：
 *      1.异常处理，异常情况的合集
 *      2. 范围 1_030_001_000    --------   1_030_300_999
 */



public interface ErrorCodeConstants {

    // ========== 系统配置 1_030_001_000 ==========
    ErrorCode MODEL_RECORD_NOT_EXISTS = new ErrorCode(1_030_001_001, "记录不存在");
    ErrorCode CONFIG_NOT_EXISTS = new ErrorCode(1_030_001_003, "网站基础设置不存在");
    ErrorCode DATA_TABLE_NOT_EXISTS = new ErrorCode(1_030_001_004, "数据表管理不存在");
    ErrorCode DATA_TABLE_IMPORT_NULL = new ErrorCode(1_030_001_005, "导入的表不存在");
    ErrorCode DATA_TABLE_IMPORT_COLUMNS_NULL = new ErrorCode(1_030_001_006, "导入的字段不存在");
    ErrorCode DATA_TABLE_INFO_COMMENT_IS_NULL = new ErrorCode(1_030_001_007, "数据表的表注释未填写");
    ErrorCode DATA_TABLE_INFO_COLUMN_COMMENT_IS_NULL = new ErrorCode(1_030_001_008, "数据表中的字段({})注释未填写");
    ErrorCode DATA_TABLE_EXISTS = new ErrorCode(1_030_001_009, "表定义已经存在");
    ErrorCode SETTINGS_GROUP_NOT_EXISTS = new ErrorCode(1_030_001_010, "组合数据不存在");
    ErrorCode SETTINGS_GROUP_DATA_NOT_EXISTS = new ErrorCode(1_030_001_011, "组合数据详情不存在");

    ErrorCode INFO_HARDWARE_CPU_NOT_EXISTS = new ErrorCode(1_030_001_013, "CPU信息不存在");

    // ========== 站点管理 1_030_002_000 ==========
    ErrorCode SITE_NOT_EXISTS = new ErrorCode(1_030_002_001, "无站点数据");

    ErrorCode SITE_NAME_OR_PATH_EXISTS = new ErrorCode(1_030_002_002, "该站点名称或路径已存在");
    ErrorCode SITE_PATH_EXISTS = new ErrorCode(1_030_002_003, "站点目录已存在");
    ErrorCode INVALID_REQUEST_ARG = new ErrorCode(1_030_002_004, "请求参数【{}】不符合校验规则");
    ErrorCode SITE_PROPERTY_NOT_EXISTS = new ErrorCode(1_030_002_005, "站点自定义属性不存在");
    ErrorCode SITE_PROPERTY_CATE_NOT_EXISTS = new ErrorCode(1_030_002_006, "站点属性分类不存在");
    ErrorCode SITE_ADD_ERROR = new ErrorCode(1_030_002_007, "{}");


    //========== 栏目配置 1_030_003_000 ==========
    ErrorCode COLUMN_MANAGER_NOT_EXISTS = new ErrorCode(1_030_003_001, "该栏目不存在");
    ErrorCode COLUMN_MANAGER_ID_NOT_EXISTS = new ErrorCode(1_030_003_001, "缺乏栏目ID");
    ErrorCode COLUMN_MANAGER_EXITS_CHILDREN = new ErrorCode(1_030_003_002, "栏目存在子栏目管理，无法删除");
    ErrorCode COLUMN_MANAGER_EXITS_CONTENT = new ErrorCode(1_030_003_002, "栏目存在相关内容，无法删除，请先清理相关内容");
    ErrorCode COLUMN_MANAGER_EXITS_SUBJECT = new ErrorCode(1_030_003_002, "栏目存在相关科目，无法删除，请先清理相关科目");
    ErrorCode COLUMN_MANAGER_PARENT_NOT_EXITS = new ErrorCode(1_030_003_003,"父级栏目不存在");
    ErrorCode COLUMN_MANAGER_PARENT_ERROR = new ErrorCode(1_030_003_004, "不能设置自己为父栏目管理");
    ErrorCode COLUMN_MANAGER_CLASS_NAME_DUPLICATE = new ErrorCode(1_030_003_005, "同级目录目下已经存在该栏目名称的栏目");
    ErrorCode COLUMN_MANAGER_PARENT_IS_CHILD = new ErrorCode(1_030_003_006, "不能设置自己的子栏目为父级");
    ErrorCode COLUMN_IMPORT_LIST_IS_EMPTY = new ErrorCode(1_030_003_007, "导入栏目数据不能为空！");
    ErrorCode COLUMN_CREATE_NAME_NOT_NULL = new ErrorCode(1_030_003_008, "栏目名称不能为空！");
    ErrorCode COLUMN_CREATE_PATH_NOT_NULL = new ErrorCode(1_030_003_009, "栏目路径不能为空！");
    ErrorCode COLUMN_CREATE_TABLE_NAME_NOT_NULL = new ErrorCode(1_030_003_010, "栏目所属模型不能为空！");
    ErrorCode COLUMN_NAME_EXISTS = new ErrorCode(1_030_003_011, "已存在名为【{}】的栏目！");
    ErrorCode COLUMN_MANAGER_CLASS_PATH_DUPLICATE = new ErrorCode(1_030_003_012, "同级目录目下已经存在该栏目路径的栏目！");
    ErrorCode COLUMN_MANAGER_PARENT_IS_FINAL = new ErrorCode(1_030_003_013, "不能在终极栏目下添加子栏目！");
    ErrorCode COLUMN_IS_NOT_SELECTED = new ErrorCode(1_030_003_014, "请先选择栏目");
    ErrorCode CATALOG_PATH_ROOT_ERROR = new ErrorCode(1_030_003_015, "栏目路径不能为空或为‘/’");
    ErrorCode COLUMN_MANAGER_ALIAS_OR_PATH_DUPLICATE = new ErrorCode(1_030_003_016, "栏目名称/别名/目录重复");
    ErrorCode CATALOG_MAX_TREE_LEVEL_ERROR = new ErrorCode(1_030_003_017, "栏目层级超出上限");
    ErrorCode COLUMN_MANAGER_SORT_ERROR = new ErrorCode(1_030_003_018, "排序数值不能为0");
    ErrorCode CATALOG_CANNOT_PUBLISH = new ErrorCode(1_030_003_019, "栏目发布失败：栏目不可见/不可静态化/标题栏目。");
    ErrorCode CATALOG_MERGE_IS_EMPTY = new ErrorCode(1_030_003_020, "被合并栏目不能为空。");
    ErrorCode CATALOG_MERGE_CHILD_EXISTS = new ErrorCode(1_030_003_021, "不能合并包含子栏目的栏目。");
    ErrorCode CATALOG_MOVE_TO_SELF_OR_CHILD = new ErrorCode(1_030_003_022, "栏目不能转移到自身或子栏目。");

    // ========== 科目 编号 1_030_003_200 ==========
    ErrorCode CMS_SUBJECT_NOT_EXISTS = new ErrorCode(1_030_003_201, "科目不存在！");
    ErrorCode CMS_SUBJECT_NAME_EXISTS = new ErrorCode(1_030_003_202, "已存在同名科目，请更换科目名后重试。");
    ErrorCode CMS_SUBJECT_HAS_CHAPTER = new ErrorCode(1_030_003_203, "科目下还有章节，无法直接删除！");
    ErrorCode CMS_SUBJECT_ASSOCIATION_EMPTY = new ErrorCode(1_030_003_204, "关联科目不能为空");
    ErrorCode CMS_SUBJECT_HAS_CONTENT = new ErrorCode(1_030_003_205, "该科目下存在相关联的题目，无法直接删除。");

    // ========== 章节 编号 1_030_003_400 ==========
    ErrorCode CMS_CHAPTER_NOT_EXISTS = new ErrorCode(1_030_003_401, "章节不存在");
    ErrorCode CMS_CHAPTER_HAS_SECTION = new ErrorCode(1_030_003_402, "章节下还有小节，无法直接删除！");
    ErrorCode CMS_CHAPTER_HAS_CONTENT = new ErrorCode(1_030_003_403, "该章节下存在相关联的题目，无法直接删除！");

    // ========== 章节下的小节 编号 1_030_003_600 ==========
    ErrorCode CMS_SECTION_NOT_EXISTS = new ErrorCode(1_030_003_601, "章节下的小节不存在");
    ErrorCode CMS_SECTION_EXISTS = new ErrorCode(1_030_003_602, "含有已存在的小节，请检查后重新提交");
    ErrorCode CMS_SECTION_HAS_CONTENT = new ErrorCode(1_030_003_603, "该小节下存在相关联的题目，无法直接删除！");



    //========== 信息管理 1_030_004_000 ==========
    ErrorCode FEEDBACK_NOT_EXISTS = new ErrorCode(1_030_004_002, "用户反馈不存在");
    ErrorCode INFO_ZONE_NOT_EXISTS = new ErrorCode(1_030_004_003, "专区管理不存在");
    ErrorCode CONTENT_NOT_EXISTS = new ErrorCode(1_030_004_004, "所操作的信息不存在");
    ErrorCode DATA_NOT_FOUND_BY_ID = new ErrorCode(1_030_004_005, "指定ID[{}:{}]数据不存在");
    ErrorCode UNSUPPORTED_CONTENT_TYPE = new ErrorCode(1_030_004_006, "不支持的内容类型：{}");
    ErrorCode CONTENT_TITLE_REPEATED = new ErrorCode(1_030_004_007, "标题重复");
    ErrorCode CONTENT_LOCKED = new ErrorCode(1_030_004_008, "内容已被'{}'锁定");
    ErrorCode CANNOT_EDIT_PUBLISHED_CONTENT = new ErrorCode(1_030_004_009, "已发布内容不允许编辑，请先下线内容！");
    ErrorCode PARAMS_NOT_EXISTS = new ErrorCode(1_030_004_009, "参数【{}】不能为空");
    ErrorCode CONTENT_CANNOT_DELETE = new ErrorCode(1_030_004_009, "只能删除初稿或已下线内容");

    ErrorCode EXAM_QUESTION_UNCHECKED_NOT_EXISTS = new ErrorCode(1_030_004_051, "试题-待确认答案表（采集数据）不存在");

    ErrorCode ARTICLE_NOT_EXISTS = new ErrorCode(1_030_004_101, "文章详情不存在");
    ErrorCode DUPLICATE_PAGE_FLAG = new ErrorCode(1_030_004_101, "标签分页属性`page`不能被多次设置为true。");
    ErrorCode PAGE_INDEX_OUT_OF_BOUNDS = new ErrorCode(1_030_004_101, "分页页码`{}`超出最大页码`{}`。");

    ErrorCode AUDIO_NOT_EXISTS = new ErrorCode(1_030_004_201, "音频不存在");

    ErrorCode VIDEO_NOT_EXISTS = new ErrorCode(1_030_004_301, "视频不存在");

    ErrorCode IMAGE_NOT_EXISTS = new ErrorCode(1_030_004_401, "图片不存在");


    ErrorCode INVALID_ATTR_VALUE = new ErrorCode(1_030_004_201, "标签 <@{}> 属性值 `{}` = `{}` 数据错误。");

    // ========== 相关内容 1_030_004_300 ==========
    ErrorCode CONTENT_RELA_NOT_EXISTS = new ErrorCode(1_030_004_801, "相关内容不存在");


    ErrorCode CONTENT_OP_LOG_NOT_EXISTS = new ErrorCode(1_030_004_901, "内容操作记录不存在");





    // ========== 模板  1_030_005_000 ==========
    ErrorCode TEMPLATE_NOT_EXISTS = new ErrorCode(1_030_005_001, "模板管理不存在");
    ErrorCode TEMPLATE_PATH_EXISTS = new ErrorCode(1_030_005_002, "模板文件已存在或路径被占用");
    ErrorCode TEMPLATE_EMPTY = new ErrorCode(1_030_005_003, "模板未配置或模板文件不存在：｛｝");
    ErrorCode INCLUDE_TEMPLATE_NOT_FOUND = new ErrorCode(1_030_005_004, "引用模板`{}`不存在。");



    // ========== 模型  1_030_006_000 ==========
    ErrorCode MODEL_FIELD_NOT_EXISTS = new ErrorCode(1_030_006_001, "内容模型字段不存在");
    ErrorCode MODEL_NOT_EXISTS = new ErrorCode(1_030_006_002, "内容模型不存在");
    ErrorCode MODEL_UNSUPPORTED_META_TYPE = new ErrorCode(1_030_006_003, "不支持的元数据模型类型：｛｝");
    ErrorCode MODEL_META_TABLE_NOT_EXISTS = new ErrorCode(1_030_006_004, "数据库表‘{}’不存在");
    ErrorCode MODEL_FIELD_CODE_DUPLICATE = new ErrorCode(1_030_006_005, "数据‘{}’冲突");
    ErrorCode MODEL_FIELD_TYPE_LIMIT = new ErrorCode(1_030_006_006, "可用字段数量不足");
    ErrorCode MODEL_FIELD_NAME_DUPLICATE = new ErrorCode(1_030_006_007, "数据字段名‘{}’冲突");
    ErrorCode MODEL_DB_FIELD_NOT_EXISTS = new ErrorCode(1_030_006_007, "指定字段[{}]不存在");


    // ========== 资源  1_030_007_000 ==========
    ErrorCode RESOURCE_NOT_EXISTS = new ErrorCode(1_030_007_001, "CMS资源不存在");
    ErrorCode CMS_RESOURCE_UNSUPPORTED_TYPE = new ErrorCode(1_030_010_002, "不支持的资源类型：{}");
    ErrorCode CMS_RESOURCE_INVALID_REQUEST_ARG = new ErrorCode(1_030_010_003, "资源地址【{}】不符合校验规则");
    ErrorCode CMS_RESOURCE_REQUEST_FAILED = new ErrorCode(1_030_010_004, "Http(s)请求失败：{}");

    ErrorCode SITE_FILE_OP_ERR = new ErrorCode(1_030_010_005, "不能操作非当前站点文件");
    ErrorCode NOT_ALLOW_FILE_TYPE = new ErrorCode(1_030_010_006, "禁止上传的文件类型：{}");
    ErrorCode FILE_NOT_EXIST = new ErrorCode(1_030_010_007, "文件不存在");
    ErrorCode FILE_ALREADY_EXISTS = new ErrorCode(1_030_010_008, "文件已存在");
    ErrorCode NOT_EDITABLE_FILE = new ErrorCode(1_030_010_009, "指定文件不支持在线编辑");
    ErrorCode RESOURCE_ACCEPT_SIZE_LIMIT = new ErrorCode(1_030_010_010, "上传文件超过限制");
    ErrorCode CMS_RESOURCE_FILE_STORAGE_TYPE_NOT_EXISTS = new ErrorCode(1_030_010_011, "存储策略不存在");



    // ========== 文件管理 1_030_007_200 ==========
    ErrorCode FILE_PATH_PARAM_ERROR = new ErrorCode(1_030_007_201, "目录参数错误：{}");


    // ========== 发布通道 1_030_008_000 ==========
    ErrorCode PUBLISH_PIPE_NOT_EXISTS = new ErrorCode(1_030_008_001, "发布通道不存在");
    ErrorCode PUBLISH_PIPE_CODE_EXISTS = new ErrorCode(1_030_008_002, "该发布通道编码已存在，请更换重试");
    ErrorCode PUBLISH_PIPE_NOT_AVAILABLE = new ErrorCode(1_030_008_002, "无可用发布通道，请先添加发布通道");

    // ========== 扩展属性 1_030_009_000 ==========
    ErrorCode CMS_INVALID_PROPERTY = new ErrorCode(1_031_001_001, "扩展属性[{}={}]校验失败");

    ErrorCode CMS_INTERNAL_INVALID_URL = new ErrorCode(1_030_010_001, "处理内部资源地址失败：{}");
    ErrorCode CMS_INTERNAL_NOT_ALLOW_PARAM = new ErrorCode(1_030_010_002, "内部链接自定义参数不可使用固定参数(id)");


    // ========== 内部数据 1_030_010_000 ==========

    ErrorCode CMS_INTERNAL_UNSUPPORTED_TYPE = new ErrorCode(1_030_010_003, "不支持的内部数据类型：{}");
    ErrorCode DENY_LINK_TO_LINK_INTERNAL_DATA = new ErrorCode(1_030_010_003, "不能链接到链接内容或栏目");


    // ========== 动态页面 1_030_011_000 ==========
    ErrorCode DYNAMIC_PAGE_NOT_EXISTS = new ErrorCode(1_030_011_001, "动态模板不存在");
    ErrorCode DYNAMIC_PAGE_DATA_CONFLICT = new ErrorCode(1_030_011_002, "数据[{}]冲突");
    ErrorCode DYNAMIC_PAGE_MAP_CONFLICT = new ErrorCode(1_030_011_003, "数据[{}]冲突");
    ErrorCode UNSUPPORTED_DYNAMIC_PAGE_TYPE = new ErrorCode(1_030_011_004, "不支持的动态模板类型：{}");


    // ========== 异步任务 1_030_012_000 ==========
    ErrorCode ASYNC_TASK_RUNNING = new ErrorCode(1_030_012_001, "任务“{}”正在运行中");


    // ========== 页面部件 1_030_013_000 ==========
    ErrorCode PAGE_WIDGET_NOT_EXISTS = new ErrorCode(1_030_013_001, "页面部件不存在");
    ErrorCode PAGE_WIDGET_DATA_CONFLICT = new ErrorCode(1_030_013_001, "数据[{}]冲突");
    ErrorCode UNSUPPORTED_PAGE_WIDGET_TYPE = new ErrorCode(1_030_013_001, "不支持的页面部件类型：{}");


    // ========== 广告 1_030_014_000 ==========
    ErrorCode ADVERTISEMENT_NOT_EXISTS = new ErrorCode(1_030_014_001, "广告不存在");


    // ========== 词汇管理 1_030_014_000 ==========
    ErrorCode TAG_WORD_GROUP_NOT_EXISTS = new ErrorCode(1_030_015_001, "标签词组不存在");
    ErrorCode TAG_WORD_NOT_EXISTS = new ErrorCode(1_030_015_002, "标签词不存在");
    ErrorCode SENSITIVE_WORD_NOT_EXISTS = new ErrorCode(1_030_015_003, "敏感词不存在");
    ErrorCode HOT_WORD_GROUP_NOT_EXISTS = new ErrorCode(1_030_015_004, "热词分组不存在");
    ErrorCode HOT_WORD_NOT_EXISTS = new ErrorCode(1_030_015_005, "热词不存在");
    ErrorCode ERROR_PRONE_WORD_NOT_EXISTS = new ErrorCode(1_030_015_006, "易错词不存在");
    ErrorCode TAG_WORD_GROUP_CODE_EXISTS = new ErrorCode(1_030_015_007, "分组编码{}已存在");
    ErrorCode ERROR_PRONE_WORD_WORD_EXISTS = new ErrorCode(1_030_015_008, "该易错词{}已存在");
    ErrorCode SENSITIVE_WORD_WORD_EXISTS = new ErrorCode(1_030_015_009, "该敏感词{}已存在");
    ErrorCode TAG_WORD_WORD_EXISTS = new ErrorCode(1_030_015_010, "TAG词{}已存在");
    ErrorCode HOT_WORD_WORD_EXISTS = new ErrorCode(1_030_015_011, "热词{}已存在");



    ErrorCode MISSION_TAG_ATTRIBUTE = new ErrorCode(1_030_016_01, "标签 <@{}> 缺少必填属性：{}");
    ErrorCode MISSION_TAG_SITE = new ErrorCode(1_030_016_02, "标签 <@{}> 无站点数据【id:{}】");
    ErrorCode MISSION_TAG_CATALOG = new ErrorCode(1_030_016_03, "标签 <@{}> 无栏目数据【id：{}，栏目别名：{}】");



    // ========== 友链管理 1_030_015_000 ==========
    ErrorCode LINK_GROUP_NOT_EXISTS = new ErrorCode(1_030_015_001, "友链分组不存在");
    ErrorCode LINK_GROUP_CODE_EXISTS = new ErrorCode(1_030_015_002, "友链编码【{}】已存在");

    ErrorCode LINK_NOT_EXISTS = new ErrorCode(1_030_015_003, "网站友链配置不存在");

    // ========== 自定义表单 1_030_016_000 ==========
    ErrorCode CUSTOM_FORM_NOT_EXISTS = new ErrorCode(1_030_016_001, "自定义表单不存在");
    ErrorCode CUSTOM_FORM_CANNOT_RESUBMIT = new ErrorCode(1_030_016_002, "不能重复提交");



    // ========== 评论 1_030_017_000 ==========
    ErrorCode COMMENT_NOT_EXISTS = new ErrorCode(1_030_017_001, "评论不存在");
    ErrorCode COMMENT_LIKE_NOT_EXISTS = new ErrorCode(1_030_017_002, "要点赞的评论不存在");
    ErrorCode API_ACCESS_DENY = new ErrorCode(1_030_017_002, "越权操作");


    ErrorCode BAIDU_NOT_CONFIGURED = new ErrorCode(1_030_018_001, "Baidu push access secret not configured.");

}
