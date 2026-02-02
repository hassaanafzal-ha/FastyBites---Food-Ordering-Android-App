package com.example.fastybites2;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import java.util.ArrayList;

public class SummaryFragment extends Fragment {

    private TextView tvCustomer, tvOrderType, tvAddress, tvPayment, tvTotal;
    private LinearLayout itemsContainer;
    private Button shareBtn;

    private ArrayList<FoodItem> selectedItems;
    private String name, orderType, address, payment;
    private double total;

    public SummaryFragment() { }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_summary, container, false);

        tvCustomer = root.findViewById(R.id.tvName);
        tvOrderType = root.findViewById(R.id.tvOrderType);
        tvAddress = root.findViewById(R.id.tvAddress);
        tvPayment = root.findViewById(R.id.tvPayment);
        tvTotal = root.findViewById(R.id.tvTotal);
        itemsContainer = root.findViewById(R.id.items_container);
        shareBtn = root.findViewById(R.id.shareBtn);

        Bundle args = getArguments();
        if (args != null) {
            name = args.getString("customerName");
            orderType = args.getString("orderType");
            address = args.getString("address");
            payment = args.getString("payment");
            total = args.getDouble("total", 0.0);
            selectedItems = (ArrayList<FoodItem>) args.getSerializable("selectedItems");

            tvCustomer.setText(name);
            tvOrderType.setText(orderType);
            tvAddress.setText(address);
            tvPayment.setText(payment);
            tvTotal.setText(String.format("$ %.2f", total));

            itemsContainer.removeAllViews();
            if (selectedItems != null) {
                for (FoodItem fi : selectedItems) {
                    View itemRow = inflater.inflate(R.layout.summary_item_row, itemsContainer, false);
                    ImageView iv = itemRow.findViewById(R.id.sum_item_image);
                    TextView tvName = itemRow.findViewById(R.id.sum_item_name);
                    TextView tvQty = itemRow.findViewById(R.id.sum_item_qty);
                    TextView tvSub = itemRow.findViewById(R.id.sum_item_subtotal);

                    iv.setImageResource(fi.getImageResId());
                    tvName.setText(fi.getName());
                    tvQty.setText("Qty: " + fi.getQuantity());
                    tvSub.setText(String.format("$ %.2f", fi.subtotal()));

                    itemsContainer.addView(itemRow);
                }
            }
        }

        shareBtn.setOnClickListener(v -> shareOrderDetails());

        return root;
    }

    private void shareOrderDetails() {
        if (selectedItems == null || selectedItems.isEmpty()) {
            Toast.makeText(requireContext(), "No items to share!", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("🍔 *Fasty Bites Order Summary* 🍟\n\n");
        sb.append("👤 Customer: ").append(name).append("\n");
        sb.append("📦 Order Type: ").append(orderType).append("\n");
        sb.append("🏠 Address: ").append(address).append("\n");
        sb.append("💳 Payment: ").append(payment).append("\n\n");
        sb.append("🧾 *Items Ordered:*\n");

        for (FoodItem fi : selectedItems) {
            sb.append("• ").append(fi.getName())
                    .append(" x").append(fi.getQuantity())
                    .append(" — $").append(String.format("%.2f", fi.subtotal()))
                    .append("\n");
        }

        sb.append("\n💰 *Total Bill:* $").append(String.format("%.2f", total));

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Fasty Bites Order Summary");
        intent.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(intent, "Share Order via"));
    }
}
