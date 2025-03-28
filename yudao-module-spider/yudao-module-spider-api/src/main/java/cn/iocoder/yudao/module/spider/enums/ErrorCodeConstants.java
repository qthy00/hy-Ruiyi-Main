package cn.iocoder.yudao.module.spider.enums;
import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-04 15:28
 **/
public interface ErrorCodeConstants {


    // ========== 任务列表  4_001_001 ==========
    ErrorCode TASK_LIST_NOT_EXISTS = new ErrorCode(4_001_001, "任务列表不存在");

    // ========== 任务测试  4_002_001==========
    ErrorCode TEST_URL_NOT_EXISTS = new ErrorCode(4_002_001, "测试地址不能为空");
    ErrorCode TEST_URL_ACCESS_DENIED = new ErrorCode(4_002_002, "测试地址无法正常访问");
    ErrorCode TEST_RULE_NOT_EXISTS = new ErrorCode(4_002_002, "采集结果处理流程不能为空");

    // ========== 任务发布  4_003_001==========
    ErrorCode PUBLISH_NOT_EXISTS = new ErrorCode(4_003_001, "采集结果处理流程不能为空");

    // ========== 采集记录  4_004_001==========
    ErrorCode TASK_LOG_NOT_EXISTS = new ErrorCode(4_004_001, "采集记录不存在");
}
