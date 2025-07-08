package cn.iocoder.yudao.module.tools.service.games.props;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.tools.controller.admin.games.props.vo.*;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.props.ToolsGamesPropsDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.tools.dal.mysql.games.props.ToolsGamesPropsMapper;

import java.util.List;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.tools.enums.ErrorCodeConstants.*;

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

    @Override
    public Integer createGamesProps(ToolsGamesPropsSaveReqVO createReqVO) {
        // 插入
        ToolsGamesPropsDO gamesProps = BeanUtils.toBean(createReqVO, ToolsGamesPropsDO.class);
        gamesPropsMapper.insert(gamesProps);
        // 返回
        return gamesProps.getId();
    }

    @Override
    public void updateGamesProps(ToolsGamesPropsSaveReqVO updateReqVO) {
        // 校验存在
        validateGamesPropsExists(updateReqVO.getId());
        // 更新
        ToolsGamesPropsDO updateObj = BeanUtils.toBean(updateReqVO, ToolsGamesPropsDO.class);
        gamesPropsMapper.updateById(updateObj);
    }

    @Override
    public void deleteGamesProps(Integer id) {
        // 校验存在
        validateGamesPropsExists(id);
        // 删除
        gamesPropsMapper.deleteById(id);
    }

    private void validateGamesPropsExists(Integer id) {
        if (gamesPropsMapper.selectById(id) == null) {
            throw exception(GAMES_PROPS_NOT_EXISTS);
        }
    }

    @Override
    public ToolsGamesPropsDO getGamesProps(Integer id) {
        return gamesPropsMapper.selectById(id);
    }

    @Override
    public PageResult<ToolsGamesPropsDO> getGamesPropsPage(ToolsGamesPropsPageReqVO pageReqVO) {
        return gamesPropsMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ToolsGamesPropsDO> getGamesPropsList(ToolsGamesPropsPageReqVO pageReqVO) {
        return gamesPropsMapper.selectList(
                new LambdaQueryWrapperX<ToolsGamesPropsDO>()
                        .likeIfPresent(ToolsGamesPropsDO::getName, pageReqVO.getName())
                        .eqIfPresent(ToolsGamesPropsDO::getType, pageReqVO.getType())
                        .eqIfPresent(ToolsGamesPropsDO::getLevel, pageReqVO.getLevel())
                        .eqIfPresent(ToolsGamesPropsDO::getStatus, pageReqVO.getStatus())
                        .orderByAsc(ToolsGamesPropsDO::getColor, ToolsGamesPropsDO::getId)
        );
    }

    @Override
    public List<ToolsGamesPropsDO> getGamesPropsList(Set<Integer> propIds) {
        return gamesPropsMapper.selectList(ToolsGamesPropsDO::getId, propIds);
    }

}