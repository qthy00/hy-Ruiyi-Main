package cn.iocoder.yudao.module.cms.service.infonewssoftpublish;

import cn.iocoder.yudao.module.cms.controller.admin.infonewssoftpublish.vo.InfoNewsSoftPublishPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.infonewssoftpublish.vo.InfoNewsSoftPublishSaveReqVO;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.dal.dataobject.infonewssoftpublish.InfoNewsSoftPublishDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.infonewssoftpublish.InfoNewsSoftPublishMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 软件类资讯表 - 正常信息 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class InfoNewsSoftPublishServiceImpl implements InfoNewsSoftPublishService {

    @Resource
    private InfoNewsSoftPublishMapper infoNewsSoftPublishMapper;

    @Override
    public Long createInfoNewsSoftPublish(InfoNewsSoftPublishSaveReqVO createReqVO) {
        // 插入
        InfoNewsSoftPublishDO infoNewsSoftPublish = BeanUtils.toBean(createReqVO, InfoNewsSoftPublishDO.class);
        infoNewsSoftPublishMapper.insert(infoNewsSoftPublish);
        // 返回
        return infoNewsSoftPublish.getId();
    }

    @Override
    public void updateInfoNewsSoftPublish(InfoNewsSoftPublishSaveReqVO updateReqVO) {
        // 校验存在
        validateInfoNewsSoftPublishExists(updateReqVO.getId());
        // 更新
        InfoNewsSoftPublishDO updateObj = BeanUtils.toBean(updateReqVO, InfoNewsSoftPublishDO.class);
        infoNewsSoftPublishMapper.updateById(updateObj);
    }

    @Override
    public void deleteInfoNewsSoftPublish(Long id) {
        // 校验存在
        validateInfoNewsSoftPublishExists(id);
        // 删除
        infoNewsSoftPublishMapper.deleteById(id);
    }

    private void validateInfoNewsSoftPublishExists(Long id) {
        if (infoNewsSoftPublishMapper.selectById(id) == null) {
            throw exception(INFO_NEWS_SOFT_PUBLISH_NOT_EXISTS);
        }
    }

    @Override
    public InfoNewsSoftPublishDO getInfoNewsSoftPublish(Long id) {
        return infoNewsSoftPublishMapper.selectById(id);
    }

    @Override
    public PageResult<InfoNewsSoftPublishDO> getInfoNewsSoftPublishPage(InfoNewsSoftPublishPageReqVO pageReqVO) {
        return infoNewsSoftPublishMapper.selectPage(pageReqVO);
    }

}