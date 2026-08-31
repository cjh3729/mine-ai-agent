package com.cjh.mineaiagent.rag;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
//import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.annotation.DirtiesContext;
//
//import java.util.List;
//
//
//@SpringBootTest
//
//class PgVectorVectorStoreConfigTest {
//
//    @Resource
//    PgVectorStore pgVectorStore;
//    @Resource
//    LoveAppDocumentLoader loveAppDocumentLoader;
//    @Test
//    void pgVectorStore() throws InterruptedException {
//        List<Document> documents = loveAppDocumentLoader.loadMarkdown();
//        List<Document> splitDocs = new TokenTextSplitter().split(documents);
//// Add the documents to PGVector
//        //这里因为底层dashscopeEmbedding模型的问题，所以只能手动分批存储了，就是，虽然pgvector采用分批策略了，但是底层却没有真的把请求分批
//        for (Document splitDoc : splitDocs) {
//            pgVectorStore.add(List.of(splitDoc));
//        }
//
//
//// Retrieve documents similar to a query
//        List<Document> results = this.pgVectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(3).build()); }
//}