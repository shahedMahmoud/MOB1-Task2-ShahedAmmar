package com.example;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

/**
 * كلاس بيانات بسيط (Model Class) يمثل عبارة تحفيزية واحدة داخل التطبيق.
 *
 * نستخدم أرقام المعرفات (Resource IDs) بدلاً من النصوص المباشرة لسهولة دعم اللغات
 * وتنظيم الموارد داخل مجلد res/.
 */
public class Affirmation {

    // معرف النص الخاص بالعبارة التحفيزية من strings.xml
    @StringRes
    private final int textResId;

    // معرف الصورة المرفقة بالعبارة من drawable/
    @DrawableRes
    private final int imageResId;

    // معرف تصنيف العبارة (مثل: تركيز، تطور، هدوء...)
    @StringRes
    private final int categoryResId;

    /**
     * مُنشئ الكلاس (Constructor) لتهيئة بيانات البطاقة.
     */
    public Affirmation(@StringRes int textResId,
                       @DrawableRes int imageResId,
                       @StringRes int categoryResId) {
        this.textResId = textResId;
        this.imageResId = imageResId;
        this.categoryResId = categoryResId;
    }

    public int getTextResId() {
        return textResId;
    }

    public int getImageResId() {
        return imageResId;
    }

    public int getCategoryResId() {
        return categoryResId;
    }
}
