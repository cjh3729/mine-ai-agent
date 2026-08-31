package com.cjh.mineaiagent.tools;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class FileOperationToolTest {

    @Test
    void readFile() {
        FileOperationTool fileOperationTool=new FileOperationTool();
        String fileName="test.txt";
        String s = fileOperationTool.readFile(fileName);
        System.out.println(s);
    }

    @Test
    void writeFile() {
        FileOperationTool fileOperationTool=new FileOperationTool();
        fileOperationTool.writeFile("test.txt","这是我的文件工具测试文本");
    }
}