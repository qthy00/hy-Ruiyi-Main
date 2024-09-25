package cn.iocoder.yudao.module.system.api.social.dto;

import lombok.Data;

/**
 * @author 好游-叶福东
 * @date 2024年04月12日 13:39
 *
 *  代码说明：
 *      1.微信小程序的手机信息 Response DTO
 *      2.
 */

@Data
public class SocialWxPhoneNumberInfoRespDTO {

    /**
     * 用户绑定的手机号（国外手机号会有区号）
     */
    private String phoneNumber;

    /**
     * 没有区号的手机号
     */
    private String purePhoneNumber;
    /**
     * 区号
     */
    private String countryCode;

}
