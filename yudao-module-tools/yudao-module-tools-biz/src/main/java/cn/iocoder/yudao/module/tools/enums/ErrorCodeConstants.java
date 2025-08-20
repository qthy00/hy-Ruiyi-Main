package cn.iocoder.yudao.module.tools.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/1 03:37
 **/
public interface ErrorCodeConstants {
    // ========== 道具物品（方块大陆） 1_040_001_000 ==========
    ErrorCode GAMES_PROPS_NOT_EXISTS = new ErrorCode(1_040_001_001, "道具物品（方块大陆）记录不存在");
    ErrorCode GAMES_FORMULA_NOT_EXISTS = new ErrorCode(1_040_001_002, "合成公式（方块大陆）记录不存在");
    ErrorCode GAMES_FORMULA_EXISTS = new ErrorCode(1_040_001_003, "该合成公式已存在");

    ErrorCode GAMES_ALCHEMY_PROP_NOT_EXISTS = new ErrorCode(1_040_001_004, "简单的炼金术-道具物品不存在");
    ErrorCode GAMES_ALCHEMY_FORMULA_NOT_EXISTS = new ErrorCode(1_040_001_005, "简单的炼金术-合成公式不存在");





    ErrorCode TEST_SESSION_NOT_EXISTS = new ErrorCode(1_040_002_001, "测试记录不存在");
    ErrorCode TEST_QUESTIONNAIRE_PASS_FAILED = new ErrorCode(1_040_002_002, "问卷解析失败");
    ErrorCode TEST_QUESTIONNAIRE_NOT_EXISTS = new ErrorCode(1_040_002_003, "当前测试问卷不存在，请换一个测试");
    ErrorCode TEST_QUESTIONNAIRE_RESULT_NOT_EXISTS = new ErrorCode(1_040_002_004, "系统错误，请联系管理员");

}
