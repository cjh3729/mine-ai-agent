package com.cjh.mineaiagent.tools;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;


@Component
public class WebScrapingTool {
    @Tool(description = "Scrape content from a web page")
    public  String scrapWebPage(@ToolParam(description = "Url of the web page to scrap") String url){
        try {
            Document doc = Jsoup.connect(url).get();
            return doc.html();
        } catch (Exception e) {
            return "Error Scrape Web Page:"+e.getMessage();
        }

    }
}
