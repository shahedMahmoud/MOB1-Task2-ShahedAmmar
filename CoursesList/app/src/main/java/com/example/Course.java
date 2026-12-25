package com.example;

/**
 * كلاس بيانات بسيط (Model Class) يمثل مساقاً جامعياً واحداً.
 * يحتوي على صورة المساق، اسمه، رمزه، أيقونته الصغيرة، عدد الدروس، ووصف مختصر.
 */
public class Course {

    private final String name;
    private final String code;
    private final int lessonsCount;
    private final int imageResId;
    private final int iconResId;
    private final String description;

    public Course(String name, String code, int lessonsCount, int imageResId, int iconResId, String description) {
        this.name = name;
        this.code = code;
        this.lessonsCount = lessonsCount;
        this.imageResId = imageResId;
        this.iconResId = iconResId;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public int getLessonsCount() {
        return lessonsCount;
    }

    public int getImageResId() {
        return imageResId;
    }

    public int getIconResId() {
        return iconResId;
    }

    public String getDescription() {
        return description;
    }
}
