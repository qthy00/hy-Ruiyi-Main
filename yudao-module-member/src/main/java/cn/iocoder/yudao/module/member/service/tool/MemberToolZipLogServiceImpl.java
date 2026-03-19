package cn.iocoder.yudao.module.member.service.tool;

import cn.iocoder.yudao.module.member.dal.dataobject.tool.MemberToolZipLogDO;
import cn.iocoder.yudao.module.member.dal.mysql.tool.MemberToolZipLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

/**
 * zip压缩包 - 行为日志 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class MemberToolZipLogServiceImpl implements MemberToolZipLogService {

    @Resource
    private MemberToolZipLogMapper toolZipLogMapper;


    @Override
    public long countTodayOperations(Long userId, Integer type) {
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        return toolZipLogMapper.selectCount(
                new LambdaQueryWrapper<MemberToolZipLogDO>()
                        .eq(MemberToolZipLogDO::getUserId, userId)
                        .eq(MemberToolZipLogDO::getType, type)
                        .between(MemberToolZipLogDO::getCreateTime, todayStart, LocalDateTime.now())
        );
    }

    @Override
    public long countTodaySameMd5Operations(Long userId, Integer type, Long archiveId) {
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        return toolZipLogMapper.selectCount(
                new LambdaQueryWrapper<MemberToolZipLogDO>()
                        .eq(MemberToolZipLogDO::getUserId, userId)
                        .eq(MemberToolZipLogDO::getType, type)
                        .eq(MemberToolZipLogDO::getDataId, archiveId)
                        .between(MemberToolZipLogDO::getCreateTime, todayStart, LocalDateTime.now())
        );
    }

    @Override
    public void recordBehavior(Long userId, Integer type, Long dataId, String clientIP) {
        MemberToolZipLogDO log = new MemberToolZipLogDO()
                .setUserId(userId)
                .setType(type)
                .setDataId(dataId)
                .setIp(clientIP);
        toolZipLogMapper.insert(log);
    }
}