package cn.iocoder.yudao.framework.common.util.number;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.validation.ValidationUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 数字的工具类，补全 {@link cn.hutool.core.util.NumberUtil} 的功能
 *
 * @author 芋道源码
 */
public class NumberUtils {

    public static Long parseLong(String str) {
        if (StrUtil.isBlank(str)) {
            return null;
        }
        try {
            return Long.valueOf(str);
        } catch (NumberFormatException | NullPointerException e) {
            return null;
        }
    }

    public static Integer parseInt(String str) {
        return StrUtil.isNotEmpty(str) ? Integer.valueOf(str) : null;
    }

    public static boolean isAllNumber(List<String> values) {
        if (CollUtil.isEmpty(values)) {
            return false;
        }
        for (String value : values) {
            if (!NumberUtil.isNumber(value)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 通过经纬度获取地球上两点之间的距离
     *
     * 参考 <<a href="https://gitee.com/dromara/hutool/blob/1caabb586b1f95aec66a21d039c5695df5e0f4c1/hutool-core/src/main/java/cn/hutool/core/util/DistanceUtil.java">DistanceUtil</a>> 实现，目前它已经被 hutool 删除
     *
     * @param lat1 经度1
     * @param lng1 纬度1
     * @param lat2 经度2
     * @param lng2 纬度2
     * @return 距离，单位：千米
     */
    public static double getDistance(double lat1, double lng1, double lat2, double lng2) {
        double radLat1 = lat1 * Math.PI / 180.0;
        double radLat2 = lat2 * Math.PI / 180.0;
        double a = radLat1 - radLat2;
        double b = lng1 * Math.PI / 180.0 - lng2 * Math.PI / 180.0;
        double distance = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2)
                + Math.cos(radLat1) * Math.cos(radLat2)
                * Math.pow(Math.sin(b / 2), 2)));
        distance = distance * 6378.137;
        distance = Math.round(distance * 10000d) / 10000d;
        return distance;
    }

    /**
     * 提供精确的乘法运算
     *
     * 和 hutool {@link NumberUtil#mul(BigDecimal...)} 的差别是，如果存在 null，则返回 null
     *
     * @param values 多个被乘值
     * @return 积
     */
    public static BigDecimal mul(BigDecimal... values) {
        for (BigDecimal value : values) {
            if (value == null) {
                return null;
            }
        }
        return NumberUtil.mul(values);
    }


    /**
     * 数字转二进制高位数组
     *
     * @param num
     * @return
     */
    public static ArrayList<Integer> getBinaryList(int num) {
        ArrayList<Integer> list = new ArrayList<Integer>();
        String binStr = Integer.toBinaryString(num);
        for (int i = 0; i < binStr.length(); i++) {
            if (binStr.charAt(i) == '1') {
                int intpow = (int) Math.pow(2, binStr.length() - i - 1);
                list.add(intpow);
            }
        }
        return list;
    }

    public static String maskMobile(String mobile) {
        if (!ValidationUtils.isMobile(mobile)) {
            return mobile;
        }

        // 去除国家码前缀，仅处理纯手机号部分
        String prefix = "";
        String pureMobile = mobile;

        if (mobile.startsWith("+86")) {
            prefix = "+86";
            pureMobile = mobile.substring(3);
        } else if (mobile.startsWith("0086")) {
            prefix = "0086";
            pureMobile = mobile.substring(4);
        }

        // 确保纯手机号部分是11位
        if (pureMobile.length() != 11) {
            return mobile; // 返回原始字符串，避免格式错误
        }

        // 构造脱敏手机号
        return prefix +
                pureMobile.substring(0, 3) +
                "****" +
                pureMobile.substring(7, 11);
    }


    public static String maskEmail(String email) {
        if (!ValidationUtils.isEmail(email)) {
            return email;
        }

        // 获取@符号的位置
        int atIndex = email.indexOf("@");

        // 获取邮箱前缀
        String prefix = email.substring(0, atIndex);

        // 获取邮箱后缀
        String suffix = email.substring(atIndex);

        // 获取邮箱前缀中的第一个字符
        char firstChar = prefix.charAt(0);

        // 获取邮箱前缀中的最后一个字符
        char lastChar = prefix.charAt(prefix.length() - 1);
        return firstChar + "***" + lastChar + suffix;
    }


}
