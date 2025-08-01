package jp.ac.kit.kyoin_assist;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;

public class AttendanceAdapter extends ArrayAdapter<AttendanceStatus> {

    private final LayoutInflater inflater;

    public AttendanceAdapter(Context context, List<AttendanceStatus> objects) {
        super(context, 0, objects);
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.list_item_attendance, parent, false);
            holder = new ViewHolder();
            holder.studentName = convertView.findViewById(R.id.tv_student_name_attendance);
            holder.statusGroup = convertView.findViewById(R.id.rg_attendance_status);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        final AttendanceStatus item = getItem(position);

        assert item != null;
        holder.studentName.setText(item.getStudentName());

        // 再利用時の不具合防止のため、リスナーを一度クリア
        holder.statusGroup.setOnCheckedChangeListener(null);

        // データモデルの状態に応じてラジオボタンの選択状態を決定
        if ("出席".equals(item.getStatus())) {
            holder.statusGroup.check(R.id.rb_present);
        } else if ("欠席".equals(item.getStatus())) {
            holder.statusGroup.check(R.id.rb_absent);
        } else if ("遅刻".equals(item.getStatus())) {
            holder.statusGroup.check(R.id.rb_late);
        } else {
            holder.statusGroup.clearCheck();
        }

        // ラジオボタンが変更されたら、データモデルの状態を更新
        holder.statusGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_present) {
                item.setStatus("出席");
            } else if (checkedId == R.id.rb_absent) {
                item.setStatus("欠席");
            } else if (checkedId == R.id.rb_late) {
                item.setStatus("遅刻");
            }
        });

        return convertView;
    }

    private static class ViewHolder {
        TextView studentName;
        RadioGroup statusGroup;
    }
}
