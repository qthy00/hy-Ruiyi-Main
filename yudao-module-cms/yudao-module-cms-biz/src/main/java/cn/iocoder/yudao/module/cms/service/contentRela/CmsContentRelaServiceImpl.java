package cn.iocoder.yudao.module.cms.service.contentRela;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.AbstractChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.contentRela.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.contentRela.CmsContentRelaDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.contentRela.CmsContentRelaMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 相关内容 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class CmsContentRelaServiceImpl implements CmsContentRelaService {


    private final CmsContentRelaMapper contentRelaMapper;

    private final CmsContentService contentService;

    @Override
    public void createContentRela(CmsContentRelaSaveReqVO reqVO) {
        CmsContentDO content = this.contentService.dao().getById(reqVO.getContentId());
        if(Objects.isNull(content)){
            throw exception(DATA_NOT_FOUND_BY_ID, "contentId", reqVO.getContentId());
        }
        List<Long> contentIds = this.getRelaList(reqVO).stream()
                .map(CmsContentRelaDO::getRelaContentId).toList();

        List<CmsContentRelaDO> relaContents = reqVO.getRelaContentIds().stream()
                .filter(id -> !contentIds.contains(id))
                .map(relaContentId -> {
                    CmsContentRelaDO rela = new CmsContentRelaDO();
                    rela.setId(IdUtils.getSnowflakeId());
                    rela.setSiteId(content.getSiteId());
                    rela.setContentId(content.getId());
                    rela.setRelaContentId(relaContentId);
                    return rela;
                }).toList();

        contentRelaMapper.insertBatch(relaContents);
    }

    @Override
    public void createContentRela(CmsContentRelaDO createReqVO) {
        contentRelaMapper.insert(createReqVO);
    }


    @Override
    public void deleteContentRela(Long contentId, List<Long> relaContentIds) {
        // 删除
        contentRelaMapper.delete(new LambdaQueryWrapperX<CmsContentRelaDO>()
                .eq(CmsContentRelaDO::getContentId, contentId)
                .in(CmsContentRelaDO::getRelaContentId, relaContentIds));
    }


    @Override
    public PageResult<CmsContentRelaDO> getContentRelaPage(CmsContentRelaPageReqVO pageReqVO) {
        return contentRelaMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CmsContentRelaDO> getRelaList(CmsContentRelaSaveReqVO reqVO) {
        return contentRelaMapper.selectList(
                new LambdaQueryWrapperX<CmsContentRelaDO>()
                        .eq(CmsContentRelaDO::getContentId, reqVO.getContentId()));
    }

    @Override
    public PageResult<CmsContentRelaDO> selectPageByQuery(PageParam param, LambdaQueryWrapper<CmsContentRelaDO> q) {
        return contentRelaMapper.selectPage(param, q);
    }

    @Override
    public Long selectCountBySiteId(Long siteId) {
        return contentRelaMapper.selectCount(CmsContentRelaDO::getSiteId, siteId);
    }

    @Override
    public void deleteByQuery(LambdaQueryWrapper<CmsContentRelaDO> wrapper) {
        contentRelaMapper.delete(wrapper);
    }

    @Override
    public void onContentDelete(Long id) {
        contentRelaMapper.delete(new LambdaQueryWrapperX<CmsContentRelaDO>()
                .eq(CmsContentRelaDO::getContentId, id).or().eq(CmsContentRelaDO::getRelaContentId, id)
        );
    }


}