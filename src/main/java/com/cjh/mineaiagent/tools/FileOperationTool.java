package com.cjh.mineaiagent.tools;


import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import com.cjh.mineaiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class FileOperationTool {

    @Tool(description = "read content from file")
    public  String readFile(@ToolParam(description = "the name of file which to read") String fileName){
        String filePath= FileConstant.FILE_SAVE_DIR+"/"+fileName;
        try {
            return FileUtil.readUtf8String(filePath);
        } catch (IORuntimeException e) {
            return "Error File Read: "+e.getMessage();
        }

    }

    @Tool(description = "write content to a file")
    public  String writeFile(@ToolParam(description = "the name of file which to write") String fileName
                            ,@ToolParam(description = "the content which will write into the file") String content){
        try {
            String filePath= FileConstant.FILE_SAVE_DIR+"/"+fileName;
            FileUtil.mkdir(FileConstant.FILE_SAVE_DIR);
            FileUtil.writeUtf8String(content,filePath);
            return "successful write to file";
        } catch (IORuntimeException e) {
            return "Error write to file:"+e.getMessage();
        }

    }
}
