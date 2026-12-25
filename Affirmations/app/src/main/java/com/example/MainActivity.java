package com.example;

import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * الشاشة الرئيسية لتطبيق Affirmations App باستخدام Java و XML.
 *
 * تقوم هذه الشاشة بتجهيز قائمة العبارات التحفيزية، ثم ربطها مع RecyclerView
 * باستخدام LinearLayoutManager لتمكين التمرير العمودي السلس.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // تفعيل العرض من الحافة إلى الحافة (Edge-to-Edge) لمظهر عصري متوافق مع الشاشات الحديثة
        EdgeToEdge.enable(this);

        // ربط ملف التصميم activity_main.xml بهذه الشاشة
        setContentView(R.layout.activity_main);

        // ضبط الهوامش العلوية والسفلية تلقائياً لتجنب تداخل المحتوى مع شريط الحالة أو التنقل
        applyWindowInsets();

        // 1. تجهيز قائمة بيانات العبارات التحفيزية (بدون قاعدة بيانات أو إنترنت)
        List<Affirmation> affirmations = createAffirmationsList();

        // 2. تحديث شارة عدد العبارات في الترويسة
        TextView textCountBadge = findViewById(R.id.text_count_badge);
        textCountBadge.setText(getString(R.string.header_count_format, affirmations.size()));

        // 3. العثور على RecyclerView في التصميم باستخدام findViewById
        RecyclerView recyclerView = findViewById(R.id.recycler_affirmations);

        // 4. تعيين LinearLayoutManager عمودي لترتيب البطاقات أسفل بعضها وتفعيل التمرير العمودي
        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        recyclerView.setLayoutManager(layoutManager);

        // تحسين الأداء عندما لا يتغير حجم RecyclerView بتغير محتوياته
        recyclerView.setHasFixedSize(true);

        // 5. إنشاء Adapter وربطه مع RecyclerView لتبدأ عملية عرض البطاقات وإعادة تدويرها أثناء التمرير
        AffirmationAdapter adapter = new AffirmationAdapter(this, affirmations);
        recyclerView.setAdapter(adapter);

        // 6. إعداد زر تبديل الوضع المضيء والمظلم لتجربة ألوان colors.xml و values-night/colors.xml
        setupThemeToggleButton();
    }

    /**
     * دالة تجهز قائمة من 10 عبارات تحفيزية مناسبة لطلاب الجامعة.
     */
    private List<Affirmation> createAffirmationsList() {
        List<Affirmation> list = new ArrayList<>();
        list.add(new Affirmation(R.string.affirmation_1, R.drawable.img_affirmation_sunrise, R.string.cat_focus));
        list.add(new Affirmation(R.string.affirmation_2, R.drawable.img_affirmation_forest, R.string.cat_confidence));
        list.add(new Affirmation(R.string.affirmation_3, R.drawable.img_affirmation_desk, R.string.cat_growth));
        list.add(new Affirmation(R.string.affirmation_4, R.drawable.img_affirmation_ocean, R.string.cat_perseverance));
        list.add(new Affirmation(R.string.affirmation_5, R.drawable.img_affirmation_ocean, R.string.cat_calm));
        list.add(new Affirmation(R.string.affirmation_6, R.drawable.img_affirmation_desk, R.string.cat_perseverance));
        list.add(new Affirmation(R.string.affirmation_7, R.drawable.img_affirmation_forest, R.string.cat_confidence));
        list.add(new Affirmation(R.string.affirmation_8, R.drawable.img_affirmation_sunrise, R.string.cat_calm));
        list.add(new Affirmation(R.string.affirmation_9, R.drawable.img_affirmation_forest, R.string.cat_growth));
        list.add(new Affirmation(R.string.affirmation_10, R.drawable.img_affirmation_sunrise, R.string.cat_focus));
        return list;
    }

    /**
     * ضبط زر تبديل الوضع المضيء (Light Mode) والمظلم (Dark Mode).
     * عند الضغط تتغير القيمة ويعيد Android تحميل الألوان من values/colors.xml أو values-night/colors.xml.
     */
    private void setupThemeToggleButton() {
        ImageButton toggleButton = findViewById(R.id.btn_toggle_theme);
        boolean isDarkMode = isCurrentlyDarkMode();

        // تغيير الأيقونة لتعكس الوضع التالي عند الضغط
        toggleButton.setImageResource(isDarkMode ? R.drawable.ic_light_mode : R.drawable.ic_dark_mode);

        toggleButton.setOnClickListener(v -> {
            if (isCurrentlyDarkMode()) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                Toast.makeText(this, R.string.mode_switched_light, Toast.LENGTH_SHORT).show();
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                Toast.makeText(this, R.string.mode_switched_dark, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * التحقق مما إذا كان التطبيق يعمل حالياً في الوضع المظلم.
     */
    private boolean isCurrentlyDarkMode() {
        int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return currentNightMode == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * تطبيق هوامش أشرطة النظام (Status Bar و Navigation Bar) على الواجهة.
     */
    private void applyWindowInsets() {
        final int headerTopBase = dpToPx(16);
        final int headerBottomBase = dpToPx(12);
        final int headerSideBase = dpToPx(20);
        final int listBottomBase = dpToPx(24);
        final int listTopBase = dpToPx(8);
        final int listSideBase = dpToPx(16);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root_layout), (view, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());

            findViewById(R.id.header_container).setPadding(
                    headerSideBase + systemBars.left,
                    headerTopBase + systemBars.top,
                    headerSideBase + systemBars.right,
                    headerBottomBase
            );

            findViewById(R.id.recycler_affirmations).setPadding(
                    listSideBase + systemBars.left,
                    listTopBase,
                    listSideBase + systemBars.right,
                    listBottomBase + systemBars.bottom
            );

            return windowInsets;
        });
    }

    /**
     * تحويل وحدة dp إلى بكسل (px).
     */
    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
