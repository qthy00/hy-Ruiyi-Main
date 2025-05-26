package cn.iocoder.yudao.module.bbs.convert.topic;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bbs.controller.app.topic.vo.AppTopicSimpleRespVO;
import cn.iocoder.yudao.module.bbs.dal.dataobject.topic.TopicDO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-12 3:11
 **/
@Mapper
public interface ForumTopicConvert {

    ForumTopicConvert INSTANCE = Mappers.getMapper(ForumTopicConvert.class);

    @Mapping(target = "viewCount", expression = "java( virtualView + viewCount)")
    AppTopicSimpleRespVO convert(TopicDO bean, Long virtualView, Long viewCount);

    default List<AppTopicSimpleRespVO> convertList(List<TopicDO> list) {
        List<AppTopicSimpleRespVO> result = new ArrayList<>();
        for (TopicDO bean : list) {
            AppTopicSimpleRespVO vo = convert(bean, bean.getVirtualView(), bean.getViewCount());
            result.add(vo);
        }
        return result;
    }

    //default List<AppTopicSimpleRespVO> convertList(List<TopicDO> list) {
    //    List<AppTopicSimpleRespVO> result = new ArrayList<>();
    //    for (TopicDO bean : list) {
    //        AppTopicSimpleRespVO vo = BeanUtils.toBean(bean, AppTopicSimpleRespVO.class);
    //        vo.setViewCount(bean.getVirtualView()+ bean.getViewCount());
    //        result.add(vo);
    //    }
    //    return result;
    //}
}
