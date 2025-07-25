package cn.iocoder.yudao.module.swap.service.order;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsContentDTO;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.pay.api.order.PayOrderApi;
import cn.iocoder.yudao.module.pay.api.order.dto.PayOrderRespDTO;
import cn.iocoder.yudao.module.pay.enums.order.PayOrderStatusEnum;
import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderPageReqVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import cn.iocoder.yudao.module.swap.controller.admin.order.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.swap.dal.mysql.order.SwapOrderMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.swap.enums.ErrorCodeConstants.*;

/**
 * Swap交易订单 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@Slf4j
public class SwapOrderServiceImpl implements SwapOrderService {

    @Resource
    private SwapOrderMapper orderMapper;

    @Resource
    private CmsContentApi cmsContentApi;

    @Resource
    private PayOrderApi payOrderApi;

    /**
     * 验证字符串是否符合指定格式：O + yyyyMMddHHmmss
     *
     * @param input 需要验证的字符串
     * @return 如果符合格式返回true，否则返回false
     */
    public static boolean isValidNoFormat(String input) {
        if (input == null) {
            return false;
        }
        // 检查是否以'O'开头
        if (input.charAt(0) != 'O') {
            return false;
        }
        // 检查剩余字符是否都是数字
        for (int i = 1; i < input.length(); i++) {
            if (!Character.isDigit(input.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Long createOrder(SwapOrderSaveReqVO createReqVO) {
        // 插入
        SwapOrderDO order = BeanUtils.toBean(createReqVO, SwapOrderDO.class);
        orderMapper.insert(order);
        // 返回
        return order.getId();
    }

    @Override
    public void updateOrder(SwapOrderSaveReqVO updateReqVO) {
        // 校验存在
        validateOrderExists(updateReqVO.getId());
        // 更新
        SwapOrderDO updateObj = BeanUtils.toBean(updateReqVO, SwapOrderDO.class);
        orderMapper.updateById(updateObj);
    }

    @Override
    public void deleteOrder(Long id) {
        // 校验存在
        validateOrderExists(id);
        // 删除
        orderMapper.deleteById(id);
    }

    private void validateOrderExists(Long id) {
        if (orderMapper.selectById(id) == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
    }

    @Override
    public SwapOrderDO getOrder(Long id) {
        return orderMapper.selectById(id);
    }

    @Override
    public SwapOrderDO getOrder(Long userId, Long id) {
        SwapOrderDO order = orderMapper.selectById(id);
        if(order != null && ObjectUtil.notEqual(order.getUserId(), userId)) {
            return null;
        }
        return order;
    }

    @Override
    public PageResult<SwapOrderDO> getOrderPage(SwapOrderPageReqVO pageReqVO) {
        return orderMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<SwapOrderDO> getOrderPageByUserId(AppSwapOrderPageReqVO pageReqVO) {
        if (isValidNoFormat(pageReqVO.getKeyword())) {
            pageReqVO.setNo(pageReqVO.getKeyword());
        } else {
            // 根据工具名称查询符合条件的工具Ids
            List<CmsToolsDTO> list = cmsContentApi.getToolsListBySiteIdAndName(pageReqVO.getSiteId(), pageReqVO.getKeyword());
            Set<Long> itemIds = list.stream().map(CmsToolsDTO::getContentId).collect(Collectors.toSet());
            pageReqVO.setItemIds(itemIds);
        }
        PageResult<SwapOrderDO> page = orderMapper.selectPageByUserId(pageReqVO);
        if (page.getList().isEmpty()) {
            return page;
        }

        Set<Long> itemIds = page.getList().stream().map(SwapOrderDO::getItemId).collect(Collectors.toSet());
        List<CmsContentDTO> list = cmsContentApi.getContentListByIds(itemIds);
        Map<Long, CmsContentDTO> itemMap = list.stream().
                collect(Collectors.toMap(CmsContentDTO::getId, item -> item));

        for (SwapOrderDO order : page.getList()) {
            CmsContentDTO item = itemMap.get(order.getItemId());
            order.setSubject(item.getTitle());
            order.setSubjectLogo(item.getImages().getFirst());
        }

        return page;
    }



}