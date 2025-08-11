package cn.iocoder.yudao.module.member.enums.like;

import lombok.Getter;

/**
 * @author Lilia
 * @Description 被点赞点踩投票的对象类型
 * @date 2025/5/28 23:24
 **/
@Getter
public enum MemberLikeDataTypeEnum {

    COMMENT("comment"),                 // 评论（通用）
    CMS_CONTENT("cms_content"),         // CMS内容
    CMS_COMMENT("cms_comment"),         // 评论（CMS通用）
    CMS_COMMENT_REPLY("cms_reply"),         // 评论回复（CMS通用）
    PRODUCT_REVIEW("product_review"),   // 商品评价（商城）
    POST("post"),                       // 帖子（BBS）
    POST_COMMENT("post_comment"),       // 帖子评论（BBS）
    POST_COMMENT_REPLY("post_reply"),       // 帖子评论回复（BBS）
    ANSWER("answer"),                   // 问答系统回答
    VIDEO("video");                     // 视频（如短视频模块）

    private final String code;

    MemberLikeDataTypeEnum(String code) {
        this.code = code;
    }

    public static MemberLikeDataTypeEnum fromCode(String code) {
        for (MemberLikeDataTypeEnum type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的数据类型: " + code);
    }
}
