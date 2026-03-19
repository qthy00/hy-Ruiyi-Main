package cn.iocoder.yudao.module.tools.service.games.fkdl;

import cn.iocoder.yudao.module.tools.controller.app.games.fkdl.vo.ToolsGamesPropsPageReqVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.fkdl.ToolsGamesPropsDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 道具物品（方块大陆） Service 接口
 *
 * @author Lilia
 */
public interface ToolsGamesPropsService {

    List<ToolsGamesPropsDO> getGamesPropsList(@Valid ToolsGamesPropsPageReqVO pageReqVO);
}