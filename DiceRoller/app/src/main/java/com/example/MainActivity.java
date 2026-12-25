package com.example;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Random;

/**
 * الشاشة الرئيسية لتطبيق Dice Roller.
 * مكتوبة بلغة Java مع تصميم XML وبدون ViewBinding أو MVVM أو مكتبات خارجية.
 */
public class MainActivity extends ComponentActivity {

    // مفتاح لحفظ رقم النرد الحالي عند تدوير الشاشة
    private static final String KEY_CURRENT_DICE = "current_dice";

    // تعريف عناصر الواجهة
    private ImageView diceImage;
    private TextView resultText;
    private Button rollButton;

    // كائن Random لتوليد أرقام عشوائية من 1 إلى 6
    private final Random random = new Random();

    // الرقم الظاهر حالياً على النرد (القيمة الافتراضية 1)
    private int currentDiceValue = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // تفعيل العرض من الحافة إلى الحافة (Edge-to-Edge)
        EdgeToEdge.enable(this);

        // ربط ملف التصميم activity_main.xml بهذه الشاشة
        setContentView(R.layout.activity_main);

        // الحفاظ على المسافات الآمنة لشريط الحالة وشريط التنقل
        View mainContainer = findViewById(R.id.main_container);
        ViewCompat.setOnApplyWindowInsetsListener(mainContainer, (view, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            int extraPadding = (int) (24 * getResources().getDisplayMetrics().density);
            view.setPadding(
                    systemBars.left + extraPadding,
                    systemBars.top + extraPadding,
                    systemBars.right + extraPadding,
                    systemBars.bottom + extraPadding
            );
            return windowInsets;
        });

        // ربط متغيرات Java بعناصر XML باستخدام findViewById
        diceImage = findViewById(R.id.dice_image);
        resultText = findViewById(R.id.result_text);
        rollButton = findViewById(R.id.roll_button);

        // استرجاع الرقم السابق إذا تم تدوير الشاشة أو تغيير الوضع (مضيء/مظلم)
        if (savedInstanceState != null) {
            currentDiceValue = savedInstanceState.getInt(KEY_CURRENT_DICE, 1);
            updateDiceUI(currentDiceValue, true);
        } else {
            // عرض وجه النرد رقم 1 عند فتح التطبيق لأول مرة
            updateDiceUI(currentDiceValue, false);
        }

        // تنفيذ أمر الرمي عند الضغط على الزر
        rollButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rollDice();
            }
        });
    }

    /**
     * دالة لتوليد رقم عشوائي بين 1 و 6 وتحديث صورة النرد فوراً.
     */
    private void rollDice() {
        // nextInt(6) يولّد رقم من 0 إلى 5، لذلك نضيف 1 ليصبح المدى من 1 إلى 6
        int rolledNumber = random.nextInt(6) + 1;
        currentDiceValue = rolledNumber;

        // تحديث صورة النرد والنص فوراً
        updateDiceUI(rolledNumber, true);

        // تأثير حركي بسيط وسريع يعطي إحساساً لطيفاً بالضغط (اختياري وخفيف)
        diceImage.animate().cancel();
        diceImage.setScaleX(0.9f);
        diceImage.setScaleY(0.9f);
        diceImage.animate().scaleX(1f).scaleY(1f).setDuration(140).start();
    }

    /**
     * دالة لتحديث صورة النرد ووصفها والنص المعروض حسب الرقم الناتج.
     *
     * @param diceNumber رقم النرد (من 1 إلى 6)
     * @param hasRolled  هل قام المستخدم بالرمي لعرض رسالة النتيجة
     */
    private void updateDiceUI(int diceNumber, boolean hasRolled) {
        // اختيار ملف الصورة المناسب من مجلد res/drawable
        int drawableResId;
        switch (diceNumber) {
            case 1:
                drawableResId = R.drawable.dice_1;
                break;
            case 2:
                drawableResId = R.drawable.dice_2;
                break;
            case 3:
                drawableResId = R.drawable.dice_3;
                break;
            case 4:
                drawableResId = R.drawable.dice_4;
                break;
            case 5:
                drawableResId = R.drawable.dice_5;
                break;
            default:
                drawableResId = R.drawable.dice_6;
                break;
        }

        // تعيين الصورة الجديدة داخل ImageView
        diceImage.setImageResource(drawableResId);

        // تحديث الوصف لقارئ الشاشة (Accessibility)
        diceImage.setContentDescription(getString(R.string.dice_image_description, diceNumber));

        // تحديث نص النتيجة
        if (hasRolled) {
            resultText.setText(getString(R.string.result_rolled, diceNumber));
        } else {
            resultText.setText(R.string.result_initial);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        // حفظ رقم النرد الحالي حتى لا يضيع عند التبديل بين الوضع المضيء والمظلم أو تدوير الشاشة
        outState.putInt(KEY_CURRENT_DICE, currentDiceValue);
    }
}
