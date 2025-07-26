package cn.iocoder.yudao.module.tools.controller.app.mentalTest.record.vo;

import lombok.Data;

import java.time.LocalDateTime;


/**
 * @author Lilia
 * @Description
 * @date 2025/7/26 06:29
 **/
@Data
public class AppTestRecordRespVO {



    private Long sessionId;


    private String testName;
    /**
     * 测试开始时间
     */
    private LocalDateTime testTime;

    /**
     * 提交时间
     */
    private LocalDateTime submittedTime;
    /**
     * 结果类型
     */
    private String resultType;
}
