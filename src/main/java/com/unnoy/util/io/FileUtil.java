package com.unnoy.util.io;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件操作工具类，提供文件的读写、复制/移动/删除、目录遍历、文件信息获取等操作。
 *
 * <p>适用场景：
 * <ul>
 *   <li>读写文本配置文件或日志</li>
 *   <li>批量处理文件（复制、删除、遍历）</li>
 *   <li>获取文件扩展名、大小等信息</li>
 * </ul>
 *
 * <p>设计原则：
 * <ul>
 *   <li>默认编码 UTF-8</li>
 *   <li>所有创建/复制操作自动创建父目录</li>
 *   <li>删除操作失败返回 false，不抛异常</li>
 * </ul>
 */
public final class FileUtil {

    private FileUtil() {
    }

    // ==================== 读文件 ====================

    /**
     * 读取文件的全部文本内容（UTF-8）。
     *
     * <p>应用场景：读取配置文件、读取模板文件内容。
     *
     * @param file 文件
     * @return 文件内容字符串，文件不存在返回 null
     */
    public static String readToString(File file) {
        if (file == null || !file.exists()) {
            return null;
        }
        try {
            return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * 根据路径读取文件的全部文本内容（UTF-8）。
     */
    public static String readToString(String filePath) {
        if (filePath == null) {
            return null;
        }
        return readToString(new File(filePath));
    }

    /**
     * 将输入流读为字符串（UTF-8）。
     * 委托给 StreamUtil。
     */
    public static String readToString(InputStream is) {
        return StreamUtil.toString(is);
    }

    /**
     * 按行读取文件所有内容。
     *
     * <p>应用场景：逐行处理日志文件、解析 CSV 文件。
     *
     * @param file 文件
     * @return 行列表，文件不存在返回空列表
     */
    public static List<String> readLines(File file) {
        if (file == null || !file.exists()) {
            return new ArrayList<>();
        }
        try {
            return Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    /**
     * 读取文件为字节数组。
     *
     * <p>应用场景：读取图片、二进制文件。
     */
    public static byte[] readToBytes(File file) {
        if (file == null || !file.exists()) {
            return null;
        }
        try {
            return Files.readAllBytes(file.toPath());
        } catch (IOException e) {
            return null;
        }
    }

    // ==================== 写文件 ====================

    /**
     * 将字符串写入文件。
     *
     * <p>应用场景：生成配置文件、导出报告。
     *
     * @param file    目标文件
     * @param content 文件内容
     * @param append  是否追加（true=追加，false=覆盖）
     */
    public static void writeString(File file, String content, boolean append) {
        if (file == null || content == null) {
            return;
        }
        ensureParentDir(file);
        try {
            Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8),
                    append ? StandardOpenOption.APPEND : StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            // silently fail
        }
    }

    /**
     * 将行列表写入文件（覆盖模式）。
     *
     * @param file  目标文件
     * @param lines 行内容列表
     */
    public static void writeLines(File file, List<String> lines) {
        if (file == null || lines == null) {
            return;
        }
        ensureParentDir(file);
        try {
            Files.write(file.toPath(), lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            // silently fail
        }
    }

    /**
     * 将字节数组写入文件。
     *
     * <p>应用场景：保存网络下载的图片或文件。
     */
    public static void writeBytes(File file, byte[] data) {
        if (file == null || data == null) {
            return;
        }
        ensureParentDir(file);
        try {
            Files.write(file.toPath(), data);
        } catch (IOException e) {
            // silently fail
        }
    }

    // ==================== 复制 ====================

    /**
     * 复制文件。
     *
     * <p>应用场景：备份配置文件、拷贝模板文件。
     *
     * @param src  源文件
     * @param dest 目标文件
     */
    public static void copyFile(File src, File dest) {
        if (src == null || dest == null || !src.exists()) {
            return;
        }
        ensureParentDir(dest);
        try {
            Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            // silently fail
        }
    }

    /**
     * 递归复制目录。
     *
     * <p>应用场景：复制整个模板目录到目标位置。
     *
     * @param srcDir  源目录
     * @param destDir 目标目录
     */
    public static void copyDir(File srcDir, File destDir) {
        if (srcDir == null || destDir == null || !srcDir.isDirectory()) {
            return;
        }
        try {
            Files.walkFileTree(srcDir.toPath(), new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                    Path targetPath = destDir.toPath().resolve(srcDir.toPath().relativize(dir));
                    Files.createDirectories(targetPath);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.copy(file, destDir.toPath().resolve(srcDir.toPath().relativize(file)),
                            StandardCopyOption.REPLACE_EXISTING);
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            // silently fail
        }
    }

    // ==================== 移动 ====================

    /**
     * 移动文件（可用于重命名）。
     */
    public static void moveFile(File src, File dest) {
        if (src == null || dest == null || !src.exists()) {
            return;
        }
        ensureParentDir(dest);
        try {
            Files.move(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            // silently fail
        }
    }

    /**
     * 移动目录。
     */
    public static void moveDir(File srcDir, File destDir) {
        copyDir(srcDir, destDir);
        deleteDir(srcDir);
    }

    // ==================== 删除 ====================

    /**
     * 删除文件。
     *
     * @return true 表示成功
     */
    public static boolean deleteFile(File file) {
        if (file == null || !file.exists()) {
            return true;
        }
        try {
            Files.delete(file.toPath());
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * 递归删除目录（包括所有子文件和子目录）。
     *
     * <p>应用场景：清理临时目录、卸载时删除应用数据目录。
     *
     * @return true 表示成功
     */
    public static boolean deleteDir(File dir) {
        if (dir == null || !dir.exists()) {
            return true;
        }
        try {
            Files.walkFileTree(dir.toPath(), new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.delete(file);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path directory, IOException exc) throws IOException {
                    Files.delete(directory);
                    return FileVisitResult.CONTINUE;
                }
            });
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * 清空目录中的所有文件，但不删除目录本身。
     *
     * <p>应用场景：清空日志目录或缓存目录。
     */
    public static boolean cleanDir(File dir) {
        if (dir == null || !dir.isDirectory()) {
            return false;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return true;
        }
        for (File file : files) {
            if (file.isDirectory()) {
                deleteDir(file);
            } else {
                deleteFile(file);
            }
        }
        return true;
    }

    // ==================== 创建 ====================

    /**
     * 递归创建目录。
     *
     * @return true 表示目录已存在或创建成功
     */
    public static boolean createDir(String dirPath) {
        if (dirPath == null) {
            return false;
        }
        File dir = new File(dirPath);
        if (dir.exists()) {
            return dir.isDirectory();
        }
        return dir.mkdirs();
    }

    /**
     * 创建空文件及其父目录。
     *
     * @return true 表示文件已存在或创建成功
     */
    public static boolean createFile(File file) {
        if (file == null) {
            return false;
        }
        if (file.exists()) {
            return file.isFile();
        }
        ensureParentDir(file);
        try {
            return file.createNewFile();
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * 在系统临时目录创建临时文件。
     *
     * @param prefix 文件名前缀，如 "upload_"
     * @param suffix 文件后缀，如 ".tmp"
     * @return 临时文件对象
     */
    public static File createTempFile(String prefix, String suffix) {
        try {
            return File.createTempFile(prefix != null ? prefix : "tmp_",
                    suffix != null ? suffix : ".tmp");
        } catch (IOException e) {
            return null;
        }
    }

    // ==================== 文件信息 ====================

    /**
     * 获取文件扩展名（不含点号，小写）。
     *
     * <p>应用场景：根据文件扩展名判断文件类型。
     *
     * @return 如 "txt"、"jpg"，无扩展名返回空串
     */
    public static String getExtension(File file) {
        if (file == null) {
            return "";
        }
        return getExtension(file.getName());
    }

    /**
     * 从文件名获取扩展名。
     */
    public static String getExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf('.') < 0) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
    }

    /**
     * 获取不带扩展名的文件名。
     */
    public static String getNameWithoutExtension(File file) {
        if (file == null) {
            return "";
        }
        String name = file.getName();
        int dotIndex = name.lastIndexOf('.');
        return dotIndex > 0 ? name.substring(0, dotIndex) : name;
    }

    /**
     * 计算文件或目录的大小（字节）。
     * 目录则递归统计所有子文件的总大小。
     */
    public static long getSize(File file) {
        if (file == null || !file.exists()) {
            return 0;
        }
        if (file.isFile()) {
            return file.length();
        }
        long size = 0;
        File[] files = file.listFiles();
        if (files != null) {
            for (File f : files) {
                size += getSize(f);
            }
        }
        return size;
    }

    /**
     * 将字节数格式化为可读字符串，如 "1.5 MB"。
     *
     * <p>应用场景：前端展示文件大小。
     */
    public static String getSizeString(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        if (bytes < 1024 * 1024) {
            return String.format("%.1f KB", bytes / 1024.0);
        }
        if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", bytes / (1024.0 * 1024));
        }
        return String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024));
    }

    /**
     * 判断文件或目录是否存在。
     */
    public static boolean exists(String filePath) {
        return filePath != null && new File(filePath).exists();
    }

    // ==================== 遍历 ====================

    /**
     * 列出目录下所有文件（不含子目录中的文件）。
     *
     * @param dirPath 目录路径
     * @return 文件列表，目录不存在返回空列表
     */
    public static List<File> listFiles(String dirPath) {
        return listFiles(new File(dirPath), null, false);
    }

    /**
     * 列出目录下满足条件的文件。
     *
     * <p>应用场景：统计某目录下所有 .log 文件。
     *
     * @param dir       目录
     * @param extension 文件扩展名过滤（如 "txt"），null 不过滤
     * @param recursive 是否递归子目录
     * @return 文件列表
     */
    public static List<File> listFiles(File dir, String extension, boolean recursive) {
        List<File> result = new ArrayList<>();
        if (dir == null || !dir.isDirectory()) {
            return result;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return result;
        }
        for (File f : files) {
            if (f.isFile()) {
                if (extension == null || extension.equalsIgnoreCase(getExtension(f))) {
                    result.add(f);
                }
            } else if (f.isDirectory() && recursive) {
                result.addAll(listFiles(f, extension, true));
            }
        }
        return result;
    }

    /**
     * 回调式遍历目录，每遇到一个文件就执行 consumer。
     *
     * <p>应用场景：大目录遍历时避免一次性加载到内存。
     *
     * @param dir      起始目录
     * @param filter   文件过滤器，null 表示不过滤
     * @param consumer 对每个文件执行的动作
     */
    public static void walk(File dir, FileFilter filter, java.util.function.Consumer<File> consumer) {
        if (dir == null || !dir.isDirectory() || consumer == null) {
            return;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File f : files) {
            if (f.isDirectory()) {
                walk(f, filter, consumer);
            } else if (filter == null || filter.accept(f)) {
                consumer.accept(f);
            }
        }
    }

    // ==================== 判断 ====================

    /**
     * 判断文件是否为空（不存在、大小为0、目录无内容）。
     */
    public static boolean isFileEmpty(File file) {
        if (file == null || !file.exists()) {
            return true;
        }
        if (file.isFile()) {
            return file.length() == 0;
        }
        String[] items = file.list();
        return items == null || items.length == 0;
    }

    // ==================== 内部方法 ====================

    private static void ensureParentDir(File file) {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }
}
