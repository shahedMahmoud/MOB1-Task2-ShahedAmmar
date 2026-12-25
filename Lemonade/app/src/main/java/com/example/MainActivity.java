package com.example;

import android.app.Activity;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.Random;

/**
 * تطبيق Lemonade App البسيط بلغة Java و XML.
 * يتكون التطبيق من 4 مراحل يتم التحكم بها عبر متغيرين فقط: stage و squeezeCount.
 */
public class MainActivity extends Activity {

    // مفاتيح لحفظ الحالة عند تدوير الشاشة أو تغيير الوضع المضيء/المظلم
    private static final String KEY_STAGE = "stage";
    private static final String KEY_SQUEEZE_COUNT = "squeeze_count";

    // المرحلة الحالية:
    // 1 = قطف ليمونة من الشجرة (lemon_tree)
    // 2 = عصر الليمونة بعدد عشوائي من 2 إلى 4 ضغطات (lemon_squeeze)
    // 3 = شرب عصير الليمون (lemon_drink)
    // 4 = كوب فارغ يعيد المستخدم للبداية (lemon_restart)
    private int stage = 1;

    // عدد الضغطات المتبقية لعصر الليمونة في المرحلة الثانية
    private int squeezeCount = 0;

    // لتوليد عدد عشوائي بين 2 و 4
    private final Random random = new Random();

    // عناصر الواجهة
    private ImageView imageLemon;
    private TextView textAction;
    private TextView textBadge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ربط عناصر الواجهة من ملف activity_main.xml
        View headerLayout = findViewById(R.id.header_layout);
        View contentLayout = findViewById(R.id.content_layout);
        imageLemon = findViewById(R.id.image_lemon);
        textAction = findViewById(R.id.text_action);
        textBadge = findViewById(R.id.text_badge);

        // قص زوايا الصورة لتتطابق مع الخلفية المستديرة
        imageLemon.setClipToOutline(true);

        // ضبط المسافات مع شريط الحالة وشريط التنقل لدعم الشاشة الكاملة (Edge-to-Edge)
        applySystemBarPadding(headerLayout, contentLayout);

        // استعادة المرحلة الحالية إذا أُعيد إنشاء النشاط (مثل التبديل للوضع المظلم)
        if (savedInstanceState != null) {
            stage = savedInstanceState.getInt(KEY_STAGE, 1);
            squeezeCount = savedInstanceState.getInt(KEY_SQUEEZE_COUNT, 0);
        }

        // تحديث الواجهة لعرض المرحلة الحالية
        updateUI();

        // التفاعل الوحيد في التطبيق: الضغط على الصورة
        imageLemon.setOnClickListener(view -> handleImageClick());
    }

    /**
     * معالجة الضغط على الصورة والانتقال بين المراحل الأربع.
     */
    private void handleImageClick() {
        // حركة بسيطة لطيفة عند الضغط على الصورة
        imageLemon.animate()
                .scaleX(0.94f)
                .scaleY(0.94f)
                .setDuration(80)
                .withEndAction(() -> imageLemon.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(120)
                        .start())
                .start();

        if (stage == 1) {
            // المرحلة 1: تم قطف الليمونة -> الانتقال للعصر وتحديد عدد عشوائي (2 إلى 4)
            stage = 2;
            squeezeCount = random.nextInt(3) + 2; // يولد 2 أو 3 أو 4
        } else if (stage == 2) {
            // المرحلة 2: تقليل عدد الضغطات المتبقية مع كل ضغطة على الليمونة
            squeezeCount--;
            if (squeezeCount <= 0) {
                // انتهى العصر -> الانتقال لمرحلة شرب العصير
                stage = 3;
            }
        } else if (stage == 3) {
            // المرحلة 3: تم شرب العصير -> الانتقال للكوب الفارغ
            stage = 4;
        } else {
            // المرحلة 4: إعادة التطبيق إلى البداية (شجرة الليمون)
            stage = 1;
            squeezeCount = 0;
        }

        // تحديث الصورة والنصوص بعد تغيير المرحلة
        updateUI();
    }

    /**
     * تحديث الصورة والنص الإرشادي ووصف الصورة بناءً على قيمة stage.
     */
    private void updateUI() {
        if (stage == 1) {
            imageLemon.setImageResource(R.drawable.lemon_tree);
            imageLemon.setContentDescription(getString(R.string.desc_lemon_tree));
            textAction.setText(R.string.step_pick);
            textBadge.setText(getString(R.string.badge_stage, 1));
        } else if (stage == 2) {
            imageLemon.setImageResource(R.drawable.lemon_squeeze);
            imageLemon.setContentDescription(getString(R.string.desc_lemon_squeeze));
            textAction.setText(R.string.step_squeeze);
            textBadge.setText(getString(R.string.badge_squeeze_left, squeezeCount));
        } else if (stage == 3) {
            imageLemon.setImageResource(R.drawable.lemon_drink);
            imageLemon.setContentDescription(getString(R.string.desc_lemon_drink));
            textAction.setText(R.string.step_drink);
            textBadge.setText(getString(R.string.badge_stage, 3));
        } else {
            imageLemon.setImageResource(R.drawable.lemon_restart);
            imageLemon.setContentDescription(getString(R.string.desc_lemon_restart));
            textAction.setText(R.string.step_restart);
            textBadge.setText(getString(R.string.badge_stage, 4));
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        // حفظ المتغيرين حتى لا تُفقد المرحلة عند تدوير الشاشة
        outState.putInt(KEY_STAGE, stage);
        outState.putInt(KEY_SQUEEZE_COUNT, squeezeCount);
    }

    /**
     * ضبط هوامش الشريط العلوي والمحتوى بما يتناسب مع شريط الحالة وشريط التنقل.
     */
    private void applySystemBarPadding(View headerLayout, View contentLayout) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            final int headerLeft = headerLayout.getPaddingLeft();
            final int headerTop = headerLayout.getPaddingTop();
            final int headerRight = headerLayout.getPaddingRight();
            final int headerBottom = headerLayout.getPaddingBottom();

            final int contentLeft = contentLayout.getPaddingLeft();
            final int contentTop = contentLayout.getPaddingTop();
            final int contentRight = contentLayout.getPaddingRight();
            final int contentBottom = contentLayout.getPaddingBottom();

            View rootLayout = findViewById(R.id.main_layout);
            rootLayout.setOnApplyWindowInsetsListener((view, windowInsets) -> {
                Insets bars = windowInsets.getInsets(WindowInsets.Type.systemBars());
                headerLayout.setPadding(
                        headerLeft + bars.left,
                        headerTop + bars.top,
                        headerRight + bars.right,
                        headerBottom
                );
                contentLayout.setPadding(
                        contentLeft + bars.left,
                        contentTop,
                        contentRight + bars.right,
                        contentBottom + bars.bottom
                );
                return windowInsets;
            });
        }
    }
}
