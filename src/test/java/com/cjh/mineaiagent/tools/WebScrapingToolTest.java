package com.cjh.mineaiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WebScrapingToolTest {

    @Test
    void scrapWebPage() {
        WebScrapingTool webScrapingTool=new WebScrapingTool();
        String url="https://mc.kurogames-ads.com/download/?pkg_id=A1449&page_id=FFfqpAlbPW&utm_source=baidu&bd_vid=10762845941607792738";
        String s = webScrapingTool.scrapWebPage(url);
        System.out.println(s);
    }
}