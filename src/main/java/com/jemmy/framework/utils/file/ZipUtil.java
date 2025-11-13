package com.jemmy.framework.utils.file;

import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class ZipUtil {

    /**
     * 将 MultipartFile 类型的 zip 文件解压到指定目录
     *
     * @param zipFile      要解压的 MultipartFile 类型的 zip 文件
     * @param destDirPath  解压后的目标目录路径
     * @throws IOException 解压过程中可能产生的 IO 异常
     */
    public static void unzip(MultipartFile zipFile, String destDirPath) throws IOException {
        File destDir = new File(destDirPath);
        if (!destDir.exists()) {
            if (!destDir.mkdirs()) {
                throw new IOException("创建目标目录失败");
            }
        }
        // 使用 ZipInputStream 读取 zip 文件流
        ZipInputStream zis = new ZipInputStream(zipFile.getInputStream());
        ZipEntry entry = zis.getNextEntry();
        while (entry != null) {
            String filePath = destDirPath + entry.getName();
            if (!entry.isDirectory()) {
                extractFile(zis, filePath);
            } else {
                // 如果是目录，则创建目录
                File dir = new File(filePath);
                if (!dir.exists() && !dir.mkdirs()) {
                    throw new IOException("创建目标目录失败");
                }
            }
            zis.closeEntry();
            entry = zis.getNextEntry();
        }
    }

    /**
     * 从 ZipInputStream 中提取文件到指定路径
     *
     * @param zis       ZipInputStream 对象
     * @param filePath  文件输出路径
     * @throws IOException 读取或写入文件过程中产生的异常
     */
    private static void extractFile(ZipInputStream zis, String filePath) throws IOException {
        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(filePath))) {
            byte[] buffer = new byte[4096];
            int len;
            while ((len = zis.read(buffer)) != -1) {
                bos.write(buffer, 0, len);
            }
        }
    }
}
