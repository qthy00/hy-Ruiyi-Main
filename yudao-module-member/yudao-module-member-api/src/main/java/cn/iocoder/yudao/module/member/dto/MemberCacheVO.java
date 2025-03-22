package cn.iocoder.yudao.module.member.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 09:52
 **/
@Data
public class MemberCacheVO {

    private Long memberId;

    private String displayName;

    private String cover;

    private String avatar;

    private String slogan;

    private Map<String, Integer> stat = new HashMap<>();

    private List<MemberMenuVO> menus = new ArrayList<>();
}
