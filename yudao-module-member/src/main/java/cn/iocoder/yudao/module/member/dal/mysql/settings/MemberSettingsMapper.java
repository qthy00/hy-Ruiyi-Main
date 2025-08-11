package cn.iocoder.yudao.module.member.dal.mysql.settings;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.settings.MemberSettingsDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.member.controller.admin.settings.vo.*;

/**
 * 会员设置配置 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface MemberSettingsMapper extends BaseMapperX<MemberSettingsDO> {

    default PageResult<MemberSettingsDO> selectPage(MemberSettingsPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MemberSettingsDO>()
                .eqIfPresent(MemberSettingsDO::getUserId, reqVO.getUserId())
                .eqIfPresent(MemberSettingsDO::getEnabled, reqVO.getEnabled())
                .eqIfPresent(MemberSettingsDO::getSystemNotify, reqVO.getSystemNotify())
                .eqIfPresent(MemberSettingsDO::getServiceNotify, reqVO.getServiceNotify())
                .eqIfPresent(MemberSettingsDO::getActivityNotify, reqVO.getActivityNotify())
                .eqIfPresent(MemberSettingsDO::getViaEmail, reqVO.getViaEmail())
                .eqIfPresent(MemberSettingsDO::getViaSms, reqVO.getViaSms())
                .eqIfPresent(MemberSettingsDO::getViaSite, reqVO.getViaSite())
                .eqIfPresent(MemberSettingsDO::getRecommendation, reqVO.getRecommendation())
                .eqIfPresent(MemberSettingsDO::getDataSharing, reqVO.getDataSharing())
                .eqIfPresent(MemberSettingsDO::getLocationTracking, reqVO.getLocationTracking())
                .eqIfPresent(MemberSettingsDO::getBehaviouralAnalysis, reqVO.getBehaviouralAnalysis())
                .eqIfPresent(MemberSettingsDO::getInfoVisibility, reqVO.getInfoVisibility())
                .eqIfPresent(MemberSettingsDO::getActivityVisibility, reqVO.getActivityVisibility())
                .betweenIfPresent(MemberSettingsDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(MemberSettingsDO::getId));
    }

}