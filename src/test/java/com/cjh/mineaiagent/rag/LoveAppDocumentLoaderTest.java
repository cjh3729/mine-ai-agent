package com.cjh.mineaiagent.rag;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LoveAppDocumentLoaderTest {
    @Resource
    LoveAppDocumentLoader loveAppDocumentLoader;
    @Test
    void loadMarkdown() {
        loveAppDocumentLoader.loadMarkdown();
    }
}