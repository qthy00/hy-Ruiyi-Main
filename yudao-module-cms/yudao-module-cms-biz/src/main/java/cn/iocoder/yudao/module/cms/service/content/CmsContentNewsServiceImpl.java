package cn.iocoder.yudao.module.cms.service.content;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentNewsSaveReqVO;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentNewsDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentNewsMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 软件类资讯表 - 正常信息 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class CmsContentNewsServiceImpl implements CmsContentNewsService {

    @Resource
    private CmsContentNewsMapper infoNewsSoftPublishMapper;

    @Override
    public Long createInfoNewsSoftPublish(CmsContentNewsSaveReqVO createReqVO) {
        // 插入
        CmsContentNewsDO infoNewsSoftPublish = BeanUtils.toBean(createReqVO, CmsContentNewsDO.class);
        infoNewsSoftPublishMapper.insert(infoNewsSoftPublish);
        // 返回
        return infoNewsSoftPublish.getId();
    }

    @Override
    public void updateInfoNewsSoftPublish(CmsContentNewsSaveReqVO updateReqVO) {
        // 校验存在
        validateInfoNewsSoftPublishExists(updateReqVO.getId());
        // 更新
        CmsContentNewsDO updateObj = BeanUtils.toBean(updateReqVO, CmsContentNewsDO.class);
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
    public CmsContentNewsDO getInfoNewsSoftPublish(Long id) {
        return infoNewsSoftPublishMapper.selectById(id);
    }

    @Override
    public PageResult<CmsContentNewsDO> getInfoNewsSoftPublishPage(CmsContentPageReqVO pageReqVO) {
        return infoNewsSoftPublishMapper.selectPage(pageReqVO);
    }

}