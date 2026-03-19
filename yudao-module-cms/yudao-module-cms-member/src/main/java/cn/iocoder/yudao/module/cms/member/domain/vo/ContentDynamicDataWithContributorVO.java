package cn.iocoder.yudao.module.cms.member.domain.vo;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentDynamicDataVO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/12 05:58
 **/
@Getter
@Setter
@NoArgsConstructor
public class ContentDynamicDataWithContributorVO extends ContentDynamicDataVO {

    private ContributorVO contributor;

    public ContentDynamicDataWithContributorVO(ContentDynamicDataVO vo) {
        this.setContentId(vo.getContentId());
        this.setContributorId(vo.getContributorId());
        this.setLikes(vo.getLikes());
        this.setComments(vo.getComments());
        this.setViews(vo.getViews());
        this.setFavorites(vo.getFavorites());
    }
}
