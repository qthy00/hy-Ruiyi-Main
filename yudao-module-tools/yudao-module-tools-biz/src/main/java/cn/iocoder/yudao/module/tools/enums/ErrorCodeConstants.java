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



    // ========== zip压缩包 - 解密 1_040_003_001 ==========
    ErrorCode ZIP_DECRYPT_NOT_EXISTS = new ErrorCode(1_040_003_001, "暂无该压缩包的密码记录");
    ErrorCode ZIP_DECRYPT_PASSWORD_NOT_EXISTS = new ErrorCode(1_040_003_002, "当前查询的密码记录不存在");
    ErrorCode ZIP_DECRYPT_PASSWORD_EXISTS = new ErrorCode(1_040_003_003, "该密码已添加，无需重复提交");
    ErrorCode ZIP_DECRYPT_PASSWORD_UPLOAD_LIMIT = new ErrorCode(1_040_003_004, "今日上传次数已达上限，请明日再试");
    ErrorCode ZIP_DECRYPT_PASSWORD_MARK_LIMIT = new ErrorCode(1_040_003_004, "今日标记次数已达上限，请明日再试");
    ErrorCode ZIP_DECRYPT_PASSWORD_UPLOAD_LIMIT_PER_ZIP = new ErrorCode(1_040_003_005, "对同一压缩包每日最多上传2个密码");
    ErrorCode ZIP_DECRYPT_PASSWORD_UPLOAD_NOT_APPROPRIATE= new ErrorCode(1_040_003_006, "密码包含不适当内容，请修改后重试");
    ErrorCode ZIP_DECRYPT_PASSWORD_MARK_MODIFIED_LIMIT = new ErrorCode(1_040_003_006, "您已标记过该密码，24小时内只能修改一次");

}
