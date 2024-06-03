package cn.iocoder.yudao.module.cms.utils;

import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2024-06-01 22:57
 **/
@Component
public class StringFunc {


    public static String cleanBrackets(String input) {
        if (input.startsWith("[") && input.endsWith("]")) {
            input = input.substring(1, input.length() - 1);
        }
        return input;
    }
}
