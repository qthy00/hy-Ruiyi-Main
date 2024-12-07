package cn.iocoder.yudao.module.bbs.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * @author Lilia
 * @Description BBS 错误码枚举类
 * @date 2024-12-07 20:01
 **/

public interface ErrorCodeConstants {


    // ========== 论坛话题 6_001_001 ==========
    ErrorCode TOPIC_NOT_EXISTS = new ErrorCode(6_001_001, "论坛话题不存在");


    // ========== 帖子管理 6_002_001 ==========
    ErrorCode FORUM_POST_NOT_EXISTS = new ErrorCode(6_002_001, "论坛帖子不存在");



    // ========== 评论管理 6_003_001 ==========
    ErrorCode FORUM_COMMENT_NOT_EXISTS = new ErrorCode(6_003_001, "论坛评论不存在");
    ErrorCode REPLY_NOT_EXISTS = new ErrorCode(6_003_002, "论坛回复不存在");




}