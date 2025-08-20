package cn.iocoder.yudao.module.tools.service.games.fkdl;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.tools.controller.app.games.fkdl.vo.ToolsGamesPropsPageReqVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.fkdl.ToolsGamesPropsDO;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.jdljs.ToolsGamesAlchemyPropDO;
import cn.iocoder.yudao.module.tools.dal.mysql.games.fkdl.ToolsGamesPropsMapper;
import cn.iocoder.yudao.module.tools.dal.mysql.games.jdljs.ToolsGamesAlchemyPropMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.List;

/**
 * 道具物品（方块大陆） Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ToolsGamesPropsServiceImpl implements ToolsGamesPropsService {

    @Resource
    private ToolsGamesPropsMapper gamesPropsMapper;


    @Resource
    private ToolsGamesAlchemyPropMapper gamesAlchemyPropMapper;

    @Override
    public List<ToolsGamesPropsDO> getGamesPropsList(ToolsGamesPropsPageReqVO pageReqVO) {
        if("fkdl".equals(pageReqVO.getGame())){
            return gamesPropsMapper.selectList(
                    new LambdaQueryWrapperX<ToolsGamesPropsDO>()
                            .likeIfPresent(ToolsGamesPropsDO::getName, pageReqVO.getName())
                            .eqIfPresent(ToolsGamesPropsDO::getType, pageReqVO.getType())
                            .eqIfPresent(ToolsGamesPropsDO::getLevel, pageReqVO.getLevel())
                            .eqIfPresent(ToolsGamesPropsDO::getStatus, pageReqVO.getStatus())
                            .orderByAsc(ToolsGamesPropsDO::getColor, ToolsGamesPropsDO::getId)
            );
        }else if("jdljs".equals(pageReqVO.getGame())){
            List<ToolsGamesAlchemyPropDO> list = gamesAlchemyPropMapper.selectList(pageReqVO);
            return BeanUtils.toBean(list, ToolsGamesPropsDO.class);
        }
        return Collections.emptyList();
    }

}