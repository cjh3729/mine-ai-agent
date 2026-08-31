package com.cjh.mineaiagent.tools;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class PDFGenerationToolTest {

    @Test
    public void testGeneratePDF() {
        PDFGenerationTool tool = new PDFGenerationTool();
        String fileName = "测试文本转换pdf.pdf";
        String content = "开始测试转换成pdf文件";
        String result = tool.generatePDF(fileName, content);
        assertNotNull(result);
    }
}
