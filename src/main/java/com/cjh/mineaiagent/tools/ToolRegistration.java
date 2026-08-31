package com.cjh.mineaiagent.tools;


import com.alibaba.dashscope.tools.ToolCallBase;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ToolRegistration {

    @Value("${spring.ai.websearch.api-key}")
    private String apiKey;

    @Bean
    public ToolCallback[] allTools(
            FileOperationTool     fileOperationTool,
            ResourceDownloadTool     resourceDownloadTool,
            TerminalOperationTool   terminalOperationTool,
            WebScrapingTool    webScrapingTool,
            WebSearchTool  webSearchTool,
            PDFGenerationTool    pdfGenerationTool,
            TerminateTool terminateTool
    ){
        return ToolCallbacks.from(
                fileOperationTool,
                resourceDownloadTool,
                terminalOperationTool,
                webScrapingTool,
                webSearchTool,
                pdfGenerationTool,
                terminateTool
        );
    }
}
