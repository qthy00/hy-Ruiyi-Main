package cn.iocoder.yudao.framework.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * @author 好游-叶福东
 * @date 2024年04月12日 7:39
 *
 *  代码说明：
 *      1.文档地址
 *      2.---需完善---
 */


@Getter
@AllArgsConstructor
public enum DocumentEnum {

    REDIS_INSTALL("https://gitee.com/zhijiantianya/ruoyi-vue-pro/issues/I4VCSJ", "Redis 安装文档"),
    TENANT("https://qthy.cc/", "SaaS 多租户文档");

    private final String url;
    private final String memo;

}
