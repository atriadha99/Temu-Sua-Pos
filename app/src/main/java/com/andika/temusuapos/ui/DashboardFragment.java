package com.andika.temusuapos.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.andika.temusuapos.R;
import com.andika.temusuapos.databinding.FragmentDashboardBinding;
import com.andika.temusuapos.model.Transaction;
import com.andika.temusuapos.viewmodel.ProductViewModel;
import com.andika.temusuapos.viewmodel.TransactionViewModel;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import java.util.ArrayList;
import java.util.List;

public class DashboardFragment extends Fragment {
    private FragmentDashboardBinding binding;
    private TransactionViewModel transactionViewModel;
    private ProductViewModel productViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        transactionViewModel = new ViewModelProvider(this).get(TransactionViewModel.class);
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        setupSummary();
        setupChart();
    }

    private void setupSummary() {
        transactionViewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            double todaySales = 0;
            int count = 0;
            if (transactions != null) {
                for (Transaction t : transactions) {
                    todaySales += t.getTotal();
                    count++;
                }
            }
            binding.tvTodaySales.setText("Rp " + String.format("%,.0f", todaySales));
            binding.tvTotalTrx.setText(String.valueOf(count));
        });

        productViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
            int lowStockCount = 0;
            if (products != null) {
                for (com.andika.temusuapos.model.Product p : products) {
                    if (p.getStock() < 10) lowStockCount++;
                }
            }
            binding.tvLowStock.setText(lowStockCount + " Items");
        });
    }

    private void setupChart() {
        List<Entry> omzetEntries = new ArrayList<>();
        omzetEntries.add(new Entry(0, 100000));
        omzetEntries.add(new Entry(1, 150000));
        omzetEntries.add(new Entry(2, 120000));
        omzetEntries.add(new Entry(3, 200000));
        omzetEntries.add(new Entry(4, 180000));
        omzetEntries.add(new Entry(5, 250000));
        omzetEntries.add(new Entry(6, 300000));

        LineDataSet omzetSet = new LineDataSet(omzetEntries, "Omzet");
        omzetSet.setColor(getResources().getColor(R.color.primary));
        omzetSet.setCircleColor(getResources().getColor(R.color.primary));
        omzetSet.setLineWidth(2f);
        omzetSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        omzetSet.setDrawFilled(true);
        omzetSet.setFillColor(getResources().getColor(R.color.secondary));
        omzetSet.setDrawValues(false);

        LineData lineData = new LineData(omzetSet);
        binding.lineChart.setData(lineData);
        
        binding.lineChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        binding.lineChart.getXAxis().setDrawGridLines(false);
        binding.lineChart.getAxisRight().setEnabled(false);
        binding.lineChart.getDescription().setEnabled(false);
        binding.lineChart.animateY(1000);
        binding.lineChart.invalidate();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
