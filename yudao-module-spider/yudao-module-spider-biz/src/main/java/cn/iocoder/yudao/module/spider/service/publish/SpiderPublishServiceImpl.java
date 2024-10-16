package cn.iocoder.yudao.module.spider.service.publish;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.spider.controller.admin.publish.vo.*;
import cn.iocoder.yudao.module.spider.dal.dataobject.publish.SpiderPublishDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.spider.dal.mysql.publish.SpiderPublishMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.spider.enums.ErrorCodeConstants.*;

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
        publishMapper.updateById(updateObj);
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

}