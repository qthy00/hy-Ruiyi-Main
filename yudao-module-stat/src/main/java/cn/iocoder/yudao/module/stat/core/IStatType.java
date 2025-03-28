package cn.iocoder.yudao.module.stat.core;

import java.util.List;

/**
 * @author Lilia
 * @Description 统计类型 每一个统计类型对应一种统计数据的存储及展示，前端根据统计类型进行分类展示
 * @date 2025/3/21 14:24
 **/
public interface IStatType {

    /**
     * 统计菜单树
     */
    List<StatMenu> getStatMenus();
}
