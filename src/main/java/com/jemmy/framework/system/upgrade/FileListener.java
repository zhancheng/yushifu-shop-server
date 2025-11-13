package com.jemmy.framework.system.upgrade;

import com.jemmy.framework.utils.SpringBeanUtils;
import org.apache.commons.io.monitor.FileAlterationListenerAdaptor;
import org.springframework.core.env.Environment;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

public class FileListener extends FileAlterationListenerAdaptor {

    // 监听文件修改
    @Override
    public void onFileChange(File file) {
        Environment env = SpringBeanUtils.getBean(Environment.class);
        // 获取 profiles
        String profiles = env.getProperty("spring.profiles.active");
        // 获取端口
        String port = env.getProperty("server.port");
        // 构建执行命令
        String cmd = "nohup java -Dloader.path=/project/lib/3.0 -jar " + file.getAbsolutePath() + " --spring.profiles.active=" + profiles + " --server.port=" + port;
        System.out.println(cmd);
        // 执行命令
        ArrayList<String> commands = new ArrayList<>(Arrays.asList(cmd.split(" ")));

        ProcessBuilder pb = new ProcessBuilder(commands);
        pb.redirectErrorStream(true);

        try {
            pb.start(); //启动进程
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // 退出
        System.exit(0);
    }

}
