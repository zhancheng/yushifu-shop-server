package com.jemmy.framework.component.resources.video;

import com.jemmy.framework.utils.file.FileUtils;
import org.jcodec.api.FrameGrab;
import org.jcodec.api.JCodecException;
import org.jcodec.common.io.NIOUtils;
import org.jcodec.common.model.Picture;
import org.jcodec.scale.AWTUtil;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class VideoUtils {

    /**
     * 获取视频封面
     * @param video 视频文件
     * @return 封面文件
     */
    public static File getCover(File video) throws IOException, JCodecException {
             Picture picture = FrameGrab.createFrameGrab(NIOUtils.readableChannel(video))
                     .seekToSecondPrecise(1.0)
                     .getNativeFrame();
             BufferedImage img = AWTUtil.toBufferedImage(picture);
        return FileUtils.bufferedImageToFile(img);
    }
}
