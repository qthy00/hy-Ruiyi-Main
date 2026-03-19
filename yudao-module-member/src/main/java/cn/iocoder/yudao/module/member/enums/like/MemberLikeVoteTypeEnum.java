package cn.iocoder.yudao.module.member.enums.like;

import lombok.Getter;

/**
 * @author Lilia
 * @Description 用户点赞点踩的类型枚举
 * @date 2025/5/28 23:22
 **/
@Getter
public enum MemberLikeVoteTypeEnum {

    UP(1),      // 点赞
    DOWN(2),    // 点踩
    CANCEL(0);  // 撤销投票

    private final int code;

    MemberLikeVoteTypeEnum(int code) {
        this.code = code;
    }

    public static MemberLikeVoteTypeEnum fromCode(int code) {
        for (MemberLikeVoteTypeEnum type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid vote type code: " + code);
    }
}
