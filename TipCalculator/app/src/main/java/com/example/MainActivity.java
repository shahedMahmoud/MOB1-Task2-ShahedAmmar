package com.example;

import android.content.res.Configuration;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.Locale;

/**
 * تطبيق حاسبة الإكرامية (Tip Calculator App)
 * يقوم بحساب قيمة الإكرامية تلقائياً وفورياً عند أي تعديل على قيمة الفاتورة
 * أو نسبة الإكرامية أو حالة مفتاح التقريب لأعلى رقم صحيح.
 */
public class MainActivity extends AppCompatActivity {

    // تعريف عناصر الواجهة (Views)
    private EditText etBillAmount;
    private EditText etTipPercent;
    private SwitchMaterial switchRoundUp;
    private TextView tvTipAmount;
    private TextView tvTotalAmount;
    private TextView tvFormulaPreview;
    private TextView tvRoundUpStatus;
    private ImageButton btnToggleTheme;
    private ImageButton btnClear;

    // أزرار النسب السريعة لتسهيل الإدخال
    private TextView btnPreset10;
    private TextView btnPreset15;
    private TextView btnPreset18;
    private TextView btnPreset20;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // تفعيل العرض من الحافة إلى الحافة (Edge-to-Edge) لدعم الشاشات الحديثة
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // ضبط الحواف الآمنة لتفادي تداخل المحتوى مع شريط الحالة أو شريط التنقل
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // ربط العناصر من ملف activity_main.xml بمتغيرات Java
        initViews();

        // تحديث أيقونة زر الوضع المضيء/المظلم حسب الوضع الحالي
        updateThemeIcon();

        // إعداد المستمعين (Listeners) للحساب التلقائي والفوري
        setupListeners();

