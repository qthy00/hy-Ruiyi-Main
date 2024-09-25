package cn.iocoder.yudao.module.cms.enums;

/**
 * @author Lilia
 * @Description CMS 操作日志枚举
 *              目的：统一管理，也减少 Service 里各种“复杂”字符串
 * @date 2024/4/24 14:15
 **/
public interface LogRecordConstants {
    // ======================= 栏目 管理 =======================
    String CMS_COLUMN_TYPE = "CMS 栏目";
    String CMS_COLUMN_IMPORT_SUB_TYPE = "{{#isUpdate ? '导入并更新栏目' : '导入栏目'}}";
    String CMS_COLUMN_IMPORT_SUCCESS = "{{#isUpdate ? '导入并更新了栏目【'+ #category.name +'】' : '导入了栏目【'+ #category.name +'】'}}";

}
