package com.example;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * محوّل البيانات (Adapter) الخاص بـ RecyclerView.
 * مسؤول عن إنشاء بطاقات item_course.xml وربط بيانات كل مساق (Course)
 * داخل خلايا الشبكة المكونة من عمودين.
 */
public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    /**
     * واجهة بسيطة للاستجابة عند ضغط الطالب على إحدى بطاقات المساقات.
     */
    public interface OnCourseClickListener {
        void onCourseClick(Course course);
    }

    private final List<Course> courseList;
    private final OnCourseClickListener clickListener;

    public CourseAdapter(List<Course> courseList, OnCourseClickListener clickListener) {
        this.courseList = courseList;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // تحويل ملف item_course.xml إلى كائن View جاهز للعرض داخل الشبكة
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_course, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        // جلب بيانات المساق الحالي حسب موقعه في القائمة
        Course course = courseList.get(position);

        // تعبئة صورة المساق، اسمه، الأيقونة الصغيرة، وعدد الدروس
        holder.imgCourse.setImageResource(course.getImageResId());
        holder.imgCourse.setContentDescription(
                holder.itemView.getContext().getString(R.string.course_image_desc, course.getName())
        );
        holder.txtCourseName.setText(course.getName());
        holder.imgCourseIcon.setImageResource(course.getIconResId());
        holder.txtLessonsCount.setText(
                holder.itemView.getContext().getString(R.string.lessons_count_format, course.getLessonsCount())
        );

        // تفعيل الضغط على البطاقة لعرض تفاصيل المساق
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onCourseClick(course);
            }
        });
    }

    @Override
    public int getItemCount() {
        return courseList.size();
    }

    /**
     * ViewHolder يحتفظ بمراجع العناصر داخل بطاقة المساق لتقليل عمليات findViewById
     * وتسريع التمرير داخل الشبكة.
     */
    static class CourseViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgCourse;
        final TextView txtCourseName;
        final ImageView imgCourseIcon;
        final TextView txtLessonsCount;

        CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCourse = itemView.findViewById(R.id.imgCourse);
            txtCourseName = itemView.findViewById(R.id.txtCourseName);
            imgCourseIcon = itemView.findViewById(R.id.imgCourseIcon);
            txtLessonsCount = itemView.findViewById(R.id.txtLessonsCount);
        }
    }
}
