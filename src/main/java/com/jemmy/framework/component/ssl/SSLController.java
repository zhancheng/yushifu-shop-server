package com.jemmy.framework.component.ssl;

import com.jemmy.config.RequestPath;
import com.jemmy.framework.auto.admin.Admin;
import com.jemmy.framework.auto.admin.AutoAdmin;
import com.jemmy.framework.auto.admin.AutoMenu;
import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.auto.api.annotation.Post;
import com.jemmy.framework.auto.param.AutoParam;
import com.jemmy.framework.component.message.Message;
import com.jemmy.framework.component.message.MessageSource;
import com.jemmy.framework.component.message.MessageType;
import com.jemmy.framework.controller.JpaController;
import com.jemmy.framework.utils.file.ZipUtil;
import com.jemmy.framework.utils.result.Result;
import jakarta.annotation.PostConstruct;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;

@AutoAPI
public class SSLController extends JpaController<SSL, SSLRepository> {

    @AutoAdmin(operating = SSLTableOperation.class)
    @AutoMenu(hidden = true)
    public static class _Page extends Admin<SSL, SSLController> {

        @Post(path = RequestPath.ADMIN)
        public Result<?> deploy(@AutoParam String uuid, @AutoParam(title = "ZIP文件") MultipartFile file) throws IOException, InterruptedException {
            SSL ssl = jpaController.controller.findByUuid(uuid).get();

            String path = ssl.getPath();

            // 判断路径最后是否是有斜杠
            if (!path.endsWith("/")) {
                path += "/";
            }

            // 解压文件
            ZipUtil.unzip(file, path);
            // 执行nginx重载命令
            ProcessBuilder processBuilder = new ProcessBuilder();
            // 指定命令
            processBuilder.command("nginx", "-s", "reload");

            Process process = processBuilder.start();

            int exitCode = process.waitFor();

            if (exitCode != 0) {
                return Result.HTTP500("nginx执行重载失败，请重试或手动执行");
            }

            ssl.setDeployDate(new Date());
            ssl.save();

            return Result.HTTP200();
        }

    }

//    @PostConstruct
//    private void init() {
//        scheduledReminder();
//    }

    // 每天早上9点
    @Scheduled(cron = "0 0 9 * * ?")
    public void scheduledReminder() {
        List<SSL> list = repository.findAllAboutToExpire();

        for (SSL ssl : list) {
            Message message = new Message(MessageType.WARNING, MessageSource.SYSTEM, "SSL证书到期提醒", "证书 " + ssl.getDomain() + " " + ssl.getValidDate() + "，请及时更新");
            message.save();
        }
    }
}
