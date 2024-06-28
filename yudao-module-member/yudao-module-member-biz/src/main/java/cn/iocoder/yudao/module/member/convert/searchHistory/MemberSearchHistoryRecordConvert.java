package cn.iocoder.yudao.module.member.convert.searchHistory;

import cn.iocoder.yudao.module.member.controller.admin.searchHistory.vo.MemberSearchHistoryRespVO;
import cn.iocoder.yudao.module.member.dal.dataobject.searchHistory.MemberSearchHistoryDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-06-14 13:35
 **/
@Mapper
public interface MemberSearchHistoryRecordConvert {
    MemberSearchHistoryRecordConvert INSTANCE = Mappers.getMapper(MemberSearchHistoryRecordConvert.class);

    List<MemberSearchHistoryRespVO> convertList(List<MemberSearchHistoryDO> list);
}
