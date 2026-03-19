package cn.iocoder.yudao.module.member.api.like.dto;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-28 7:30
 **/
@Data
public class MemberLikeDTO {

    private Long id;

    private Long userId;

    private Integer type;

    private Long dataId;
}
