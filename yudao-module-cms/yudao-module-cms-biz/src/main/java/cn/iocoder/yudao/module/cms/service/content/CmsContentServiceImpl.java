package cn.iocoder.yudao.module.cms.service.content;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentNewsSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.INFO_NEWS_SOFT_PUBLISH_NOT_EXISTS;

/**
 * 软件类资讯表 - 正常信息 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class CmsContentServiceImpl implements CmsContentService {

    @Resource
    private CmsContentMapper cmsContentMapper;

    @Override
    public Long createInfoNewsSoftPublish(CmsContentNewsSaveReqVO createReqVO) {
        // 插入
        CmsContentDO infoNewsSoftPublish = BeanUtils.toBean(createReqVO, CmsContentDO.class);
        cmsContentMapper.insert(infoNewsSoftPublish);
        // 返回
        return infoNewsSoftPublish.getId();
    }

    @Override
    public void updateInfoNewsSoftPublish(CmsContentNewsSaveReqVO updateReqVO) {
        // 校验存在
        validateInfoNewsSoftPublishExists(updateReqVO.getId());
        // 更新
        CmsContentDO updateObj = BeanUtils.toBean(updateReqVO, CmsContentDO.class);
        cmsContentMapper.updateById(updateObj);
    }

    @Override
    public void deleteInfoNewsSoftPublish(Long id) {
        // 校验存在
        validateInfoNewsSoftPublishExists(id);
        // 删除
        cmsContentMapper.deleteById(id);
    }

    private void validateInfoNewsSoftPublishExists(Long id) {
        if (cmsContentMapper.selectById(id) == null) {
            throw exception(INFO_NEWS_SOFT_PUBLISH_NOT_EXISTS);
        }
    }

    @Override
    public CmsContentDO getContentDetail(Long id, String tableName) {
        return cmsContentMapper.getContentDetail(id, tableName);
    }

    @Override
    public PageResult<CmsContentDO> getContentPage(CmsContentPageReqVO pageReqVO) {
        return cmsContentMapper.selectByColumnId(pageReqVO);
    }

}