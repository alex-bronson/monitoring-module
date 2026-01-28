package dev.monitoring.dto;

public class RemoteScreenshotDto {

    private String fileName;
    private String path;
    private String contentType;
    private String base64;
    private long sizeBytes;

    /**
     * Возвращает значение fileName.
     */
    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    /**
     * Возвращает значение path.
     */
    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    /**
     * Возвращает значение contentType.
     */
    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    /**
     * Возвращает значение base64.
     */
    public String getBase64() {
        return base64;
    }

    public void setBase64(String base64) {
        this.base64 = base64;
    }

    /**
     * Возвращает значение sizeBytes.
     */
    public long getSizeBytes() {
        return sizeBytes;
    }

    public void setSizeBytes(long sizeBytes) {
        this.sizeBytes = sizeBytes;
    }
}
