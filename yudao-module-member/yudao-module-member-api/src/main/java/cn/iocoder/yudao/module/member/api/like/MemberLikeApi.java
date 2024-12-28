package cn.iocoder.yudao.module.member.api.like;

import cn.iocoder.yudao.module.member.api.like.dto.MemberLikeDTO;

import java.lang.reflect.Type;
import java.util.List;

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

    /**
     * 查询状态
     *
     * @param type 类型
     * @param userId 用户ID
     */
    List<MemberLikeDTO> getLikeStatus(List<Integer> type, Long userId);


}
