package cn.iocoder.yudao.module.system.api.errorcode.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author 好游-叶福东
 * @date 2024年04月12日 13:47
 *
 *  代码说明：
 *      1.错误码的 Response DTO
 *      2.
 */

@Data
public class ErrorCodeRespDTO {

    /**
     * 错误码编码
     */
    private Integer code;
    /**
     * 错误码错误提示
     */
    private String message;
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}
