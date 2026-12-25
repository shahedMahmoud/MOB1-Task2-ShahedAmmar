package com.example;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * المحوّل (Adapter) المسؤول عن ربط قائمة بيانات Affirmation مع عناصر RecyclerView.
 *
 * يعتمد بالكامل على findViewById و ViewHolder لإعادة استخدام البطاقات أثناء التمرير،
 * مما يحافظ على سلاسة الأداء ويقلل استهلاك الذاكرة.
 */
public class AffirmationAdapter extends RecyclerView.Adapter<AffirmationAdapter.AffirmationViewHolder> {

    // قائمة العبارات التحفيزية التي ستُعرض داخل RecyclerView
    private final List<Affirmation> affirmationsList;

    // نحتفظ بالـ Context للوصول إلى النصوص (strings.xml) وعرض رسائل بسيطة عند الضغط
    private final Context context;

    public AffirmationAdapter(Context context, List<Affirmation> affirmationsList) {
        this.context = context;
        this.affirmationsList = affirmationsList;
    }

    /**
     * تُستدعى هذه الدالة فقط عند الحاجة لإنشاء بطاقة جديدة على الشاشة (عند بدء التشغيل
     * أو أثناء التمرير لملء المساحة المرئية). بعد ذلك يقوم RecyclerView بإعادة تدوير البطاقات.
     */
    @NonNull
    @Override
    public AffirmationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // تحويل ملف item_affirmation.xml إلى كائن View حقيقي
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_affirmation, parent, false);
        return new AffirmationViewHolder(itemView);
    }

    /**
     * تُستدعى في كل مرة تظهر فيها بطاقة أثناء التمرير لربط البيانات الجديدة بالعناصر الموجودة.
     * هذه الخطوة هي سر كفاءة RecyclerView في التمرير السريع والناعم.
     */
    @Override
    public void onBindViewHolder(@NonNull AffirmationViewHolder holder, int position) {
        // 1. جلب كائن العبارة الموافق للموضع الحالي (position)
        Affirmation currentItem = affirmationsList.get(position);

        // 2. ربط الصورة والنص والتصنيف بالعناصر المحفوظة داخل ViewHolder
        holder.imageAffirmation.setImageResource(currentItem.getImageResId());
        holder.textAffirmation.setText(currentItem.getTextResId());
        holder.textCategory.setText(currentItem.getCategoryResId());

        // 3. عرض رقم البطاقة مثل (01 / 10)
        String cardNumber = context.getString(
                R.string.card_number_format,
                position + 1,
                affirmationsList.size()
        );
        holder.textCardNumber.setText(cardNumber);

        // 4. وصف الصورة لقارئات الشاشة (Accessibility)
        String affirmationText = context.getString(currentItem.getTextResId());
        holder.imageAffirmation.setContentDescription(affirmationText);

        // 5. استجابة بسيطة ولطيفة عند الضغط على البطاقة
        holder.itemView.setOnClickListener(v ->
                Toast.makeText(context, affirmationText, Toast.LENGTH_SHORT).show()
        );
    }

    /**
     * تُخبر RecyclerView بالعدد الإجمالي للعناصر حتى يعرف مدى القائمة عند التمرير.
     */
    @Override
    public int getItemCount() {
        return affirmationsList.size();
    }

    /**
     * ViewHolder يحفظ مراجع العناصر (Views) مرة واحدة عبر findViewById
     * حتى لا نضطر للبحث عنها مجدداً في كل مرة يمرر فيها المستخدم القائمة.
     */
    public static class AffirmationViewHolder extends RecyclerView.ViewHolder {

        final ImageView imageAffirmation;
        final TextView textAffirmation;
        final TextView textCategory;
        final TextView textCardNumber;

        public AffirmationViewHolder(@NonNull View itemView) {
            super(itemView);
            // ربط كل عنصر برمجي بمقابله في ملف item_affirmation.xml باستخدام findViewById
            imageAffirmation = itemView.findViewById(R.id.image_affirmation);
            textAffirmation = itemView.findViewById(R.id.text_affirmation);
            textCategory = itemView.findViewById(R.id.text_category);
            textCardNumber = itemView.findViewById(R.id.text_card_number);
        }
    }
}
