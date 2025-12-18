package data;

import java.io.Serial;
import java.io.Serializable;

public class DiaryEntry implements Serializable {

    @Serial
    private static final long serialVersionUID = 2575795515784542611L;
    private int id;
    private String title;
    private String content;


    public DiaryEntry() {
    }

    public DiaryEntry(int id, String title, String content) {
        this.id = id;
        this.title = title;
        this.content = content;
    }

    /**
     * 获取
     * @return id
     */
    public int getId() {
        return id;
    }

    /**
     * 设置
     * @param id
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * 获取
     * @return title
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置
     * @param title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取
     * @return content
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置
     * @param content
     */
    public void setContent(String content) {
        this.content = content;
    }

    public String toString() {
        return "DiaryEntry{id = " + id + ", title = " + title + ", content = " + content + "}";
    }
}
