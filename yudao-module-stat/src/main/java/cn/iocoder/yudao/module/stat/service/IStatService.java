package cn.iocoder.yudao.module.stat.service;


import cn.iocoder.yudao.framework.common.pojo.TreeNode;
import cn.iocoder.yudao.module.stat.core.IStatType;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/21 14:28
 **/
public interface IStatService {

    /**
     * 获取指定统计菜单类型
     *
     * @param typeId
     * @return
     */
    IStatType getStatType(String typeId);

    /**
     * 获取统计菜单类型列表
     */
    List<IStatType> getStatTypes();

    /**
     * 获取统计菜单树
     *
     * @return
     */
    List<TreeNode<String>> getStatMenuTree();
}
