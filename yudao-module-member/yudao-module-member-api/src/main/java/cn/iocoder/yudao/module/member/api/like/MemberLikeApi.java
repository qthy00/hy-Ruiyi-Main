package cn.iocoder.yudao.module.member.api.like;

import java.lang.reflect.Type;

/**
 * @author Lilia
 * @Description  用户点赞记录的 API 接口
 * @date 2024-12-19 17:21
 **/
public interface MemberLikeApi {
    /**
     * 点赞
     *
     * @param type 类型
     * @param dataId 帖子id
     */
    void addLike(Long dataId, Integer type);

    /**
     * 取消点赞
     *
     * @param type 类型
     * @param dataId 帖子id
     */
    void removeLike(Long dataId, Integer type);
}
