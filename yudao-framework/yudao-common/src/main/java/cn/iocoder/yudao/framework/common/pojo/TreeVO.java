package cn.iocoder.yudao.framework.common.pojo;

import cn.iocoder.yudao.framework.common.enums.TreeExpandMode;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/21 14:33
 **/
@Data
@NoArgsConstructor
public class TreeVO<T> {

    public static final TreeVO<?> EMPTY = TreeVO.newInstance("", List.of());

    private String rootName;

    private List<TreeNode<T>> treeNodes;

    private TreeExpandMode expandMode = TreeExpandMode.Normal;

    public TreeVO(String rootName, List<TreeNode<T>> treeNodes) {
        this.rootName = rootName;
        this.treeNodes = treeNodes;
    }

    public TreeVO(String rootName, List<TreeNode<T>> treeNodes, TreeExpandMode expandMode) {
        this.rootName = rootName;
        this.treeNodes = treeNodes;
        this.expandMode = expandMode;
    }

    public static <T> TreeVO<T> newInstance(String rootName, List<TreeNode<T>> treeNodes) {
        return new TreeVO<T>(rootName, treeNodes);
    }

    public static <T> TreeVO<T> newInstance(String rootName, List<TreeNode<T>> treeNodes, TreeExpandMode expandMode) {
        return new TreeVO<T>(rootName, treeNodes, expandMode);
    }
}
