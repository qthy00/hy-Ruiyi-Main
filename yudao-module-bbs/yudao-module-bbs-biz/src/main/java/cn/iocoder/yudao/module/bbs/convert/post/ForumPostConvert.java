package cn.iocoder.yudao.module.bbs.convert.post;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bbs.controller.app.post.vo.AppForumPostPageVO;
import cn.iocoder.yudao.module.bbs.controller.app.post.vo.AppForumPostRespVO;
import cn.iocoder.yudao.module.bbs.dal.dataobject.post.ForumPostDO;
import cn.iocoder.yudao.module.bbs.dal.dataobject.topic.TopicDO;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-10 19:35
 **/
@Mapper
public interface ForumPostConvert {

    ForumPostConvert INSTANCE = Mappers.getMapper(ForumPostConvert.class);

    default PageResult<AppForumPostPageVO> convertPage(PageResult<ForumPostDO> page,
                                                       List<MemberUserRespDTO> userList,
                                                       List<TopicDO> topicList) {

        // 如果用户列表为空，直接返回空的页面结果
        if (userList == null || userList.isEmpty()) {
            return new PageResult<>();
        }
        // 转换为 Map，以便快速查找
        Map<String, MemberUserRespDTO> userMap = CollectionUtils.convertMap(userList, MemberUserRespDTO::getUid);
        Map<Long, ForumPostDO> postMap = CollectionUtils.convertMap(page.getList(), ForumPostDO::getId);
        Map<Long, TopicDO> topicMap;
        if(topicList != null && !topicList.isEmpty()){
            topicMap = CollectionUtils.convertMap(topicList, TopicDO::getId);
        } else {
            topicMap = null;
        }


        // 使用 BeanUtils 进行基本的转换
        PageResult<AppForumPostPageVO> voPageResult = BeanUtils.toBean(page, AppForumPostPageVO.class);

        // 遍历结果并设置昵称和头像
        voPageResult.getList().forEach(vo -> {
            // 获取用户信息并设置
            MemberUserRespDTO user = userMap.get(vo.getUid());
            ForumPostDO post = postMap.get(vo.getId());
            if (user != null && post != null) {

                // 设置字段
                vo.setNickname(user.getNickname());
                vo.setAvatar(user.getAvatar());
                vo.setImageList(Arrays.asList(post.getMedia().split("###")));

                if (topicMap != null) {
                    // 获取 topicId，并拆分
                    String topicId = post.getTopicId();
                    List<String> topics = new ArrayList<>();

                    if (StrUtil.isNotEmpty(topicId)) {
                        // 更高效的字符串分割方式
                        String[] topicIds = topicId.split(",");
                        for (String id : topicIds) {
                            try {
                                Long parsedId = Long.parseLong(id);
                                TopicDO topic = null;

                                topic = topicMap.get(parsedId);

                                if (topic != null) {
                                    topics.add(topic.getTopic());
                                }
                            } catch (NumberFormatException e) {
                                // 处理无效的 topicId 格式
                            }
                        }
                    }
                    vo.setTopics(topics);
                }



            }
        });
        return voPageResult;
    }


    default AppForumPostRespVO convert(ForumPostDO topicDO, MemberUserRespDTO user, List<TopicDO> topicList){
        AppForumPostRespVO result = BeanUtils.toBean(topicDO, AppForumPostRespVO.class);

        if (user != null) {
            result.setNickname(user.getNickname());
            result.setAvatar(user.getAvatar());
        }
        result.setImageList(Arrays.asList(topicDO.getMedia().split("###")));

        if(topicList != null && !topicList.isEmpty()){
            List<String> topics = topicList.stream()
                    .map(TopicDO::getTopic)
                    .collect(Collectors.toList());
            result.setTopics(topics);
        }

        return result;
    }
}
