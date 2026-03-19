package cn.iocoder.yudao.module.member.service.tool;

/**
 * zip压缩包 - 行为日志 Service 接口
 *
 * @author Lilia
 */
public interface MemberToolZipLogService {


    long countTodayOperations(Long userId, Integer type);

    long countTodaySameMd5Operations(Long userId, Integer type, Long archiveId);

    void recordBehavior(Long userId, Integer type, Long dataId, String clientIP);
}