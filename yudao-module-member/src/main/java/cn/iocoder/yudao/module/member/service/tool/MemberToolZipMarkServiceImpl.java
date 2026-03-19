package cn.iocoder.yudao.module.member.service.tool;

import cn.iocoder.yudao.module.member.dal.dataobject.tool.MemberToolZipMarkDO;
import cn.iocoder.yudao.module.member.dal.mysql.tool.MemberToolZipMarkMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;

/**
 * zip压缩包 - 标记记录 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class MemberToolZipMarkServiceImpl implements MemberToolZipMarkService {

    @Resource
    private MemberToolZipMarkMapper toolZipMarkMapper;


    @Override
    public MemberToolZipMarkDO getMarkByUserAndDataId(Long userId, Long dataId) {
        return toolZipMarkMapper.selectOne(
                MemberToolZipMarkDO::getPasswordId, dataId,
                MemberToolZipMarkDO::getMarkUserId, userId
        );
    }

    @Override
    public Boolean checkTodayModified(Long userId, Long dataId) {
        MemberToolZipMarkDO markDO = getMarkByUserAndDataId(userId, dataId);
        return markDO != null
                && Boolean.TRUE.equals(markDO.getModified())
                && markDO.getUpdateTime().toLocalDate().equals(LocalDate.now());
    }

    @Override
    public Boolean createOrUpdateMark(Long userId, Long dataId, Boolean type, String reason) {
        MemberToolZipMarkDO markDO = getMarkByUserAndDataId(userId, dataId);
        Boolean modified = markDO != null;
        if (markDO == null) {
            markDO = new MemberToolZipMarkDO()
                    .setMarkUserId(userId)
                    .setType(type)
                    .setReason(reason)
                    .setPasswordId(dataId);
        }else{
            markDO.setType(type)
                    .setReason(reason)
                    .setModified(true);
        }
        toolZipMarkMapper.insertOrUpdate(markDO);

        return modified;
    }
}