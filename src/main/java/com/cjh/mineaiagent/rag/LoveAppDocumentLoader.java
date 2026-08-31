package com.cjh.mineaiagent.rag;


import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


@Component
@Slf4j
public class LoveAppDocumentLoader {
    @Autowired
    private final ResourcePatternResolver resource;

    public LoveAppDocumentLoader( ResourcePatternResolver resource) {
        this.resource = resource;
    }

    public List<Document> loadMarkdown() {
        List<Document> list=new ArrayList<>();
        try {
            Resource[] resources = resource.getResources("classpath:document/*.md");
            for (Resource res: resources) {
                String filename = res.getFilename();
                if(filename==null)
                    filename="";
                String status=filename.substring(filename.length()-6,filename.length()-4);
                MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                        .withHorizontalRuleCreateDocument(true)
                        .withIncludeCodeBlock(false)
                        .withIncludeBlockquote(false)
                        .withAdditionalMetadata("filename", filename)
                        .withAdditionalMetadata("status",status)
                        .build();
                List<Document> documents = new MarkdownDocumentReader(res, config).get();
                list.addAll(documents);
            }
        } catch (IOException e) {
           log.error("markdown文档加载失败",e);
        }
        return list;
    }
}
