package cn.iocoder.yudao.module.swap.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsContentDTO;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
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
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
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

    @Resource
    private MemberUserApi memberUserApi;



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
    public PageResult<SwapOrderDO> getOrderPage(SwapOrderPageReqVO reqVO) {
        // 根据用户查询条件构建用户编号列表
        Set<Long> userIds = buildQueryConditionUserIds(reqVO);
        return orderMapper.selectPage(reqVO, userIds);
    }

    private Set<Long> buildQueryConditionUserIds(SwapOrderPageReqVO reqVO) {
        // 获得 userId 相关的查询
        Set<Long> userIds = new HashSet<>();
        if (StrUtil.isNotEmpty(reqVO.getUserMobile())) {
            MemberUserRespDTO user = memberUserApi.getUserByMobile(reqVO.getUserMobile());
            if (user == null) { // 没查询到用户，说明肯定也没他的订单
                return null;
            }
            userIds.add(user.getId());
        }
        if (StrUtil.isNotEmpty(reqVO.getUserNickname())) {
            List<MemberUserRespDTO> users = memberUserApi.getUserListByNickname(reqVO.getUserNickname());
            if (CollUtil.isEmpty(users)) { // 没查询到用户，说明肯定也没他的订单
                return null;
            }
            userIds.addAll(convertSet(users, MemberUserRespDTO::getId));
        }
        return userIds;
    }

    @Override
    public PageResult<SwapOrderDO> getOrderPageByUserId(AppSwapOrderPageReqVO pageReqVO) {
        return orderMapper.selectPageByUserId(pageReqVO);
    }



}