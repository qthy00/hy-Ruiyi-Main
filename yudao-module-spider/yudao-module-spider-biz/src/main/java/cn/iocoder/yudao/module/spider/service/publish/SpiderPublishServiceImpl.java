package cn.iocoder.yudao.module.spider.service.publish;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.spider.controller.admin.publish.vo.SpiderPublishPageReqVO;
import cn.iocoder.yudao.module.spider.controller.admin.publish.vo.SpiderPublishSaveReqVO;
import cn.iocoder.yudao.module.spider.dal.dataobject.publish.SpiderPublishDO;
import cn.iocoder.yudao.module.spider.dal.mysql.publish.SpiderPublishMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.spider.enums.ErrorCodeConstants.PUBLISH_NOT_EXISTS;

/**
 * 发布规则 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class SpiderPublishServiceImpl implements SpiderPublishService {

    @Resource
    private SpiderPublishMapper publishMapper;

    @Override
    public Integer createPublish(SpiderPublishSaveReqVO createReqVO) {
        // 插入
        SpiderPublishDO publish = BeanUtils.toBean(createReqVO, SpiderPublishDO.class);
        SpiderPublishSaveReqVO.PublishProperties properties = createReqVO.getProperties();
        parseJson(properties, publish);

        publishMapper.insert(publish);
        // 返回
        return publish.getId();
    }

    @Override
    public void updatePublish(SpiderPublishSaveReqVO updateReqVO) {
        // 校验存在
        validatePublishExists(updateReqVO.getId());
        // 更新
        SpiderPublishDO updateObj = BeanUtils.toBean(updateReqVO, SpiderPublishDO.class);
        SpiderPublishSaveReqVO.PublishProperties properties = updateReqVO.getProperties();
        parseJson(properties, updateObj);
        publishMapper.updateById(updateObj);
    }

    public static SpiderPublishDO parseJson (SpiderPublishSaveReqVO.PublishProperties properties, SpiderPublishDO publishDO) {
        // 过滤 key 为 空 的元素
        List<SpiderPublishSaveReqVO.Params> filteredHeaders = null;
        if (properties.getHeaders() != null) {
            filteredHeaders = properties.getHeaders().stream()
                    .filter(param -> param.getKey() != null && !param.getKey().isBlank())
                    .toList();
        }
        List<SpiderPublishSaveReqVO.Params> filteredBody = null;
        if (properties.getBody() != null) {
            filteredBody = properties.getBody().stream()
                    .filter(param -> param.getKey() != null && !param.getKey().isBlank())
                    .toList();
        }
        properties.setHeaders(filteredHeaders);
        properties.setBody(filteredBody);

        ObjectMapper objectMapper = new ObjectMapper();
        try {
            String jsonString = objectMapper.writeValueAsString(properties);
            publishDO.setProperties(jsonString);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return publishDO;
    }


    @Override
    public void deletePublish(Integer id) {
        // 校验存在
        validatePublishExists(id);
        // 删除
        publishMapper.deleteById(id);
    }

    private void validatePublishExists(Integer id) {
        if (publishMapper.selectById(id) == null) {
            throw exception(PUBLISH_NOT_EXISTS);
        }
    }

    @Override
    public SpiderPublishDO getPublish(Integer id) {
        return publishMapper.selectById(id);
    }

    @Override
    public PageResult<SpiderPublishDO> getPublishPage(SpiderPublishPageReqVO pageReqVO) {
        return publishMapper.selectPage(pageReqVO);
    }

    @Override
    public void updateStatus(Integer id, Integer status) {
        validatePublishExists(id);
        SpiderPublishDO updateObj = new SpiderPublishDO()
                .setId(id)
                .setStatus(status);
        publishMapper.updateById(updateObj);
    }

    @Override
    public List<SpiderPublishDO> getPublishListByStatus(Integer status) {
        return publishMapper.selectListByStatus(status);
    }


}