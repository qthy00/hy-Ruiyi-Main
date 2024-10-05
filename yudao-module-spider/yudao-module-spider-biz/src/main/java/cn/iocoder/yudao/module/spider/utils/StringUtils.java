package cn.iocoder.yudao.module.spider.utils;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.hutool.json.ObjectMapper;

import java.util.HashMap;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-04 13:06
 **/
public class StringUtils {

    public static JSONObject convertJsonToObject(String str) {
        if(str == null) {
            return null;
        }
        try {
            // 反转义 SQL 相关的特殊字符
            // 将转义的单引号恢复为原始单引号
            String unescapedString = str.replace("\\'", "'");
            // 将转义的反斜杠恢复为原始反斜杠
            unescapedString = unescapedString.replace("\\\\", "\\");

            // 使用 Hutool 的 JSONUtil 解析为 JSONObject
            return JSONUtil.parseObj(unescapedString);
        } catch (Exception e) {
            System.err.println("JSON 解析失败: " + e.getMessage());
            // 返回空的 Map 对象
            return new  JSONObject();
        }
    }

}
