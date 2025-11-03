package com.prm392_g1.sneakerhub.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.prm392_g1.sneakerhub.R;
import com.prm392_g1.sneakerhub.entities.OrderHistory;
import com.prm392_g1.sneakerhub.repositories.OrderHistoryRepository;
import com.prm392_g1.sneakerhub.utils.CurrencyUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StatisticsFragment extends Fragment {

    private LineChart salesChart;
    private TextView totalSales;
    private TextView totalOrders;
    private Spinner periodSpinner;

    private OrderHistoryRepository orderHistoryRepository;
    private List<OrderHistory> completedOrderHistories = new ArrayList<>();

    private String[] periodOptions = {"Daily", "Monthly", "Yearly"};

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_statistics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        setupRepositories();
        setupChart();
        setupPeriodSpinner();
        loadStatisticsData();
    }

    private void initializeViews(View view) {
        salesChart = view.findViewById(R.id.sales_chart);
        totalSales = view.findViewById(R.id.total_sales);
        totalOrders = view.findViewById(R.id.total_orders);
        periodSpinner = view.findViewById(R.id.period_spinner);
    }

    private void setupRepositories() {
        orderHistoryRepository = new OrderHistoryRepository();
    }

    private void setupChart() {
        salesChart.getDescription().setEnabled(false);
        salesChart.setDrawGridBackground(false);
        salesChart.setDrawBorders(false);
        salesChart.setTouchEnabled(true);
        salesChart.setDragEnabled(true);
        salesChart.setScaleEnabled(true);
        salesChart.setPinchZoom(true);
        salesChart.getLegend().setEnabled(false);

        XAxis xAxis = salesChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(Color.BLACK);

        salesChart.getAxisLeft().setTextColor(Color.BLACK);
        salesChart.getAxisRight().setEnabled(false);
    }

    private void setupPeriodSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
            android.R.layout.simple_spinner_item, periodOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        periodSpinner.setAdapter(adapter);
        periodSpinner.setSelection(1);

        periodSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String period = periodOptions[position];
                updateChartData(period);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadStatisticsData() {
        orderHistoryRepository.getAllOrderHistory(new OrderHistoryRepository.OrderHistoryListCallback() {
            @Override
            public void onSuccess(List<OrderHistory> orderHistories) {
                // Filter only completed orders
                completedOrderHistories.clear();
                for (OrderHistory orderHistory : orderHistories) {
                    if ("COMPLETED".equalsIgnoreCase(orderHistory.status)) {
                        completedOrderHistories.add(orderHistory);
                    }
                }
                updateSummaryStatistics();
                updateChartData(periodSpinner.getSelectedItem().toString());
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error loading order histories: " + error, Toast.LENGTH_SHORT).show();
                completedOrderHistories = new ArrayList<>();
                updateSummaryStatistics();
            }
        });
    }

    private void updateSummaryStatistics() {
        double totalSalesAmount = 0;
        int completedOrderCount = completedOrderHistories.size();

        for (OrderHistory orderHistory : completedOrderHistories) {
            totalSalesAmount += orderHistory.total_price;
        }

        totalSales.setText(CurrencyUtils.formatVND(totalSalesAmount));
        totalOrders.setText(String.valueOf(completedOrderCount));
    }

    private void updateChartData(String period) {
        List<Entry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        generateSalesData(entries, labels, period);

        if (entries.isEmpty()) {
            for (int i = 0; i < 7; i++) {
                entries.add(new Entry(i, 0));
                labels.add("No Data");
            }
        }

        XAxis xAxis = salesChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setLabelCount(Math.min(labels.size(), 7), false);

        LineDataSet dataSet = new LineDataSet(entries, "Sales");
        dataSet.setColor(Color.parseColor("#2196F3"));
        dataSet.setCircleColor(Color.parseColor("#2196F3"));
        dataSet.setLineWidth(3f);
        dataSet.setCircleRadius(6f);
        dataSet.setDrawValues(true);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(10f);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(Color.parseColor("#802196F3"));

        LineData lineData = new LineData(dataSet);
        salesChart.setData(lineData);
        salesChart.animateX(1000);
        salesChart.invalidate();
    }

    private void generateSalesData(List<Entry> entries, List<String> labels, String period) {
        LinkedHashMap<String, Double> salesByPeriod = createPeriodMap(period);
        SimpleDateFormat labelFormat = getLabelFormat(period);

        for (OrderHistory orderHistory : completedOrderHistories) {
            if (orderHistory.created_date > 0) {
                Calendar calendar = Calendar.getInstance();
                calendar.setTimeInMillis(orderHistory.created_date);
                String periodKey = formatPeriodKey(calendar, period, labelFormat);

                if (salesByPeriod.containsKey(periodKey)) {
                    double salesInVND = orderHistory.total_price;
                    salesByPeriod.put(periodKey, salesByPeriod.get(periodKey) + salesInVND);
                }
            }
        }

        convertToChartData(salesByPeriod, entries, labels);
    }

    private LinkedHashMap<String, Double> createPeriodMap(String period) {
        LinkedHashMap<String, Double> map = new LinkedHashMap<>();
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat labelFormat = getLabelFormat(period);

        int periodCount = getPeriodCount(period);
        int calendarField = getCalendarField(period);

        // Create periods in ascending order (oldest to newest)
        for (int i = 0; i < periodCount; i++) {
            calendar.setTimeInMillis(System.currentTimeMillis());
            calendar.add(calendarField, -(periodCount - 1 - i));
            String key = formatPeriodKey(calendar, period, labelFormat);
            map.put(key, 0.0);
        }

        return map;
    }

    private SimpleDateFormat getLabelFormat(String period) {
        switch (period) {
            case "Daily":
                return new SimpleDateFormat("MMM dd", Locale.getDefault());
            case "Monthly":
                return new SimpleDateFormat("MMM yyyy", Locale.getDefault());
            case "Yearly":
                return new SimpleDateFormat("yyyy", Locale.getDefault());
            default:
                return new SimpleDateFormat("MMM yyyy", Locale.getDefault());
        }
    }

    private int getPeriodCount(String period) {
        switch (period) {
            case "Daily":
                return 7;
            case "Monthly":
                return 6;
            case "Yearly":
                return 3;
            default:
                return 6;
        }
    }

    private int getCalendarField(String period) {
        switch (period) {
            case "Daily":
                return Calendar.DAY_OF_YEAR;
            case "Monthly":
                return Calendar.MONTH;
            case "Yearly":
                return Calendar.YEAR;
            default:
                return Calendar.MONTH;
        }
    }

    private String formatPeriodKey(Calendar calendar, String period, SimpleDateFormat labelFormat) {
        return labelFormat.format(calendar.getTime());
    }

    private void convertToChartData(LinkedHashMap<String, Double> dataMap, List<Entry> entries, List<String> labels) {
        int index = 0;
        for (Map.Entry<String, Double> entry : dataMap.entrySet()) {
            entries.add(new Entry(index, entry.getValue().floatValue()));
            labels.add(entry.getKey());
            index++;
        }
    }
}
