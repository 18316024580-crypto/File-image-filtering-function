package demo1;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ImageFinder {
    private static final Set<String> IMAGE_EXTENSIONS = new HashSet<String>() {{//建立一个图片后缀名的搜索库，把全部的图片后缀放在一个HashSet里面这样可以保正搜索最快
        add("jpg");
        add("jpeg");
        add("png");
        add("gif");
        add("bmp");
        add("webp");
    }};

    public static List<File> findImages(String folderPath) throws IOException {//主程序方法，使用此方法传入一个文件夹路径，主查找功能
        Path startPath = Paths.get(folderPath);//通过Path包装文件夹
        List<File> imageFiles = new ArrayList<>();//建立有一个新的集合，用来装过滤好的文件

        Files.walkFileTree(startPath, new SimpleFileVisitor<Path>() {//使用Files.walkFileTree递归遍历整个目录树// 通过匿名内部类SimpleFileVisitor重写visitFile和visitFileFailed方法，// 分别处理正常文件和访问失败的情况
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                if (isImageFile(file)) {
                    imageFiles.add(file.toFile());
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) throws IOException {
                System.err.println("无法访问文件: " + file + " - " + exc.getMessage());
                return FileVisitResult.CONTINUE;//File.walkTree的内置方法CONTINUE,跳过不符合或者符和条件的文件继续，实现遍历和递归
            }
        });

        return imageFiles;
    }

    private static boolean isImageFile(Path filePath) {/**
     * 判断一个文件是否为图片文件（根据扩展名，不区分大小写）
     * @param filePath 文件的Path对象
     * @return true表示是图片，false表示不是
     */
        String fileName = filePath.getFileName().toString();
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return false;
        }
        String extension = fileName.substring(dotIndex + 1).toLowerCase();
        return IMAGE_EXTENSIONS.contains(extension);
    }

    public static void main(String[] args) {
        try {
            List<File> images = findImages(""); // 改成你的实际路径
            System.out.println("找到 " + images.size() + " 个图片文件：");
            for (File f : images) {//通过遍历输出符合条件的文件路径
                System.out.println(f.getAbsolutePath());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}