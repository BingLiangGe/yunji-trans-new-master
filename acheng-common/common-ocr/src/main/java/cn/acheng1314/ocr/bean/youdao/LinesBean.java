package cn.acheng1314.ocr.bean.youdao;

import lombok.Data;

import java.util.List;

/**
 * 有道ocr行数据实体
 */
@Data
public class LinesBean {
    /**
     * boundingBox : 1,0,24,0,24,22,1,22
     * text_height : 26
     * words : [{"boundingBox":"1,0,24,0,24,22,1,22","word":"/**"}]
     * text : /**
     * lang : zh
     */

    private String boundingBox;
    private int text_height;
    private String text;
    private String lang;
    private List<WordsBean> words;

    public String getBoundingBox() {
        return boundingBox;
    }

    public void setBoundingBox(String boundingBox) {
        this.boundingBox = boundingBox;
    }

    public int getText_height() {
        return text_height;
    }

    public void setText_height(int text_height) {
        this.text_height = text_height;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public List<WordsBean> getWords() {
        return words;
    }

    public void setWords(List<WordsBean> words) {
        this.words = words;
    }


}