package cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo;

import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
import cn.iocoder.yudao.module.cms.enums.DictTypeConstants;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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

    @ExcelProperty("父级栏目名称")
    private String parentName;

    @ExcelProperty("栏目名称")
    private String name;

    @ExcelProperty("栏目别名")
    private String aliasName;

    @ExcelProperty("栏目页关键字")
    private String classPageKey;

    @ExcelProperty("栏目简介")
    private String introduction;

    @ExcelProperty("栏目绑定域名")
    private String classUrl;

    @ExcelProperty("排序")
    private Integer myOrder;

    @ExcelProperty(value = "是否为终极栏目，1是0否", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean isLast;

    @ExcelProperty(value = "是否需要审核，1是0否", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean isChecked;

    @ExcelProperty(value = "是否开启评论，1是0否", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean isOpenComment;

    @ExcelProperty(value = "是否开放投稿，1是0否", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean isOpenContribute;
}
