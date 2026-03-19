package cn.iocoder.yudao.module.member.mq.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author Lilia
 * @Description
 * @date 2025/5/30 17:30
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberLikeMessage implements Serializable {

    private Long memberId;

    private String dataType;

    private Long dataId;

    private Integer voteType; // 1=赞, 2=踩, 0=撤销

    private String creator;

    private String updater;
}
