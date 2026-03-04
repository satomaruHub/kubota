package com.hackathon.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

/**
 * ユーザーアイコン画像の保存・ファイル名生成を担当するサービス。
 */
@Service
public class IconStorageService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png", "image/gif");
    private static final long MAX_SIZE_BYTES = 2 * 1024 * 1024; // 2MB

    private final Path iconsDir;

    public IconStorageService(@Value("${app.upload.dir:./uploads}") String uploadDir) {
        this.iconsDir = Paths.get(uploadDir).resolve("icons").toAbsolutePath();
    }

    /**
     * アップロードされた画像を検証する。許可タイプ・サイズ外の場合は例外。
     *
     * @param file アップロードファイル
     * @throws IllegalArgumentException 未対応の Content-Type またはサイズ超過
     */
    public void validateIcon(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return;
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.split(";")[0].trim())) {
            throw new IllegalArgumentException("アイコンは JPEG / PNG / GIF のいずれかにしてください");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new IllegalArgumentException("アイコンは 2MB 以下にしてください");
        }
    }

    /**
     * アイコンを保存し、保存したファイル名（拡張子付き）を返す。ディレクトリが無ければ作成する。
     *
     * @param userId ユーザーID（ファイル名に使用）
     * @param file アップロードファイル（空の場合は何もしない）
     * @return 保存したファイル名（例: 123.png）。未保存の場合は null
     * @throws IOException 保存時の入出力例外
     */
    public String saveIcon(Long userId, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }
        validateIcon(file);
        Files.createDirectories(iconsDir);
        String ext = getExtension(file.getContentType());
        String fileName = userId + "." + ext;
        Path target = iconsDir.resolve(fileName);
        file.transferTo(target.toFile());
        return fileName;
    }

    private static String getExtension(String contentType) {
        if (contentType == null) {
            return "png";
        }
        String base = contentType.split(";")[0].trim();
        return switch (base) {
            case "image/jpeg" -> "jpg";
            case "image/png" -> "png";
            case "image/gif" -> "gif";
            default -> "png";
        };
    }
}
