package com.example;

import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * الشاشة الرئيسية لتطبيق Courses List App.
 *
 * شرح الشبكة (Grid Layout):
 * نستخدم GridLayoutManager(this, 2) مع RecyclerView بحيث يكون spanCount = 2،
 * وهذا يعني عرض بطاقات المساقات في عمودين متساويين تلقائياً.
 *
 * شرح تبديل الألوان بين الوضعين المضيء والمظلم (Light / Dark Mode):
 * تعتمد ملفات التصميم (activity_main.xml و item_course.xml) على أسماء ألوان موحدة مثل
 * @color/bg_screen و @color/bg_card و @color/text_primary.
 * يرث الثيم في themes.xml من Theme.Material3.DayNight.NoActionBar، لذا يقوم أندرويد
 * تلقائياً بقراءة الألوان من:
 *   - res/values/colors.xml       في الوضع المضيء (Light Mode)
 *   - res/values-night/colors.xml في الوضع المظلم (Dark Mode)
 * وعند الضغط على زر التبديل في أعلى الشاشة، نستدعي AppCompatDelegate.setDefaultNightMode(...)
 * لتجربة الانتقال الفوري بين الوضعين دون كتابة أي شروط ألوان يدوية داخل الكود.
 */
public class MainActivity extends AppCompatActivity {

    private ImageButton btnToggleTheme;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // تفعيل العرض من الحافة إلى الحافة مع الحفاظ على المساحات الآمنة للشاشة
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // ضبط الحواشي (Padding) لتجنب تداخل الواجهة مع شريط الحالة أو شريط التنقل
        View rootLayout = findViewById(R.id.rootLayout);
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (view, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return windowInsets;
        });

        // ربط عناصر الواجهة
        RecyclerView recyclerViewCourses = findViewById(R.id.recyclerViewCourses);
        TextView txtSummaryCourses = findViewById(R.id.txtSummaryCourses);
        TextView txtSummaryLessons = findViewById(R.id.txtSummaryLessons);
        btnToggleTheme = findViewById(R.id.btnToggleTheme);

        // تجهيز قائمة بيانات تجريبية مباشرة للمساقات الجامعية
        List<Course> courses = createSampleCourses();

        // حساب إجمالي عدد المساقات والدروس وعرضها في الشارات العلوية
        int totalLessons = 0;
        for (Course course : courses) {
            totalLessons += course.getLessonsCount();
        }
        txtSummaryCourses.setText(getString(R.string.summary_courses_format, courses.size()));
        txtSummaryLessons.setText(getString(R.string.summary_lessons_format, totalLessons));

        // إعداد شبكة من عمودين باستخدام GridLayoutManager(this, 2)
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 2);
        recyclerViewCourses.setLayoutManager(gridLayoutManager);
        recyclerViewCourses.setHasFixedSize(true);

        // ربط الـ Adapter مع RecyclerView والتعامل مع الضغط على أي مساق
        CourseAdapter adapter = new CourseAdapter(courses, this::showCourseDetailsDialog);
        recyclerViewCourses.setAdapter(adapter);

        // تحديث أيقونة زر الوضع المضيء/المظلم وتفعيل التبديل عند الضغط
        updateThemeButtonIcon();
        btnToggleTheme.setOnClickListener(v -> toggleLightDarkMode());
    }

    /**
     * إنشاء قائمة تجريبية مباشرة من المساقات الجامعية.
     */
    private List<Course> createSampleCourses() {
        List<Course> list = new ArrayList<>();

        list.add(new Course(
                "برمجة تطبيقات أندرويد",
                "CS310",
                16,
                R.drawable.img_course_programming,
                R.drawable.ic_code_small,
                "تطوير واجهات XML، وإدارة القوائم باستخدام RecyclerView، وأساسيات لغة Java."
        ));

        list.add(new Course(
                "التفاضل والتكامل 2",
                "MATH202",
                14,
                R.drawable.img_course_math,
                R.drawable.ic_calculate_small,
                "طرق التكامل، المتسلسلات اللانهائية، وتطبيقات المعادلات التفاضلية."
        ));

        list.add(new Course(
                "تصميم واجهات المستخدم",
                "DES215",
                12,
                R.drawable.img_course_design,
                R.drawable.ic_palette_small,
                "أسس تجربة المستخدم، التباين اللوني للوضعين المضيء والمظلم، وبناء النماذج الأولية."
        ));

        list.add(new Course(
                "قواعد البيانات",
                "CS240",
                15,
                R.drawable.img_course_data,
                R.drawable.ic_database_small,
                "تصميم الجداول والعلاقات، كتابة استعلامات SQL، وتحسين أداء قواعد البيانات."
        ));

        list.add(new Course(
                "شبكات الحاسوب",
                "NET305",
                11,
                R.drawable.bg_course_networks,
                R.drawable.ic_network_small,
                "نماذج OSI و TCP/IP، عنونة الشبكات، وتوجيه البيانات بين الأجهزة."
        ));

        list.add(new Course(
                "أمن المعلومات",
                "SEC401",
                10,
                R.drawable.bg_course_security,
                R.drawable.ic_security_small,
                "أساسيات التشفير، حماية التطبيقات والشبكات، وإدارة صلاحيات الوصول."
        ));

        return list;
    }

    /**
     * التحقق من الوضع الحالي للتطبيق (مظلم أم مضيء).
     */
    private boolean isNightModeActive() {
        int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return currentNightMode == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * تحديث أيقونة الزر العلوي (قمر للتحويل إلى المظلم، شمس للتحويل إلى المضيء).
     */
    private void updateThemeButtonIcon() {
        if (isNightModeActive()) {
            btnToggleTheme.setImageResource(R.drawable.ic_light_mode);
        } else {
            btnToggleTheme.setImageResource(R.drawable.ic_dark_mode);
        }
    }

    /**
     * تبديل التطبيق بين الوضع المضيء والوضع المظلم عبر AppCompatDelegate.
     * عند التنفيذ يعيد النظام تحميل الموارد تلقائياً من values/colors.xml
     * أو values-night/colors.xml حسب الوضع المختار.
     */
    private void toggleLightDarkMode() {
        if (isNightModeActive()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            Toast.makeText(this, R.string.theme_switched_light, Toast.LENGTH_SHORT).show();
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            Toast.makeText(this, R.string.theme_switched_dark, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * عرض نافذة بسيطة تحتوي على تفاصيل المساق عند الضغط على البطاقة.
     */
    private void showCourseDetailsDialog(Course course) {
        String message = getString(
                R.string.dialog_details_format,
                course.getCode(),
                course.getLessonsCount(),
                course.getDescription()
        );

        new MaterialAlertDialogBuilder(this)
                .setTitle(course.getName())
                .setMessage(message)
                .setPositiveButton(R.string.dialog_close, null)
                .show();
    }
}
