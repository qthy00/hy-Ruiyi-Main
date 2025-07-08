package cn.iocoder.yudao.module.tools.service.games.props;

import jakarta.validation.*;
import cn.iocoder.yudao.module.tools.controller.admin.games.props.vo.*;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.props.ToolsGamesPropsDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.util.List;
import java.util.Set;

/**
 * 道具物品（方块大陆） Service 接口
 *
 * @author Lilia
 */
public interface ToolsGamesPropsService {

    /**
     * 创建道具物品（方块大陆）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Integer createGamesProps(@Valid ToolsGamesPropsSaveReqVO createReqVO);

    /**
     * 更新道具物品（方块大陆）
     *
     * @param updateReqVO 更新信息
     */
    void updateGamesProps(@Valid ToolsGamesPropsSaveReqVO updateReqVO);

    /**
     * 删除道具物品（方块大陆）
     *
     * @param id 编号
     */
    void deleteGamesProps(Integer id);

    /**
     * 获得道具物品（方块大陆）
     *
     * @param id 编号
     * @return 道具物品（方块大陆）
     */
    ToolsGamesPropsDO getGamesProps(Integer id);

    /**
     * 获得道具物品（方块大陆）分页
     *
     * @param pageReqVO 分页查询
     * @return 道具物品（方块大陆）分页
     */
    PageResult<ToolsGamesPropsDO> getGamesPropsPage(ToolsGamesPropsPageReqVO pageReqVO);

    List<ToolsGamesPropsDO> getGamesPropsList(@Valid ToolsGamesPropsPageReqVO pageReqVO);
    List<ToolsGamesPropsDO> getGamesPropsList(@Valid Set<Integer> propIds);
}