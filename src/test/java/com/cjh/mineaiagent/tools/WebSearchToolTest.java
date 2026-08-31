package com.cjh.mineaiagent.tools;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class WebSearchToolTest {
    @Value("${spring.ai.websearch.api-key}")
    String apiKey;
    @Test
    void baiduWebSearch() throws InterruptedException, IOException {
        WebSearchTool webSearchTool=new WebSearchTool();
        String res = webSearchTool.searchWeb("怎么解决请求断开的问题");
        System.out.println(res);
    }
}