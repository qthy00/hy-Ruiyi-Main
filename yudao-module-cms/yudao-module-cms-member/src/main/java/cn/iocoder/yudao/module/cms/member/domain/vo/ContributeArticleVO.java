/*
 * Copyright 2022-2024 兮玥(190785909@qq.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package cn.iocoder.yudao.module.cms.member.domain.vo;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Lilia
 * @Description 投稿文章数据
 * @date 2025/3/8 07:42
 **/
@Getter
@Setter
public class ContributeArticleVO {

    private Long contentId;

    private Long catalogId;

    private String title;

    private String summary;

    private String[] tags;

    private String logo;

    private String logoSrc;

    private String contentHtml;

    public static ContributeArticleVO newInstance(CmsContentDO content, CmsArticleDO articleDetail) {
        ContributeArticleVO vo = new ContributeArticleVO();
        vo.setContentId(content.getId());
        vo.setCatalogId(content.getCatalogId());
        vo.setTitle(content.getTitle());
        vo.setSummary(content.getSummary());
        vo.setTags(content.getTags());
        if (StrUtils.isNotEmpty(content.getImages())) {
            vo.setLogo(content.getImages().get(0));
        }
        vo.setContentHtml(articleDetail.getContentHtml());
        return vo;
    }
}
