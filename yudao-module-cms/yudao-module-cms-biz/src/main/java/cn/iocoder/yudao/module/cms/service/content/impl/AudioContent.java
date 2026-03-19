package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsAudioDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.service.content.media.CmsAudioService;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;


import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 10:23
 **/
public class AudioContent extends AbstractContent<List<CmsAudioDO>> {

    private CmsAudioService audioService;

    @Override
    public String getContentType() {
        return AudioContentType.ID;
    }

    @Override
    protected void add0() {
        if (!this.hasExtendEntity()) {
            return;
        }
        List<CmsAudioDO> audioList = this.getExtendEntity();
        if (StrUtils.isNotEmpty(audioList)) {
            for (int i = 0; i < audioList.size(); i++) {
                CmsAudioDO audio = audioList.get(i);
                audio.setId(IdUtils.getSnowflakeId());
                audio.setContentId(this.getContentEntity().getId());
                audio.setSiteId(this.getContentEntity().getSiteId());
                audio.setType(FileExUtils.getExtension(audio.getDownloadUrl()).toUpperCase());
                audio.setSortFlag(i);
                this.getAudioService().progressAudioInfo(audio);
            }
            this.getAudioService().dao().saveBatch(audioList);
        }
    }

    @Override
    protected void save0() {
        // 链接或映射内容直接删除所有音频数据
        if (!this.hasExtendEntity()) {
            this.getAudioService().dao().remove(new LambdaQueryWrapper<CmsAudioDO>().eq(CmsAudioDO::getContentId,
                    this.getContentEntity().getId()));
            return;
        }
        // 音频数处理
        List<CmsAudioDO> audioList = this.getExtendEntity();
        // 先删除音频
        List<Long> updateAudioIds = audioList.stream().map(CmsAudioDO::getId)
                .filter(IdUtils::validate).toList();
        this.getAudioService().dao()
                .remove(new LambdaQueryWrapper<CmsAudioDO>()
                        .eq(CmsAudioDO::getContentId, this.getContentEntity().getId())
                        .notIn(!updateAudioIds.isEmpty(), CmsAudioDO::getId, updateAudioIds));
        // 查找需要修改的音频
        Map<Long, CmsAudioDO> oldAudioMap = this.getAudioService().dao().lambdaQuery()
                .eq(CmsAudioDO::getContentId, this.getContentEntity().getId()).list().stream()
                .collect(Collectors.toMap(CmsAudioDO::getId, a -> a));
        // 遍历请求音频列表，修改的音频数据path变更需重新设置音频属性
        for (int i = 0; i < audioList.size(); i++) {
            CmsAudioDO audio = audioList.get(i);
            if (IdUtils.validate(audio.getId())) {
                CmsAudioDO dbAudio = oldAudioMap.get(audio.getId());
                dbAudio.setAudioName(audio.getAudioName());
                dbAudio.setAuthor(audio.getAuthor());
                dbAudio.setDescription(audio.getDescription());
                dbAudio.setSortFlag(i);
                if (dbAudio.getDownloadUrl().equals(audio.getDownloadUrl())) {
                    dbAudio.setDownloadUrl(audio.getDownloadUrl());
                    dbAudio.setType(FileExUtils.getExtension(audio.getDownloadUrl()).toUpperCase());
                    this.getAudioService().progressAudioInfo(dbAudio);
                }
                this.getAudioService().dao().updateById(dbAudio);
            } else {
                audio.setId(IdUtils.getSnowflakeId());
                audio.setContentId(this.getContentEntity().getId());
                audio.setSiteId(this.getContentEntity().getSiteId());
                audio.setSiteId(this.getSiteId());
                audio.setType(FileExUtils.getExtension(audio.getDownloadUrl()).toUpperCase());
                audio.setSortFlag(i);
                this.getAudioService().progressAudioInfo(audio);
                this.getAudioService().dao().save(audio);
            }
        }
    }

    @Override
    protected void delete0() {
        if (this.hasExtendEntity()) {
            this.getAudioService().dao()
                    .deleteByContentIdAndBackup(this.getContentEntity().getId(), this.getOperatorUName());
        }
    }

    @Override
    public void copyTo0(CmsContentDO newContent, Integer copyType) {
        if (this.hasExtendEntity() && ContentCopyType.isIndependence(copyType)) {
            List<CmsAudioDO> audioList = this.getAudioService().getAlbumAudioList(this.getContentEntity().getId());
            for (CmsAudioDO audio : audioList) {
                audio.setId(IdUtils.getSnowflakeId());
                audio.setContentId(newContent.getId());
                audio.setSiteId(newContent.getSiteId());
                this.getAudioService().dao().save(audio);
            }
        }
    }

    private CmsAudioService getAudioService() {
        if (this.audioService == null) {
            this.audioService = SpringUtils.getBean(CmsAudioService.class);
        }
        return this.audioService;
    }

    @Override
    public void moveTo0() {}
}
