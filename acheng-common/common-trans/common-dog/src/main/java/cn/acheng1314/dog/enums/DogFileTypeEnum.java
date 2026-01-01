package cn.acheng1314.dog.enums;

import lombok.Getter;

public enum DogFileTypeEnum {

    PDF(2),
    PPT(3),
    PPTX(3),
    EXCEL(3),
    DOCX(3),
    XLS(3),
    XLSX(3),
    DOC(3);

    @Getter
    private final Integer value;

    DogFileTypeEnum(Integer value) {
        this.value = value;
    }

    public static DogFileTypeEnum getTypeValue(String name){
        DogFileTypeEnum[] values = DogFileTypeEnum.values();
        for (DogFileTypeEnum value : values) {
            if (value.name().equals(name.toUpperCase())){
                return value;
            }
        }
        return null;
    }
}
