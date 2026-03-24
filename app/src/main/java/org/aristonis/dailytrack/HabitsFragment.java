package org.aristonis.dailytrack;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.aristonis.dailytrack.app.adapters.HabitAdapter;
import org.aristonis.dailytrack.app.database.AppManager;
import org.aristonis.dailytrack.app.database.AppDatabase;
import org.aristonis.dailytrack.app.database.entities.Habit;

import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link HabitsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class HabitsFragment extends Fragment {
    private RecyclerView recyclerView;
    private FloatingActionButton fabAdd;
    private List<Habit> habitList;


    public HabitsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @return A new instance of fragment HabitsFragment.
     */

    public static HabitsFragment newInstance() {
        HabitsFragment fragment = new HabitsFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_habit_list, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_habits);
        fabAdd = view.findViewById(R.id.fab_add_habit);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        AppDatabase  db = AppManager.getDB(getContext()) ;
        habitList = db.habitDao().getAllHabits();
        // You would attach your Adapter here later
         recyclerView.setAdapter(new HabitAdapter(habitList, new HabitAdapter.OnHabitClickListener() {
             @Override
             public void onHabitClick(Habit habit) {
                 HabitFragment habitFragment = new HabitFragment();
                 Bundle bundle = new Bundle();
                 bundle.putInt("habit_id", habit.id);
                 habitFragment.setArguments(bundle);
                 getParentFragmentManager().beginTransaction()
                         .replace(R.id.fragment_container, habitFragment)
                         .addToBackStack(null) // Allows user to go 'Back' to the list
                         .commit();
             }
         }));

        fabAdd.setOnClickListener(v -> {
            // Logic to open a dialog or another fragment to add a habit
        });

        return view;
    }
}