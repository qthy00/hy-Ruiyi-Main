package cn.iocoder.yudao.module.member.service.tool;

import cn.iocoder.yudao.module.member.dal.dataobject.tool.MemberToolZipMarkDO;

/**
 * zip压缩包 - 标记记录 Service 接口
 *
 * @author Lilia
 */
public interface MemberToolZipMarkService {


    MemberToolZipMarkDO getMarkByUserAndDataId(Long userId, Long dataId);

    /**
     * 检查今日是否已修改过
     *
     * @param userId 用户编号
     * @param dataId 数据编号
     * @return 是否已标记
     */
    Boolean checkTodayModified(Long userId, Long dataId);

    Boolean createOrUpdateMark(Long userId, Long dataId, Boolean type, String reason);
}