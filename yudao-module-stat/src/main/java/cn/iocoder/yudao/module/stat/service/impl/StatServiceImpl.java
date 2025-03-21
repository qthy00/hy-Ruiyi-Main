package cn.iocoder.yudao.module.stat.service.impl;

import cn.iocoder.yudao.framework.common.pojo.TreeNode;
import cn.iocoder.yudao.module.stat.core.IStatType;
import cn.iocoder.yudao.module.stat.core.StatMenu;
import cn.iocoder.yudao.module.stat.service.IStatService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.stat.enums.ErrorCodeConstants.UNSUPPORTED_STAT_TYPE;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/21 14:29
 **/
@Service
@RequiredArgsConstructor
public class StatServiceImpl implements IStatService {

    private final Map<String, IStatType> statTypeMap;

    @Override
    public IStatType getStatType(String typeId) {
        IStatType statType = this.statTypeMap.get(typeId);
        if(statType == null){
            throw exception(UNSUPPORTED_STAT_TYPE, typeId);
        }
        return statType;
    }

    @Override
    public List<IStatType> getStatTypes() {
        return this.statTypeMap.values().stream().toList();
    }

    @Override
    public List<TreeNode<String>> getStatMenuTree() {
        List<StatMenu> menus = new ArrayList<>();
        this.statTypeMap.values().forEach(st -> menus.addAll(st.getStatMenus()));
        menus.sort(Comparator.comparingInt(StatMenu::sort));
        List<TreeNode<String>> list = menus
                .stream()
                .map(m -> new TreeNode<>(m.menuId(), m.parentId(), m.name(), StringUtils.isEmpty(m.parentId())))
                .toList();
        return TreeNode.build(list);
    }
}
