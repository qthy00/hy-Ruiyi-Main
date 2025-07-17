package cn.iocoder.yudao.module.swap.service.aftersale;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.swap.controller.admin.aftersale.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersale.SwapAfterSaleDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.swap.dal.mysql.aftersale.SwapAfterSaleMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.swap.enums.ErrorCodeConstants.*;

/**
 * 售后订单 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SwapAfterSaleServiceImpl implements SwapAfterSaleService {

    @Resource
    private SwapAfterSaleMapper swapAfterSaleMapper;

    @Override
    public Long createAfterSale(SwapAfterSaleSaveReqVO createReqVO) {
        // 插入
        SwapAfterSaleDO afterSale = BeanUtils.toBean(createReqVO, SwapAfterSaleDO.class);
        swapAfterSaleMapper.insert(afterSale);
        // 返回
        return afterSale.getId();
    }

    @Override
    public void updateAfterSale(SwapAfterSaleSaveReqVO updateReqVO) {
        // 校验存在
        validateAfterSaleExists(updateReqVO.getId());
        // 更新
        SwapAfterSaleDO updateObj = BeanUtils.toBean(updateReqVO, SwapAfterSaleDO.class);
        swapAfterSaleMapper.updateById(updateObj);
    }

    @Override
    public void deleteAfterSale(Long id) {
        // 校验存在
        validateAfterSaleExists(id);
        // 删除
        swapAfterSaleMapper.deleteById(id);
    }

    private void validateAfterSaleExists(Long id) {
        if (swapAfterSaleMapper.selectById(id) == null) {
            throw exception(AFTER_SALE_NOT_EXISTS);
        }
    }

    @Override
    public SwapAfterSaleDO getAfterSale(Long id) {
        return swapAfterSaleMapper.selectById(id);
    }

    @Override
    public PageResult<SwapAfterSaleDO> getAfterSalePage(SwapAfterSalePageReqVO pageReqVO) {
        return swapAfterSaleMapper.selectPage(pageReqVO);
    }

}