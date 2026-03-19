package cn.iocoder.yudao.framework.excel.core.convert;

import cn.idev.excel.converters.Converter;
import cn.idev.excel.enums.CellDataTypeEnum;
import cn.idev.excel.metadata.GlobalConfiguration;
import cn.idev.excel.metadata.data.WriteCellData;
import cn.idev.excel.metadata.property.ExcelContentProperty;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description 将 List 转换为用逗号分隔的字符串
 * @date 2025/10/27 22:55
 **/
public class ListToStringConverter implements Converter<List<?>> {

    @Override
    public Class<?> supportJavaTypeKey() {
        return List.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public WriteCellData<String> convertToExcelData(List<?> value, ExcelContentProperty contentProperty,
                                                    GlobalConfiguration globalConfiguration) {
        if (value == null || value.isEmpty()) {
            return new WriteCellData<>(""); // 空列表返回空字符串
        }
        String joined = value.stream()
                .map(Object::toString)
                .collect(Collectors.joining(","));
        return new WriteCellData<>(joined);
    }

}
