package cn.iocoder.yudao.module.spider.converter;

import cn.iocoder.yudao.module.spider.utils.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Lilia
 * @Description 将对象转换成Map
 * @date 2024-11-06 11:16
 **/
public class ObjectToMapConverter {

    /**
     * 将对象转换成Map，对象的属性名由驼峰改成-连接
     * @param obj 要转换的对象
     * @return 转换后的Map
     */
    public static Map<String, Object> convertToMap(Object obj) throws IllegalAccessException {
        if(obj == null) {
            return null;
        }
        Map<String, Object> map = new HashMap<>();

        // 遍历对象的所有属性
        for (Field field : obj.getClass().getDeclaredFields()) {
            // 允许访问私有属性
            field.setAccessible(true);
            String fieldName = field.getName();
            String kebabCaseName = StringUtils.camelToKebabCase(fieldName);

            Object value = field.get(obj);
            // 只将非空字段加入到Map中
            if (value != null && !value.toString().trim().isEmpty()) {
                map.put(kebabCaseName, value);
            }
        }

        return map;
    }

}
