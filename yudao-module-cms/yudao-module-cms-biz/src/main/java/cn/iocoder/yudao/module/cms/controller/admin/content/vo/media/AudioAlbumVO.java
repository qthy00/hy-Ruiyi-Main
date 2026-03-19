package cn.iocoder.yudao.module.cms.controller.admin.content.vo.media;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsAudioDO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 11:04
 **/
@Getter
@Setter
public class AudioAlbumVO extends ContentVO {

    private List<CmsAudioDO> audioList;

    public static AudioAlbumVO newInstance(CmsContentDO content, List<CmsAudioDO> audioList) {
        AudioAlbumVO vo = new AudioAlbumVO();
        vo.initByContent(content, true);
        vo.setAudioList(audioList);
        return vo;
    }
}
