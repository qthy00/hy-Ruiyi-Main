package cn.iocoder.yudao.module.infra.tools;

import org.springframework.stereotype.Component;
import us.codecraft.webmagic.Page;
import us.codecraft.webmagic.Site;
import us.codecraft.webmagic.processor.PageProcessor;

/**
 * @author hy-yfd
 * @date 2024年10月18日 16:07
 */
@Component
public class MySpiderProcessor  implements PageProcessor {

    private Site site = Site.me().setRetryTimes(3).setSleepTime(1000);

    @Override
    public void process(Page page) {
        // 定义如何抓取页面上的内容
        page.putField("title", page.getHtml().xpath("//title/text()").toString());

        // 抓取下一页的链接
        page.addTargetRequests(page.getHtml().links().regex("(https://github\\.com/\\w+/\\w+)").all());
    }

    @Override
    public Site getSite() {
        return site;
    }
}
