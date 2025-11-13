package com.jemmy.framework.utils.file;

import org.apache.commons.io.FileUtils;
import org.springframework.core.io.ClassPathResource;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.stream.Collectors;

public class ClassPathResourceReader {

    // 文件路径
    private final String path;

    // 文件内容
    private String content;

    public ClassPathResourceReader(String path) {
        this.path = path;
    }

    public String getContent() {
        if (content == null) {
            try {
                ClassPathResource resource = new ClassPathResource(path);
                BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()));
                content = reader.lines().collect(Collectors.joining("\n"));
                reader.close();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }

        return content;
    }

    public static File getFile(String path) throws IOException {
        ClassPathResource classPathResource = new ClassPathResource(path);

        // 判断文件是否存在
        if (!classPathResource.exists()) {
            return null;
        }

        // 获取文件后缀
        String suffix = path.substring(path.lastIndexOf("."));
        // 获取文件名
        String name = path.substring(path.lastIndexOf("/") + 1, path.lastIndexOf("."));

        File targetFile = File.createTempFile(name, suffix);
        FileUtils.copyInputStreamToFile(classPathResource.getInputStream(), targetFile);

        return targetFile;
    }

    public static String getContent(String path) {
        return ClassPathResourceReader.of(path).getContent();
    }

    public static ClassPathResourceReader of(String path) {
        return new ClassPathResourceReader(path);
    }
}
