package com.andika.temusuapos.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.andika.temusuapos.R;
import com.andika.temusuapos.databinding.ItemLogBinding;
import com.andika.temusuapos.model.ActivityLog;
import com.andika.temusuapos.viewmodel.LogViewModel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ActivityLogFragment extends Fragment {
    private LogViewModel viewModel;
    private LogAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transaction_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView title = view.findViewById(R.id.tv_title);
        title.setText("Activity Logs");

        viewModel = new ViewModelProvider(this).get(LogViewModel.class);
        RecyclerView recyclerView = view.findViewById(R.id.rv_transactions);
        adapter = new LogAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        viewModel.getAllLogs().observe(getViewLifecycleOwner(), logs -> {
            adapter.setLogs(logs);
        });
    }

    private static class LogAdapter extends RecyclerView.Adapter<LogAdapter.LogViewHolder> {
        private List<ActivityLog> logs = new ArrayList<>();
        private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

        public void setLogs(List<ActivityLog> logs) {
            this.logs = logs;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemLogBinding binding = ItemLogBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new LogViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
            ActivityLog log = logs.get(position);
            holder.binding.tvAction.setText(log.getAction());
            holder.binding.tvDetails.setText(log.getDetails() + " by " + log.getUserName());
            holder.binding.tvTimestamp.setText(sdf.format(new Date(log.getTimestamp())));
        }

        @Override
        public int getItemCount() {
            return logs.size();
        }

        static class LogViewHolder extends RecyclerView.ViewHolder {
            ItemLogBinding binding;
            LogViewHolder(ItemLogBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}
