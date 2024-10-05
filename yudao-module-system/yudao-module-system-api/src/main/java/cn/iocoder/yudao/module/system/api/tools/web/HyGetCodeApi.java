package cn.iocoder.yudao.module.system.api.tools.web;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;


/**
 * @author hy-yfd
 * @date 2024/9/21 10:20
 * 代码说明：
 *  1。传递参数网页url，获取网页源码
 */

public interface HyGetCodeApi {
    String getCode(String url) throws Exception;
}
