package cn.iocoder.yudao.framework.excel.core.convert;

import cn.idev.excel.converters.Converter;
import cn.idev.excel.enums.CellDataTypeEnum;
import cn.idev.excel.metadata.GlobalConfiguration;
import cn.idev.excel.metadata.data.WriteCellData;
import cn.idev.excel.metadata.property.ExcelContentProperty;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description 将 LocalDateTime[] 转换为格式化的字符串（适用于有效期开始/结束时间）
 * @date 2025/10/27 22:55
 **/
public class LocalDateTimeArrayConverter implements Converter<LocalDateTime[]> {

    // 定义时间格式化器（根据业务需求调整格式）
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    @Override
    public Class<?> supportJavaTypeKey() {
        return LocalDateTime[].class; // 支持 LocalDateTime[] 类型
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public WriteCellData<String> convertToExcelData(LocalDateTime[] value, ExcelContentProperty contentProperty,
                                                    GlobalConfiguration globalConfiguration) {
        if (value == null || value.length == 0) {
            return new WriteCellData<>(""); // 空列表返回空字符串
        }
        String joined = Arrays.stream(value)
                .map(time -> time != null ? time.format(FORMATTER) : "null") // 处理数组中可能的 null 元素
                .collect(Collectors.joining(" - "));
        return new WriteCellData<>(joined);
    }

}
