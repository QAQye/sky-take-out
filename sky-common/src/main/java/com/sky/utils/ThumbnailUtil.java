package com.sky.utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Data
@AllArgsConstructor
@Slf4j
public class ThumbnailUtil {
    /**
     * 将图片字节数据读取为可处理的图片对象。
     */
    public static BufferedImage readImage(byte[] imageBytes) throws IOException {
        if (imageBytes == null || imageBytes.length == 0) {
            throw new IllegalArgumentException("图片内容不能为空");
        }
//        声明并创建一个资源原图内容的 byte[] imageBytes 包装成一个输入流这样 ImageIO.read(input) 就能从中读取并解码图片。
        try (ByteArrayInputStream input = new ByteArrayInputStream(imageBytes)) {
            BufferedImage image = ImageIO.read(input);
            if (image ==null){
                throw new IOException("无法识别的格式或者图片已经损坏");
            }
            return image;
        }
    }
    // 实现等比例缩放
    public static BufferedImage createThumbnail(BufferedImage original,int maxWidth,int maxHeight){
        if(original ==null){
            throw new IllegalArgumentException("原图不能为空");
        }
        // 1.获取到原图的宽高
        int originalWidth = original.getWidth();
        int originalHeight = original.getHeight();
        double scale;
        // 0表示不限制这一边；负数不允许
        if (maxWidth < 0 || maxHeight < 0) {
            throw new IllegalArgumentException("缩略图宽高不能为负数");
        } else if(maxHeight==0&&maxWidth==0){
            throw new IllegalArgumentException("缩略图的最大宽高必须指定有一个大于0");
        } else if (maxHeight==0) {
            scale = (double) maxWidth / originalWidth;
        } else if (maxWidth==0) {
            scale =(double) maxHeight / originalHeight;
        }
        else{
            // 2. 计算缩放比例，取出最小的哪一个作为两边的缩放比例
            scale = Math.min((double) maxWidth / originalWidth, (double) maxHeight / originalHeight);
        }
        scale = Math.min(scale, 1.0);
//        3.计算目标尺寸
        int targetWidth =Math.max(1,(int) Math.round(originalWidth*scale));
        int targetHeight = Math.max(1,(int) Math.round(originalHeight*scale));
//        4.创建新画布，使用适合保存为JPG格式的RGB格式
        BufferedImage thumbnail =new BufferedImage(targetWidth,targetHeight,BufferedImage.TYPE_INT_RGB);
//        5.重新绘制到新的画布上
        Graphics2D graphics =thumbnail.createGraphics();
        try{
//            JPG不支持透明
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0,0,targetWidth,targetHeight);
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.drawImage(original,0,0,targetWidth,targetHeight,null);
        }
        finally {
            graphics.dispose();
        }
        return thumbnail;
    }
//    保存图片功能将生成的JPG图片保存再电脑上
    public static String saveJpg(BufferedImage thumbnail, String path) throws IOException {
        StringBuilder stringBuilder = new StringBuilder("D:/sky-take-out/uploads/thumbnails");
        StringBuilder returnString = new StringBuilder("/images/thumbnails/");
        //        返回给前端的路径
        String returnpath=returnString.append(path).toString();
//        保存到磁盘的路径
        path = stringBuilder.append("/").append(path).toString();
        if (thumbnail == null) {
            throw new IllegalArgumentException("缩略图不能为空");
        }
        if (path == null) {
            throw new IllegalArgumentException("保存路径不能为空");
        }
        Path outputPath = Paths.get(path);
        // 确保目标文件所在的目录存在
        Path parent = outputPath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        // 将内存中的图片编码为JPG，并写入磁盘
        boolean success = ImageIO.write(thumbnail, "jpg", outputPath.toFile()
        );
        if (!success) {
            throw new IOException("没有可用的JPG图片编码器");
        }
        return returnpath;
    }
}
