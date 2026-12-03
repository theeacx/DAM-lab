package com.example.lab9;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab9.datamodel.Student;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.Holder> {

    public interface OnStudentLongClickListener {
        void onStudentLongClick(Student student);
    }

    private final List<Student> items = new ArrayList<>();
    private final OnStudentLongClickListener listener;
    private final SimpleDateFormat format = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

    public StudentAdapter(OnStudentLongClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Student> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Student student = items.get(position);
        Context context = holder.itemView.getContext();

        holder.tvName.setText(student.getName());
        holder.tvInfo.setText(context.getString(R.string.student_info,
                student.getGroup().getName(), format.format(student.getBirthDate())));
        holder.tvMoney.setText(context.getString(
                student.isBudget() ? R.string.student_money_budget : R.string.student_money_fee,
                student.getScholarship()));
        holder.tvCard.setText(student.getCard() == null
                ? context.getString(R.string.student_no_card)
                : context.getString(R.string.student_card, student.getCard().getCardNumber()));

        Double average = student.getAverage();
        if (average == null) {
            holder.tvAvg.setText("-");
            holder.tvAvg.setTextColor(holder.defaultColor);
            holder.tvGrades.setText(R.string.student_no_grades);
        } else {
            holder.tvAvg.setText(String.format(Locale.getDefault(), "%.2f", average));
            if (average >= 9) {
                holder.tvAvg.setTextColor(0xFF2E7D32);
            } else if (average < 5) {
                holder.tvAvg.setTextColor(0xFFC62828);
            } else {
                holder.tvAvg.setTextColor(holder.defaultColor);
            }
            holder.tvGrades.setText(context.getString(R.string.student_grades, student.getGrades().size()));
        }

        holder.itemView.setOnLongClickListener(v -> {
            listener.onStudentLongClick(student);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvInfo;
        final TextView tvMoney;
        final TextView tvCard;
        final TextView tvAvg;
        final TextView tvGrades;
        final ColorStateList defaultColor;

        Holder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvInfo = itemView.findViewById(R.id.tvInfo);
            tvMoney = itemView.findViewById(R.id.tvMoney);
            tvCard = itemView.findViewById(R.id.tvCard);
            tvAvg = itemView.findViewById(R.id.tvAvg);
            tvGrades = itemView.findViewById(R.id.tvGrades);
            defaultColor = tvAvg.getTextColors();
        }
    }
}
