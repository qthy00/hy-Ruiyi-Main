package cn.iocoder.yudao.module.cms.dal;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import lombok.Data;
import org.springframework.boot.autoconfigure.info.ProjectInfoProperties;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/8 21:57
 **/
@Data
public class SortOrder {

    /**
     * 排序字段
     */
    private String column;

    /**
     * 升序/降序
     */
    private Sort.Direction direction;

    public SortOrder(String column, Sort.Direction direction) {
        this.column = column;
        this.direction = direction;
    }

    public static List<SortOrder> build (String sortStr) {
        if(StrUtils.isEmpty(sortStr)) return null;
        return StrUtils.splitToMap(sortStr, "@", "#")
                .entrySet()
                .stream()
                .map(e ->
                        Sort.Direction.fromOptionalString(e.getValue())
                                .map(direction -> new SortOrder(e.getKey(), direction))
                                .orElse(null))
                .filter(Objects::nonNull).toList();
    }
}
