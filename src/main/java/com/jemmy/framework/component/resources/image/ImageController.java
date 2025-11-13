package com.jemmy.framework.component.resources.image;

import com.jemmy.framework.auto.api.annotation.AutoAPI;
import com.jemmy.framework.component.resources.ResourceController;
import com.jemmy.framework.component.upload.UploadInfo;
import com.jemmy.framework.component.upload.UploadParam;
import com.jemmy.framework.component.weixin.WxNotify;
import com.jemmy.framework.utils.ClassUtils;
import com.jemmy.framework.utils.result.Result;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

@AutoAPI("Resource/Image")
public class ImageController extends ResourceController<ResourceImage, ImageRepository> {

    public ImageController() {
        WxNotify.on("wxa_media_check", data -> {
            boolean isPass = data.getJemmyJson("result").getString("suggest").equals("pass");
            String trace = data.getString("trace_id");
            updateCheckStatusByTrace(trace, isPass ? 1 : 2);
            WxNotify.emit("wxa_media_check:after", data);
        });
    }

    @Override
    public ResourceImage process(UploadInfo info) {
        // 新建资源图片对象
        ResourceImage image = new ResourceImage(info);

        BufferedImage bufferedImage;

        try {
            bufferedImage = ImageIO.read(new FileInputStream(info.getFile()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        if (bufferedImage != null) {
            // 写入图片尺寸
            image.setHeight(bufferedImage.getHeight());
            image.setWidth(bufferedImage.getWidth());
        }

        return image;
    }

    public Result<ResourceImage> upload(MultipartFile file) throws IOException {
        String type = file.getContentType();

        if (ClassUtils.isBlank(type) || !type.contains("image")) {
            return Result.HTTP400("Only image files are supported!");
        }

        UploadInfo uploadInfo = uploadController.upload(file).get();

        ResourceImage entity = this.process(uploadInfo);
        // 删除文件
        uploadInfo.delete();

        return controller.callbackSave(entity);
    }

    public Result<ResourceImage> upload(BufferedImage bi, String name, String folder) throws IOException {

        File file = File.createTempFile("resource_image", ".png");

        ImageIO.write(bi, "png", file);

        return this.upload(file, name, folder);
    }

    public Result<ResourceImage> upload(File file, String name, String folder) throws IOException {

        UploadParam param = new UploadParam();

        param.setType("image");
        param.setFolder(folder);
        param.setName(name);
        param.setOriginalName(name);
        param.setContentType("image/png");

        Result<UploadInfo> result = uploadController.upload(file, param);

        if (result.isBlank()) {
            return result.toObject();
        }

        UploadInfo uploadInfo = result.getData();

        ResourceImage entity = this.process(uploadInfo);

        uploadInfo.delete();
        file.delete();

        return controller.callbackSave(entity);
    }
}