        // إجراء حساب مبدئي عند تشغيل التطبيق
        calculateTip();
    }

    /**
     * ربط جميع عناصر الواجهة باستخدام findViewById.
     */
    private void initViews() {
        etBillAmount = findViewById(R.id.etBillAmount);
        etTipPercent = findViewById(R.id.etTipPercent);
        switchRoundUp = findViewById(R.id.switchRoundUp);
        tvTipAmount = findViewById(R.id.tvTipAmount);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tvFormulaPreview = findViewById(R.id.tvFormulaPreview);
        tvRoundUpStatus = findViewById(R.id.tvRoundUpStatus);
        btnToggleTheme = findViewById(R.id.btnToggleTheme);
        btnClear = findViewById(R.id.btnClear);

        btnPreset10 = findViewById(R.id.btnPreset10);
        btnPreset15 = findViewById(R.id.btnPreset15);
        btnPreset18 = findViewById(R.id.btnPreset18);
        btnPreset20 = findViewById(R.id.btnPreset20);
    }

    /**
     * ربط الأحداث:
     * 1) TextWatcher لمراقبة الكتابة داخل حقلي الفاتورة والنسبة.
     * 2) OnCheckedChangeListener لمراقبة تشغيل/إيقاف مفتاح التقريب.
     * 3) أزرار النسب السريعة، زر المسح، وزر تبديل الوضع المضيء/المظلم.
     */
    private void setupListeners() {
        // TextWatcher موحد يستمع لتغيير النص في حقلي الإدخال ويعيد الحساب فوراً
        TextWatcher calculationWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // لا نحتاج تنفيذ أي عملية قبل تغيير النص
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // تحديث تمييز زر النسبة السريعة وإعادة حساب الإكرامية مع كل حرف يُكتب
                updatePresetSelection();
                calculateTip();
            }

            @Override
            public void afterTextChanged(Editable s) {
                // لا نحتاج تنفيذ أي عملية بعد تغيير النص
            }
        };

        // تفعيل TextWatcher على حقل قيمة الفاتورة وحقل نسبة الإكرامية
        etBillAmount.addTextChangedListener(calculationWatcher);
        etTipPercent.addTextChangedListener(calculationWatcher);

        // مراقبة تغيير حالة مفتاح التقريب (SwitchMaterial) باستخدام OnCheckedChangeListener
        switchRoundUp.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // عند التشغيل أو الإيقاف يتم تحديث النتيجة فوراً
            calculateTip();
        });

        // أزرار النسب المئوية السريعة (تُحدث حقل etTipPercent فيعمل TextWatcher تلقائياً)
        btnPreset10.setOnClickListener(v -> setTipPercentPreset("10"));
        btnPreset15.setOnClickListener(v -> setTipPercentPreset("15"));
        btnPreset18.setOnClickListener(v -> setTipPercentPreset("18"));
        btnPreset20.setOnClickListener(v -> setTipPercentPreset("20"));

        // زر مسح الحقول وإعادة التعيين
        btnClear.setOnClickListener(v -> {
            etBillAmount.setText("");
            etTipPercent.setText("15");
            switchRoundUp.setChecked(false);
            etBillAmount.requestFocus();
        });

        // زر تبديل الوضع المضيء والمظلم يدوياً لتسهيل التجربة
        btnToggleTheme.setOnClickListener(v -> toggleNightMode());
    }

    /**
     * تعبئة حقل نسبة الإكرامية عند الضغط على أحد أزرار النسب السريعة.
     */
    private void setTipPercentPreset(String percent) {
        etTipPercent.setText(percent);
        etTipPercent.setSelection(percent.length());
    }

    /**
     * الدالة الأساسية لحساب قيمة الإكرامية والمجموع الكلي وعرضهما بأمان.
     */
    private void calculateTip() {
        // قراءة النصوص من الحقول مع إزالة المسافات الزائدة
        String billText = etBillAmount.getText().toString().trim();
        String tipPercentText = etTipPercent.getText().toString().trim();

        // التحقق من حالة مفتاح التقريب لأعلى رقم صحيح
        boolean roundUp = switchRoundUp.isChecked();

        // تحديث نص الشارة في بطاقة النتيجة بناءً على حالة المفتاح
        tvRoundUpStatus.setText(roundUp ? R.string.badge_rounded_up : R.string.badge_exact);

        // معالجة الحقول الفارغة بأمان لتجنب انهيار التطبيق (NumberFormatException)
        if (billText.isEmpty() || tipPercentText.isEmpty()) {
            displayZeroValues();
            return;
        }

        // تحويل النص إلى أرقام عشرية (double) مع التعامل الآمن مع الحالات غير الصالحة مثل "."
        double billAmount = parseDoubleSafely(billText);
        double tipPercent = parseDoubleSafely(tipPercentText);

        // التحقق من أن القيم غير سالبة
        if (billAmount <= 0.0 || tipPercent < 0.0) {
            displayZeroValues();
            return;
        }

        // المعادلة الأساسية لحساب الإكرامية:
        // الإكرامية = قيمة الفاتورة × (نسبة الإكرامية / 100)
        double exactTip = billAmount * (tipPercent / 100.0);

        // تطبيق التقريب لأعلى رقم صحيح باستخدام Math.ceil إذا كان المفتاح مفعّلاً
        // مثال: Math.ceil(12.25) تعطي 13.0، بينما Math.ceil(12.0) تبقى 12.0
        double finalTip = exactTip;
        if (roundUp) {
            finalTip = Math.ceil(exactTip);
        }

        // حساب المجموع الكلي (قيمة الفاتورة + الإكرامية النهائية)
        double totalAmount = billAmount + finalTip;

        // عرض النتائج منسّقة برقمين عشريين باستخدام Locale.US لضمان ظهور النقطة العشرية بوضوح
        tvTipAmount.setText(String.format(Locale.US, "$%.2f", finalTip));
        tvTotalAmount.setText(String.format(Locale.US, "$%.2f", totalAmount));

        // عرض توضيح مبسط للعملية الحسابية (مفيد لفهم الحساب والتقريب)
        if (roundUp) {
            tvFormulaPreview.setText(String.format(
                    Locale.US,
                    "%.2f × %.1f%% = %.2f → Math.ceil = %.2f",
                    billAmount, tipPercent, exactTip, finalTip
            ));
        } else {
            tvFormulaPreview.setText(String.format(
                    Locale.US,
                    "%.2f × %.1f%% = %.2f",
                    billAmount, tipPercent, exactTip
            ));
        }
    }

    /**
     * إعادة القيم المعروضة إلى الصفر عندما تكون الحقول فارغة أو غير صالحة.
     */
    private void displayZeroValues() {
        tvTipAmount.setText(R.string.default_money);
        tvTotalAmount.setText(R.string.default_money);
        tvFormulaPreview.setText(R.string.formula_empty);
    }

    /**
     * تحويل النص إلى رقم عشري (double) بأمان دون رمي استثناءات.
     */
    private double parseDoubleSafely(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            // في حال أدخل المستخدم نقطة فقط "." أو قيمة غير رقمية نعيد 0.0
            return 0.0;
        }
    }

    /**
     * تمييز زر النسبة السريعة إذا كانت القيمة المكتوبة في الحقل تطابقه.
     */
    private void updatePresetSelection() {
        String current = etTipPercent.getText().toString().trim();
        stylePresetChip(btnPreset10, "10".equals(current) || "10.0".equals(current));
        stylePresetChip(btnPreset15, "15".equals(current) || "15.0".equals(current));
        stylePresetChip(btnPreset18, "18".equals(current) || "18.0".equals(current));
        stylePresetChip(btnPreset20, "20".equals(current) || "20.0".equals(current));
    }

    /**
     * تغيير خلفية ولون نص زر النسبة السريعة بناءً على كونه نشطاً أم لا.
     */
    private void stylePresetChip(TextView chip, boolean isActive) {
        chip.setBackgroundResource(
                isActive ? R.drawable.bg_preset_chip_active : R.drawable.bg_preset_chip
        );
        int textColorRes = isActive ? R.color.color_on_primary : R.color.color_text_primary;
        chip.setTextColor(ContextCompat.getColor(this, textColorRes));
    }

    /**
     * التبديل بين الوضع المضيء (Light Mode) والوضع المظلم (Dark Mode).
     */
    private void toggleNightMode() {
        if (isDarkModeActive()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        }
    }

    /**
     * تحديث أيقونة زر تبديل الوضع (قمر في المضيء، شمس في المظلم).
     */
    private void updateThemeIcon() {
        btnToggleTheme.setImageResource(
                isDarkModeActive() ? R.drawable.ic_light_mode : R.drawable.ic_dark_mode
        );
    }

    /**
     * التحقق مما إذا كان التطبيق يعمل حالياً في الوضع المظلم.
     */
    private boolean isDarkModeActive() {
        int currentNightMode = getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return currentNightMode == Configuration.UI_MODE_NIGHT_YES;
    }
}
