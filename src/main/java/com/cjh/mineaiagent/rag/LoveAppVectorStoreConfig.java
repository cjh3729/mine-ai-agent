package com.cjh.mineaiagent.rag;


import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class LoveAppVectorStoreConfig {
    @Resource
    LoveAppDocumentLoader loveAppDocumentLoader;
    @Resource
    MyTokenTextSplitter myTokenTextSplitter;
    @Resource
    MyKeyWordEnricher myKeyWordEnricher;
    @Bean
    SimpleVectorStore loveAppVectorStore(EmbeddingModel dashscopeEmbeddingModel){
        List<Document> list=loveAppDocumentLoader.loadMarkdown();
        SimpleVectorStore vectorStore=SimpleVectorStore.builder(dashscopeEmbeddingModel).build();
        //基于spring官方的切词器切分
//        List<Document> splitDocs = myTokenTextSplitter.splitCustomized(list);
//        vectorStore.add(splitDocs);
        list=myKeyWordEnricher.enrichDocuments(list);
        vectorStore.add(list);
        return  vectorStore;
    }

}
