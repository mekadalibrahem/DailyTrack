package org.aristonis.dailytrack;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;

import org.aristonis.dailytrack.app.adapters.HabitLogAdapter;
import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.AppManager;
import org.aristonis.dailytrack.app.database.entities.Habit;
import org.aristonis.dailytrack.app.database.entities.HabitLog;

import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link HabitFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class HabitFragment extends Fragment {

    private Habit habit;
    private List<HabitLog> habitLogList;
    private RecyclerView logsRecyclerView;
    private TextInputEditText textInputHabitTitle;
    private Button btnSave , btnDelete;

    public HabitFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @return A new instance of fragment HabitFragment.
     */

    public static HabitFragment newInstance() {
        HabitFragment fragment = new HabitFragment();
        Bundle args = new Bundle();

        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            int habitId = getArguments().getInt("habit_id");
            AppDatabase db = AppManager.getDB(getContext());
            habit = db.habitDao().getHabitById(habitId);

        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_habit, container, false);
        logsRecyclerView = view.findViewById(R.id.fHabit_recycler_habit_logs);
        logsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        textInputHabitTitle = view.findViewById(R.id.fHabit_textInput_title);
        btnSave = view.findViewById(R.id.fHabit_btn_save);
        btnDelete = view.findViewById(R.id.fHabit_btn_delete);
        // bind habit data
        textInputHabitTitle.setText(habit.getName());
        AppDatabase db = AppManager.getDB(getContext());
        Log.d("habit fragment", "habit Id :" + habit.getId());
        habitLogList = db.habitLogDao().getLogsForHabit(habit.getId());
        Log.d("habit fragment","habit logs counts :" + habitLogList.size() );
        // bind habit logs data
        logsRecyclerView.setAdapter(new HabitLogAdapter(habitLogList));
        // set buttons actions
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteAction();
            }
        });
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveAction();
            }
        });
        return view;
    }
    private void deleteAction() {
        Toast.makeText(getContext(),"delete item action", Toast.LENGTH_LONG).show();

    }

    private void saveAction(){
        Toast.makeText(getContext(),"save item action", Toast.LENGTH_LONG).show();
    }
}