package cn.iocoder.yudao.module.tools.service.games.formula;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.tools.controller.admin.games.formula.vo.ToolsGamesFormulaPageReqVO;
import cn.iocoder.yudao.module.tools.controller.admin.games.formula.vo.ToolsGamesFormulaSaveReqVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.apache.catalina.LifecycleState;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.tools.dal.dataobject.games.formula.ToolsGamesFormulaDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.tools.dal.mysql.games.formula.ToolsGamesFormulaMapper;

import java.awt.*;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.tools.enums.ErrorCodeConstants.*;

/**
 * 方块大陆-合成公式 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ToolsGamesFormulaServiceImpl implements ToolsGamesFormulaService {

    @Resource
    private ToolsGamesFormulaMapper gamesFormulaMapper;

    @Override
    public Integer createGamesFormula(ToolsGamesFormulaSaveReqVO createReqVO) {
        // 插入
        ToolsGamesFormulaDO gamesFormula = BeanUtils.toBean(createReqVO, ToolsGamesFormulaDO.class);
        validateUnique(createReqVO);

        gamesFormula.setIsExamine(1);
        gamesFormulaMapper.insert(gamesFormula);
        // 返回
        return gamesFormula.getId();
    }


    @Override
    public void deleteGamesFormula(Integer id) {
        // 校验存在
        validateGamesFormulaExists(id);
        // 删除
        gamesFormulaMapper.deleteById(id);
    }

    private void validateGamesFormulaExists(Integer id) {
        if (gamesFormulaMapper.selectById(id) == null) {
            throw exception(GAMES_FORMULA_NOT_EXISTS);
        }
    }

    private void validateUnique(ToolsGamesFormulaSaveReqVO createReqVO) {
        Integer idA = createReqVO.getPropaId();
        Integer idB = createReqVO.getPropbId();
        ToolsGamesFormulaDO existing = gamesFormulaMapper.selectOne(
                new LambdaQueryWrapperX<ToolsGamesFormulaDO>()
                        .and(wrapper -> wrapper
                                .eq(ToolsGamesFormulaDO::getPropaId, idA)
                                .eq(ToolsGamesFormulaDO::getPropbId, idB))
                        .or(wrapper -> wrapper
                                .eq(ToolsGamesFormulaDO::getPropaId, idB)
                                .eq(ToolsGamesFormulaDO::getPropbId, idA))
                        .eq(ToolsGamesFormulaDO::getResultId, createReqVO.getResultId())
                        .eq(ToolsGamesFormulaDO::getPercentage, createReqVO.getPercentage())

        );
        if(existing != null){
            throw exception(GAMES_FORMULA_EXISTS);
        }

    }

    @Override
    public ToolsGamesFormulaDO getGamesFormula(Integer id) {
        return gamesFormulaMapper.selectById(id);
    }

    @Override
    public PageResult<ToolsGamesFormulaDO> getGamesFormulaPage(ToolsGamesFormulaPageReqVO pageReqVO) {
        return gamesFormulaMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ToolsGamesFormulaDO> getByUnorderedFields(Integer idA, Integer idB) {
        return gamesFormulaMapper.selectList(
                new LambdaQueryWrapperX<ToolsGamesFormulaDO>()
                        .and(wrapper -> wrapper
                                .eq(ToolsGamesFormulaDO::getPropaId, idA)
                                .eq(ToolsGamesFormulaDO::getPropbId, idB))
                        .or(wrapper -> wrapper
                                .eq(ToolsGamesFormulaDO::getPropaId, idB)
                                .eq(ToolsGamesFormulaDO::getPropbId, idA))
                        .orderByDesc(ToolsGamesFormulaDO::getPercentage)
        );
    }

    @Override
    public List<ToolsGamesFormulaDO> getGamesFormulaListByResultId(Integer resultId) {
        return gamesFormulaMapper.selectList(
                new LambdaQueryWrapperX<ToolsGamesFormulaDO>()
                        .eq(ToolsGamesFormulaDO::getResultId, resultId)
                        .orderByDesc(ToolsGamesFormulaDO::getPercentage)
        );
    }

}