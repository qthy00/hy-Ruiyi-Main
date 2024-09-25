package cn.iocoder.yudao.module.system.api.social.dto;

import lombok.Data;

/**
 * @author 好游-叶福东
 * @date 2024年04月12日 13:39
 *
 *  代码说明：
 *      1.微信公众号 JSAPI 签名 Response DTO
 *      2.
 */

@Data
public class SocialWxJsapiSignatureRespDTO {

    /**
     * 微信公众号的 appId
     */
    private String appId;
    /**
     * 匿名串
     */
    private String nonceStr;
    /**
     * 时间戳
     */
    private Long timestamp;
    /**
     * URL
     */
    private String url;
    /**
     * 签名
     */
    private String signature;

}
