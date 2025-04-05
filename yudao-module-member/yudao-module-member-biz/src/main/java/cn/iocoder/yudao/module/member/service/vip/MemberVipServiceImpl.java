package cn.iocoder.yudao.module.member.service.vip;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.member.dal.dataobject.vip.MemberVipDO;
import cn.iocoder.yudao.module.member.dal.dataobject.vip.MemberVipTypeDO;
import cn.iocoder.yudao.module.member.dal.mysql.vip.MemberVipTypeMapper;
import cn.iocoder.yudao.module.member.fixed.MemberVipType;
import cn.iocoder.yudao.module.system.api.dict.dto.DictDataRespDTO;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.member.dal.mysql.vip.MemberVipMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 会员VIP管理 Service 实现类
 *
 * @author Lilia
 */
@Slf4j
@Service
@Validated
public class MemberVipServiceImpl implements MemberVipService {

    @Resource
    private MemberVipMapper memberVipMapper;

    @Resource
    private MemberVipTypeService vipTypeService;

    @Override
    public MemberVipDO getVipInfoByUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        return memberVipMapper.selectOne(MemberVipDO::getUserId, userId);
    }

    @Override
    public void UpdateVipInfo(Long userId, Long vipId) {
        if(!IdUtils.validate(vipId)){
            return;
        }

        MemberVipTypeDO vipType = vipTypeService.getVipType(vipId);
        if(vipType == null) return;

        Integer defaultDays = vipType.getDurationDays();
        String vipName = vipType.getName();
        LocalDateTime now = LocalDateTime.now();
        MemberVipDO vipInfo = this.getVipInfoByUserId(userId);

        boolean isFree = isFreeOrInvalid(defaultDays, vipName);

        LocalDateTime startTime;
        LocalDateTime endTime;

        if (vipInfo == null) {
            // 新增 VIP 信息
            startTime = isFree ? null : now;
            endTime = isFree ? null : calculateEndTime(defaultDays, now);

            vipInfo = new MemberVipDO()
                    .setUserId(userId)
                    .setType(vipId)
                    .setStatus(CommonStatusEnum.ENABLE.getStatus())
                    .setStartTime(startTime)
                    .setEndTime(endTime);

            memberVipMapper.insert(vipInfo);

            log.info("Created new VIP for userId: {},label: {}, start: {}, end: {}",
                    userId, vipName, startTime, endTime);
        } else {
            LocalDateTime originalEndTime = vipInfo.getEndTime();
            // 续费 VIP：判断是否未过期，决定叠加时间 or 重新开始
            LocalDateTime baseTime = (originalEndTime != null && originalEndTime.isAfter(now))
                    ? originalEndTime
                    : now;

            startTime = isFree ? null : vipInfo.getStartTime() == null ? now : vipInfo.getStartTime();
            endTime = isFree ? null : calculateEndTime(defaultDays, baseTime);

            UpdateWrapper<MemberVipDO> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("user_id", userId)
                    .set("type", vipId)
                    .set("start_time", startTime)  // 支持为 null
                    .set("end_time", endTime);     // 支持为 null

            memberVipMapper.update(null, updateWrapper);

            log.info("Updated VIP for userId: {},  label: {}, originalEnd: {}, newEnd: {}",
                    userId, vipName, originalEndTime, endTime);
        }
    }


    // 计算VIP结束时间
    private LocalDateTime calculateEndTime(Integer days, LocalDateTime baseTime) {
        switch (days) {
            case 7:
                return baseTime.plusDays(7);
            case 30:
                return baseTime.plusMonths(1);
            case 90:
                return baseTime.plusMonths(3);
            case 365:
                return baseTime.plusYears(1);
            case -1:
                return null;
            default:
                if (days > 0) {
                    return baseTime.plusDays(days);
                }
        }
        return null;
    }

    // 判断是否为“免费”或无效时间
    private boolean isFreeOrInvalid(Integer days, String name) {
        return name.contains("免费") || days == 0;
    }
}