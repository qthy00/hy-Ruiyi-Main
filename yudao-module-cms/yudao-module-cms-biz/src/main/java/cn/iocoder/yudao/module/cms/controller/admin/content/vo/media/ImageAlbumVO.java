package cn.iocoder.yudao.module.cms.controller.admin.content.vo.media;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsImageDO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 11:28
 **/
@Getter
@Setter
public class ImageAlbumVO extends ContentVO {

    private List<CmsImageDO> imageList;

    public static ImageAlbumVO newInstance(CmsContentDO content, List<CmsImageDO> images) {
        ImageAlbumVO vo = new ImageAlbumVO();
        vo.initByContent(content, true);
        vo.setImageList(images);
        return vo;
    }
}

