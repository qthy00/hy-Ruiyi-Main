package cn.iocoder.yudao.module.swap.service.affiliate;

import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.record.SwapAffiliateRecordPageReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.record.SwapAffiliateRecordRespVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.AppAffiliateProductPriceRespVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.AppAffiliateProductsRespVO;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordBizTypeEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordStatusEnum;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.AffiliateAddReqBO;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.UserAffiliateSummaryRespBO;
import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateRecordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;

/**
 * 佣金记录 Service 接口
 *
 * @author Lilia
 */
public interface SwapAffiliateRecordService {



    /**
     * 获得佣金记录
     *
     * @param id 编号
     * @return 佣金记录
     */
    SwapAffiliateRecordDO getAffiliateRecord(Integer id);

    /**
     * 获得佣金记录分页
     *
     * @param pageReqVO 分页查询
     * @return 佣金记录分页
     */
    PageResult<SwapAffiliateRecordDO> getAffiliateRecordPage(SwapAffiliateRecordPageReqVO pageReqVO);
    /**
     * 按照 userId，汇总每个用户的佣金
     *
     * @param userIds 用户编号
     * @param bizType 业务类型
     * @param status  佣金状态
     * @return 用户佣金汇总 Map
     */
    default Map<Long, UserAffiliateSummaryRespBO> getUserBrokerageSummaryMapByUserId(Set<Long> userIds, Integer bizType, Integer status){
        return convertMap(getUserBrokerageSummaryListByUserId(userIds, bizType, status),
                UserAffiliateSummaryRespBO::getUserId);
    }

    /**
     * 按照 userId，汇总每个用户的佣金
     *
     * @param userIds 用户编号
     * @param bizType 业务类型
     * @param status  佣金状态
     * @return 用户佣金汇总 List
     */
    Collection<UserAffiliateSummaryRespBO> getUserBrokerageSummaryListByUserId(Set<Long> userIds, Integer bizType, Integer status);
    /**
     * 增加佣金【多级分佣】
     *
     * @param userId  会员编号
     * @param bizType 业务类型
     * @param list    请求参数列表
     */
    //void addBrokerage(Long userId, AffiliateRecordBizTypeEnum bizType, @Valid List<BrokerageAddReqBO> list);

    /**
     * 增加佣金【只针对自己】
     *
     * @param userId         会员编号
     * @param bizType        业务类型
     * @param bizId          业务编号
     * @param brokeragePrice 佣金
     * @param title          标题
     */
    void addBrokerage(Long userId, Long siteId, AffiliateRecordBizTypeEnum bizType, String bizId, Integer brokeragePrice, String title);
    /**
     * 增加佣金【多级分佣】
     *
     * @param userId  会员编号
     * @param bizType 业务类型
     * @param bo    请求参数
     */
    void addBrokerage(Long userId, Long siteId, AffiliateRecordBizTypeEnum bizType, AffiliateAddReqBO bo);
    /**
     *
     * 减少佣金【只针对自己】
     *
     * @param userId         会员编号
     * @param bizType        业务类型
     * @param bizId          业务编号
     * @param brokeragePrice 佣金
     * @param title          标题
     */
    default void reduceBrokerage(Long userId, Long siteId, AffiliateRecordBizTypeEnum bizType, String bizId, Integer brokeragePrice, String title){
        addBrokerage(userId, siteId, bizType, bizId, -brokeragePrice, title);
    }

    /**
     * 取消佣金：将佣金记录，状态修改为已失效
     *
     * @param bizType 业务类型
     * @param bizId   业务编号
     */
    void cancelBrokerage(AffiliateRecordBizTypeEnum bizType, String bizId);


    /**
     * 计算商品被购买后，推广员可以得到的佣金
     *
     * @param userId 用户编号
     * @param spuId  商品编号
     * @return 用户佣金
     */
    AppAffiliateProductPriceRespVO calculateProductBrokeragePrice(Long userId, Long siteId, Long spuId);
    List<AppAffiliateProductsRespVO> calculateProductAffiliatePrice(Long userId, Long siteId, List<CmsToolsDTO> list);
    /**
     * 获得用户佣金合计
     *
     * @param userId    用户编号
     * @param bizType   业务类型
     * @param status    状态
     * @param beginTime 开始时间
     * @param endTime   截止时间
     * @return 用户佣金合计
     */
    Integer getSummaryPriceByUserId(Long userId, Long siteId,
                                    AffiliateRecordBizTypeEnum bizType,
                                    AffiliateRecordStatusEnum status,
                                    LocalDateTime beginTime,
                                    LocalDateTime endTime);


    /**
     * 解冻佣金：将待结算的佣金记录，状态修改为已结算
     *
     * @return 解冻佣金的数量
     */
    int unfreezeRecord();
}