package com.andika.temusuapos.ui.admin;

import android.content.Intent;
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
import com.andika.temusuapos.databinding.ItemUserBinding;
import com.andika.temusuapos.model.User;
import com.andika.temusuapos.viewmodel.UserViewModel;
import java.util.ArrayList;
import java.util.List;

public class UserManagementFragment extends Fragment {
    private UserViewModel viewModel;
    private UserAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_user_management, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(UserViewModel.class);
        RecyclerView recyclerView = view.findViewById(R.id.rv_users);
        adapter = new UserAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        viewModel.getAllUsers().observe(getViewLifecycleOwner(), users -> {
            adapter.setUsers(users);
        });

        view.findViewById(R.id.fab_add_user).setOnClickListener(v -> {
            startActivity(new Intent(getContext(), AddUserActivity.class));
        });
    }

    private static class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {
        private List<User> users = new ArrayList<>();

        public void setUsers(List<User> users) {
            this.users = users;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemUserBinding binding = ItemUserBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new UserViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
            User user = users.get(position);
            holder.binding.tvName.setText(user.getFullname() != null ? user.getFullname() : user.getUsername());
            holder.binding.tvRole.setText(user.getRole());
            holder.binding.tvStatus.setText(user.isActive() ? "Active" : "Inactive");
            holder.binding.tvStatus.setTextColor(user.isActive() ? 0xFF4CAF50 : 0xFFF44336);
        }

        @Override
        public int getItemCount() {
            return users.size();
        }

        static class UserViewHolder extends RecyclerView.ViewHolder {
            ItemUserBinding binding;
            UserViewHolder(ItemUserBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}