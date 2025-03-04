package cn.iocoder.yudao.module.cms.dal.mysql.media;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.CmsAudioPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.BCmsAudio;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsAudioDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 音频 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface BCmsAudioMapper extends BaseMapperX<BCmsAudio> {

}