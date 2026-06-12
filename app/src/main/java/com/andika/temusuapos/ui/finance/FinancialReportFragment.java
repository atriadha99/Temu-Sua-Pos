package com.andika.temusuapos.ui.finance;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.andika.temusuapos.R;
import com.andika.temusuapos.databinding.FragmentFinancialReportBinding;
import com.andika.temusuapos.model.Transaction;
import com.andika.temusuapos.viewmodel.TransactionViewModel;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import java.util.ArrayList;
import java.util.List;

import androidx.core.content.ContextCompat;
import java.util.Locale;

public class FinancialReportFragment extends Fragment {
    private FragmentFinancialReportBinding binding;
    private TransactionViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFinancialReportBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(TransactionViewModel.class);

        setupSummary();
        setupCharts();
    }

    private void setupSummary() {
        viewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            double omzetSum = 0;
            double taxSum = 0;
            double totalModal = 0;
            int trxCount = 0;
            
            if (transactions != null) {
                trxCount = transactions.size();
                for (Transaction t : transactions) {
                    omzetSum += t.getTotal();
                    taxSum += t.getTax();
                    // In real app, we would sum costPrice from transaction items
                    // For now, let's assume HPP is 60% of (Subtotal)
                    totalModal += t.getSubtotal() * 0.6;
                }
            }
            
            double profit = omzetSum - taxSum - totalModal;
            
            binding.tvOmzet.setText(String.format(Locale.getDefault(), "Rp %,.0f", omzetSum));
            binding.tvTotalTax.setText(String.format(Locale.getDefault(), "Rp %,.0f", taxSum));
            binding.tvTotalTrx.setText(String.valueOf(trxCount));
            binding.tvProfit.setText(String.format(Locale.getDefault(), "Rp %,.0f", profit));
            binding.tvTotalModal.setText(String.format(Locale.getDefault(), "Rp %,.0f", totalModal));
        });
    }

    private void setupCharts() {
        // Mock Data for Bar Chart (Profit)
        List<BarEntry> profitEntries = new ArrayList<>();
        profitEntries.add(new BarEntry(1, 2000000));
        profitEntries.add(new BarEntry(2, 2500000));
        profitEntries.add(new BarEntry(3, 1800000));
        profitEntries.add(new BarEntry(4, 3000000));
        
        BarDataSet barDataSet = new BarDataSet(profitEntries, "Profit");
        barDataSet.setColor(ContextCompat.getColor(requireContext(), R.color.primary));
        binding.barChartProfit.setData(new BarData(barDataSet));
        binding.barChartProfit.invalidate();

        // Mock Data for Line Chart (Sales)
        List<Entry> salesEntries = new ArrayList<>();
        salesEntries.add(new Entry(1, 5000000));
        salesEntries.add(new Entry(2, 6000000));
        salesEntries.add(new Entry(3, 4500000));
        salesEntries.add(new Entry(4, 7500000));
        
        LineDataSet lineDataSet = new LineDataSet(salesEntries, "Sales");
        lineDataSet.setColor(ContextCompat.getColor(requireContext(), R.color.accent));
        binding.lineChartSales.setData(new LineData(lineDataSet));
        binding.lineChartSales.invalidate();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}