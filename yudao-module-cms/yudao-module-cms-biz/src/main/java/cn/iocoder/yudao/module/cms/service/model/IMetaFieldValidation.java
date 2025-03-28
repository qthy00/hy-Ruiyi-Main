package cn.iocoder.yudao.module.cms.service.model;

import org.mapstruct.ap.internal.util.Message;

import java.util.Map;

/**
 * @author Lilia
 * @Description 元数据字段校验规则
 * @date 2025/2/25 13:53
 **/
public interface IMetaFieldValidation {
    
    
    String NotEmpty = "字段”(%s)“不能为空";
    String Number = "字段”(%s)“必须为数字";
    String Int = "字段”(%s)“必须为整数";
    String Email = "字段”(%s)“email格式错误";
    String PhoneNumber = "字段”(%s)“手机号格式错误";
    String Date = "字段”(%s)“日期格式[yyyy-MM-dd]校验失败";
    String Time = "字段”(%s)“时间格式[HH:mm:ss]校验失败";
    String DateTime = "字段”(%s)“日期时间格式[yyyy-MM-dd HH:mm:ss]校验失败";
    String Regex = "字段”(%s)“正则表达式校验失败";


    String BEAN_PREFIX = "MetaFieldValidation_";

    String getType();
    

    default boolean validate(Object fieldValue, Map<String, Object> args) {
        return true;
    }

    default String getErrorMessage(Object... args) {
        return String.format(getType(), args);
    }
}
