package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.annotations.ExcelColumnSelect;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
import cn.iocoder.yudao.module.cms.convert.model.ModelConvert;
import cn.iocoder.yudao.module.cms.enums.DictTypeConstants;
import cn.iocoder.yudao.module.cms.framework.excel.ModelExcelColumnSelectFunction;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/18 7:11
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = false)
public class CmsColumnImportExcelVO {

    @ExcelProperty("索引编号")
    private Integer index;

    @ExcelProperty("父级栏目名称")
    private String parentName;

    @ExcelProperty("栏目名称")
    private String name;

    @ExcelProperty("栏目别名")
    private String aliasName;

    @ExcelProperty("栏目绑定域名")
    private String classUrl;

    @ExcelProperty(value = "所属模型", converter = ModelConvert.class)
    @ExcelColumnSelect(functionName = ModelExcelColumnSelectFunction.NAME)
    private String tableName;

    @ExcelProperty("栏目页关键字")
    private String classPageKey;

    @ExcelProperty("栏目简介")
    private String introduction;

    @ExcelProperty("排序")
    private Integer myOrder;

    @ExcelProperty(value = "是否为终极栏目", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    @ExcelColumnSelect(dictType = DictTypeConstants.BOOLEAN_STRING)
    private Boolean isLast;

    @ExcelProperty(value = "是否需要审核", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    @ExcelColumnSelect(dictType = DictTypeConstants.BOOLEAN_STRING)
    private Boolean isChecked;

    @ExcelProperty(value = "是否开启评论", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    @ExcelColumnSelect(dictType = DictTypeConstants.BOOLEAN_STRING)
    private Boolean isOpenComment;

    @ExcelProperty(value = "是否开放投稿", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    @ExcelColumnSelect(dictType = DictTypeConstants.BOOLEAN_STRING)
    private Boolean isOpenContribute;
}
