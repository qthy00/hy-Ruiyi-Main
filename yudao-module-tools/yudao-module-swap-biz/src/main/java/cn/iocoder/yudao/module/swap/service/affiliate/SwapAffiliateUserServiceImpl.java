package cn.iocoder.yudao.module.swap.service.affiliate;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.mybatis.core.util.MyBatisUtils;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.user.AffiliateUserUpdateEnabledReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.user.SwapAffiliateUserPageReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.user.SwapAffiliateUserSaveReqVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.AppAffiliateUserChildSummaryPageReqVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.AppAffiliateUserChildSummaryRespVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.AppSwapAffiliateUserSaveReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.config.SwapConfigDO;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateEnabledConditionEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordBizTypeEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordStatusEnum;
import cn.iocoder.yudao.module.swap.service.config.SwapConfigService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateUserDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import cn.iocoder.yudao.module.swap.dal.mysql.affiliate.SwapAffiliateUserMapper;

import java.time.LocalDateTime;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMapByFilter;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.CONTENT_TOOL_NOT_EXISTS;
import static cn.iocoder.yudao.module.swap.enums.ErrorCodeConstants.*;

/**
 * 分销用户 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SwapAffiliateUserServiceImpl implements SwapAffiliateUserService {

    @Resource
    private SwapAffiliateUserMapper affiliateUserMapper;

    @Resource
    private SwapConfigService swapConfigService;

    @Resource
    private MemberUserApi memberUserApi;

    @Resource
    private CmsContentApi cmsContentApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAffiliateUser(SwapAffiliateUserSaveReqVO createReqVO) {
        // 1.1 校验分销用户是否已存在
        SwapAffiliateUserDO affiliateUser = affiliateUserMapper.selectById(createReqVO.getUserId());
        if (affiliateUser != null) {
            throw exception(AFFILIATE_CREATE_USER_EXISTS);
        }
        // 1.2 校验是否能绑定用户
        affiliateUser = new SwapAffiliateUserDO()
                .setSiteId(createReqVO.getSiteId())
                .setId(createReqVO.getUserId())
                .setBindUserId(createReqVO.getBindUserId())
                .setBindUserTime(LocalDateTime.now())
                .setBrokerageTime(LocalDateTime.now());
        validateCanBindUser(affiliateUser, createReqVO.getBindUserId(), createReqVO.getSiteId());
        // 插入
        affiliateUserMapper.insert(affiliateUser);
        // 返回
        return affiliateUser.getId();
    }

    @Override
    public void bindAffiliateUser(AppSwapAffiliateUserSaveReqVO createReqVO) {
        SwapAffiliateUserDO affiliateUser = affiliateUserMapper.selectById(createReqVO.getUserId());
        if (affiliateUser != null) {
           return;
        }
        affiliateUser = new SwapAffiliateUserDO()
                .setSiteId(createReqVO.getSiteId())
                .setId(createReqVO.getUserId())
                .setBindUserId(createReqVO.getBindUserId())
                .setBindUserTime(LocalDateTime.now())
                .setBrokerageTime(LocalDateTime.now());

        validateCanBindUser(affiliateUser, createReqVO.getBindUserId(), createReqVO.getSiteId());

        CmsToolsDTO tool = cmsContentApi.getToolsBySeries(createReqVO.getToolsSeries());
        if(tool == null) {
            throw exception(CONTENT_TOOL_NOT_EXISTS);
        }
        affiliateUser.setItemId(tool.getContentId());
        // 插入
        affiliateUserMapper.insert(affiliateUser);
    }

    private void validateCanBindUser(SwapAffiliateUserDO user, Long bindUserId, Long siteId) {
        // 1.1 校验推广人是否存在
        if(bindUserId != null){
            MemberUserRespDTO bindUserInfo = memberUserApi.getUser(bindUserId);
            if (bindUserInfo == null) {
                throw exception(AFFILIATE_USER_NOT_EXISTS);
            }
        }
        // 1.2 校验要绑定的用户有无推广资格
        SwapAffiliateUserDO bindUser = getOrCreateBrokerageUser(bindUserId, siteId);
        if (bindUser == null || BooleanUtil.isFalse(bindUser.getBrokerageEnabled())) {
            throw exception(AFFILIATE_BIND_USER_NOT_ENABLED);
        }

        // 2. 校验绑定自己
        if (Objects.equals(user.getId(), bindUserId)) {
            throw exception(AFFILIATE_BIND_SELF);
        }

        // 3. 下级不能绑定自己的上级
        for (int i = 0; i <= Short.MAX_VALUE; i++) {
            if (Objects.equals(bindUser.getBindUserId(), user.getId())) {
                throw exception(AFFILIATE_BIND_LOOP);
            }
            bindUser = getAffiliateUser(bindUser.getBindUserId());
            // 找到根节点，结束循环
            if (bindUser == null || bindUser.getBindUserId() == null) {
                break;
            }
        }
    }

    @Override
    public SwapAffiliateUserDO getOrCreateBrokerageUser(Long id, Long siteId) {
        SwapAffiliateUserDO brokerageUser = affiliateUserMapper.selectById(id);
        // 特殊：人人分销的情况下，如果分销人为空则创建分销人
        if (brokerageUser == null && ObjUtil.equal(AffiliateEnabledConditionEnum.ALL.getCondition(),
                swapConfigService.getTradeConfig(siteId).getBrokerageEnabledCondition())) {
            brokerageUser = new SwapAffiliateUserDO()
                    .setId(id)
                    .setSiteId(siteId)
                    .setBrokerageEnabled(true)
                    .setBrokeragePrice(0)
                    .setBrokerageTime(LocalDateTime.now())
                    .setFrozenPrice(0);
            affiliateUserMapper.insert(brokerageUser);
        }
        return brokerageUser;
    }



    private SwapAffiliateUserDO validateAffiliateUserExists(Long id) {
        SwapAffiliateUserDO affiliateUserDO = affiliateUserMapper.selectById(id);
        if (affiliateUserDO == null) {
            throw exception(AFFILIATE_USER_NOT_EXISTS);
        }
        return affiliateUserDO;
    }

    @Override
    public SwapAffiliateUserDO getAffiliateUser(Long id) {
        return affiliateUserMapper.selectById(id);
    }

    @Override
    public SwapAffiliateUserDO getBindAffiliateUser(Long id) {
        return Optional.ofNullable(id)
                .map(this::getAffiliateUser)
                .map(SwapAffiliateUserDO::getBindUserId)
                .map(this::getAffiliateUser)
                .orElse(null);
    }

    @Override
    public PageResult<SwapAffiliateUserDO> getAffiliateUserPage(SwapAffiliateUserPageReqVO pageReqVO) {
        List<Long> childIds = getChildUserIdsByLevel(pageReqVO.getBindUserId(), pageReqVO.getLevel(), null);
        // 有”绑定用户编号“查询条件时，没有查到下级会员，直接返回空
        if (pageReqVO.getBindUserId() != null && CollUtil.isEmpty(childIds)) {
            return PageResult.empty();
        }
        return affiliateUserMapper.selectPage(pageReqVO, childIds);
    }

    /**
     * 根据绑定用户编号，获得下级用户编号列表
     *
     * @param bindUserId 绑定用户编号
     * @param level      下级用户的层级。
     *                   如果 level 为空，则查询 1+2 两个层级
     * @return 下级用户编号列表
     */
    private List<Long> getChildUserIdsByLevel(Long bindUserId, Integer level, LocalDateTime time) {
        if (bindUserId == null) {
            return Collections.emptyList();
        }
        // 先查第 1 级
        List<Long> bindUserIds = affiliateUserMapper.selectIdListByBindUserIdIn(Collections.singleton(bindUserId), time);
        if (CollUtil.isEmpty(bindUserIds)) {
            return Collections.emptyList();
        }

        // 情况一：level 为空，查询所有级别
        if (level == null) {
            // 再查第 2 级，并合并结果
            bindUserIds.addAll(affiliateUserMapper.selectIdListByBindUserIdIn(bindUserIds, time));
            return bindUserIds;
        }
        // 情况二：level 为 1，只查询第 1 级
        if (level == 1) {
            return bindUserIds;
        }
        // 情况三：level 为 2，只查询第 2 级
        if (level == 2) {
            return affiliateUserMapper.selectIdListByBindUserIdIn(bindUserIds, time);
        }
        throw exception(AFFILIATE_USER_LEVEL_NOT_SUPPORT);
    }

    @Override
    public void updateAffiliateUserId(SwapAffiliateUserSaveReqVO updateReqVO) {
        // 校验存在
        SwapAffiliateUserDO brokerageUser = validateAffiliateUserExists(updateReqVO.getUserId());
        // 绑定关系未发生变化
        if (Objects.equals(brokerageUser.getBindUserId(), updateReqVO.getBindUserId())) {
            return;
        }

        // 情况一：清除推广员
        if (updateReqVO.getBindUserId() == null) {
            // 清除推广员
            affiliateUserMapper.updateBindUserIdAndBindUserTimeToNull(updateReqVO.getUserId());
            return;
        }

        // 情况二：修改推广员
        validateCanBindUser(brokerageUser, updateReqVO.getBindUserId(), updateReqVO.getSiteId());
        affiliateUserMapper.updateById(fillBindUserData(updateReqVO.getBindUserId(),
                new SwapAffiliateUserDO().setId(updateReqVO.getUserId())));
    }

    @Override
    public void updateAffiliateUserEnabled(AffiliateUserUpdateEnabledReqVO updateReqVO) {
        validateAffiliateUserExists(updateReqVO.getId());
        if (BooleanUtil.isTrue(updateReqVO.getEnabled())) {
            // 开通推广资格
            affiliateUserMapper.updateById(new SwapAffiliateUserDO()
                    .setId(updateReqVO.getId())
                    .setBrokerageEnabled(true)
                    .setBrokerageTime(LocalDateTime.now()));
        } else {
            // 取消推广资格
            affiliateUserMapper.updateEnabledFalseAndBrokerageTimeToNull(updateReqVO.getId());
        }
    }

    @Override
    public Long getBrokerageUserCountByBindUserId(Long bindUserId, Integer level, LocalDateTime time) {
        List<Long> childIds = getChildUserIdsByLevel(bindUserId, level, time);
        return (long) CollUtil.size(childIds);
    }

    @Override
    public boolean updateUserPrice(Long id, Integer price) {
        if (price > 0) {
            affiliateUserMapper.updatePriceIncr(id, price);
        } else if (price < 0) {
            return affiliateUserMapper.updatePriceDecr(id, price) > 0;
        }
        return true;
    }

    @Override
    public void updateUserFrozenPrice(Long id, Integer frozenPrice) {
        if (frozenPrice > 0) {
            affiliateUserMapper.updateFrozenPriceIncr(id, frozenPrice);
        } else if (frozenPrice < 0) {
            affiliateUserMapper.updateFrozenPriceDecr(id, frozenPrice);
        }
    }

    @Override
    public void updateFrozenPriceDecrAndPriceIncr(Long id, Integer frozenPrice) {
        Assert.isTrue(frozenPrice < 0);
        int updateRows = affiliateUserMapper.updateFrozenPriceDecrAndPriceIncr(id, frozenPrice);
        if (updateRows == 0) {
            throw exception(AFFILIATE_USER_FROZEN_PRICE_NOT_ENOUGH);
        }
    }

    @Override
    public Boolean getUserAffiliateEnabled(Long userId, Long siteId) {
        // 全局分销功能是否开启
        SwapConfigDO tradeConfig = swapConfigService.getTradeConfig(siteId);
        if (tradeConfig == null || BooleanUtil.isFalse(tradeConfig.getBrokerageEnabled())) {
            return false;
        }
        // 用户是否有分销资格
        return Optional.ofNullable(getAffiliateUser(userId))
                .map(SwapAffiliateUserDO::getBrokerageEnabled)
                .orElse(false);
    }

    @Override
    public PageResult<AppAffiliateUserChildSummaryRespVO> getAffiliateUserChildSummaryPage(AppAffiliateUserChildSummaryPageReqVO pageReqVO, Long userId, Long siteId) {
        // 1.1 查询下级用户编号列表
        List<Long> childIds = getChildUserIdsByLevel(userId, pageReqVO.getLevel(), null);
        if (CollUtil.isEmpty(childIds)) {
            return PageResult.empty();
        }
        // 1.2 根据昵称过滤下级用户
        List<MemberUserRespDTO> users = memberUserApi.getUserList(childIds);
        Map<Long, MemberUserRespDTO> userMap = convertMapByFilter(users,
                user -> StrUtil.contains(user.getNickname(), pageReqVO.getNickname()),
                MemberUserRespDTO::getId);
        if (CollUtil.isEmpty(userMap)) {
            return PageResult.empty();
        }

        // 2. 分页查询
        IPage<AppAffiliateUserChildSummaryRespVO> pageResult = affiliateUserMapper.selectSummaryPageByUserId(
                MyBatisUtils.buildPage(pageReqVO),
                AffiliateRecordBizTypeEnum.ORDER.getType(),
                AffiliateRecordStatusEnum.SETTLEMENT.getStatus(),
                userMap.keySet(),
                pageReqVO.getSortingField(),
                siteId
        );

        // 3. 拼接数据并返回
        pageResult.getRecords().forEach(vo -> {
            MemberUserRespDTO memberUser = userMap.get(vo.getId());
            Optional.ofNullable(memberUser).ifPresent(user ->
                    vo.setNickname(user.getNickname()).setAvatar(user.getAvatar()));
        });
        return new PageResult<>(pageResult.getRecords(), pageResult.getTotal());
    }

    /**
     * 补全绑定用户的字段
     *
     * @param bindUserId    绑定的用户编号
     * @param brokerageUser update 对象
     * @return 补全后的 update 对象
     */
    private SwapAffiliateUserDO fillBindUserData(Long bindUserId, SwapAffiliateUserDO brokerageUser) {
        return brokerageUser
                .setBindUserId(bindUserId)
                .setBindUserTime(LocalDateTime.now());
    }

}