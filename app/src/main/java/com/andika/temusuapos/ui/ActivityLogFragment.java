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
import java.util.Date;
import java.util.List;
import java.util.Locale;

import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

public class ActivityLogFragment extends Fragment {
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
        title.setText(R.string.activity_logs);

        LogViewModel viewModel = new ViewModelProvider(this).get(LogViewModel.class);
        RecyclerView recyclerView = view.findViewById(R.id.rv_transactions);
        adapter = new LogAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        viewModel.getAllLogs().observe(getViewLifecycleOwner(), logs -> {
            if (logs != null && !logs.isEmpty()) {
                adapter.submitList(logs);
                recyclerView.setVisibility(View.VISIBLE);
                view.findViewById(R.id.tv_empty_state).setVisibility(View.GONE);
            } else {
                recyclerView.setVisibility(View.GONE);
                view.findViewById(R.id.tv_empty_state).setVisibility(View.VISIBLE);
            }
        });
    }

    private static class LogAdapter extends ListAdapter<ActivityLog, LogAdapter.LogViewHolder> {
        private final SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());

        protected LogAdapter() {
            super(new DiffUtil.ItemCallback<>() {
                @Override
                public boolean areItemsTheSame(@NonNull ActivityLog oldItem, @NonNull ActivityLog newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull ActivityLog oldItem, @NonNull ActivityLog newItem) {
                    return oldItem.getAction().equals(newItem.getAction()) &&
                            oldItem.getDetails().equals(newItem.getDetails()) &&
                            oldItem.getTimestamp() == newItem.getTimestamp();
                }
            });
        }

        @NonNull
        @Override
        public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemLogBinding binding = ItemLogBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new LogViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
            ActivityLog log = getItem(position);
            holder.binding.tvAction.setText(log.getAction());
            String detailsText = String.format(Locale.getDefault(), "%s by %s", log.getDetails(), log.getUserName());
            holder.binding.tvDetails.setText(detailsText);
            holder.binding.tvTimestamp.setText(sdf.format(new Date(log.getTimestamp())));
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
