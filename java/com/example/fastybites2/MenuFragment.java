package com.example.fastybites2;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import java.util.ArrayList;

public class MenuFragment extends Fragment {

    public interface MenuFragmentListener {
        void onOrderPlaced(Bundle orderBundle);
    }

    private MenuFragmentListener listener;
    private ArrayList<FoodItem> foodList;
    private CustomAdapter adapter;

    private ListView listView;
    private EditText etName, etAddress;
    private RadioGroup rgOrderType, rgPayment;
    private Button btnOrderNow, btnClear;

    public MenuFragment() {}

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof MenuFragmentListener) {
            listener = (MenuFragmentListener) context;
        } else {
            throw new RuntimeException(context + " must implement MenuFragmentListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_menu, container, false);

        listView = root.findViewById(R.id.menu_listview);
        etName = root.findViewById(R.id.et_customer_name);
        etAddress = root.findViewById(R.id.et_address);
        rgOrderType = root.findViewById(R.id.rg_order_type);
        rgPayment = root.findViewById(R.id.rg_payment);
        btnOrderNow = root.findViewById(R.id.btn_order_now);
        btnClear = root.findViewById(R.id.btn_clear);

        foodList = new ArrayList<>();
        foodList.add(new FoodItem(R.drawable.pizza, "Margherita Pizza", 12.99));
        foodList.add(new FoodItem(R.drawable.classic_burger, "Classic Burger", 8.99));
        foodList.add(new FoodItem(R.drawable.crispy_fries, "Crispy Fries", 4.99));
        foodList.add(new FoodItem(R.drawable.club_sandwich, "Club Sandwich", 7.99));

        adapter = new CustomAdapter(requireContext(), foodList, () -> {});
        listView.setAdapter(adapter);

        rgOrderType.check(R.id.rb_pickup);
        etAddress.setText("N/A");
        etAddress.setEnabled(false);

        rgOrderType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_delivery) {
                etAddress.setText("");
                etAddress.setEnabled(true);
            } else {
                etAddress.setText("N/A");
                etAddress.setEnabled(false);
            }
        });

        btnOrderNow.setOnClickListener(v -> processOrder());
        btnClear.setOnClickListener(v -> confirmClearOrder());

        return root;
    }

    private void processOrder() {
        String name = etName.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String orderType = (rgOrderType.getCheckedRadioButtonId() == R.id.rb_delivery) ? "Delivery" : "Pickup";
        String payment = (rgPayment.getCheckedRadioButtonId() == R.id.rb_card) ? "Card" : "Cash";

        boolean anyItem = false;
        boolean uncheckedItemFound = false;
        double total = 0;
        ArrayList<FoodItem> selectedItems = new ArrayList<>();

        for (FoodItem item : foodList) {
            if (item.getQuantity() > 0 && item.isSelected()) {
                anyItem = true;
                selectedItems.add(item);
                total += item.subtotal();
            } else if (item.getQuantity() > 0 || !item.isSelected()) {
                uncheckedItemFound = true;
            }
        }

        if (uncheckedItemFound && !anyItem) {
            showAlert("Please check the items you want to order.");
            return;
        }

        if (!anyItem) {
            showAlert("Please add at least one item.");
            return;
        }

        if (TextUtils.isEmpty(name)) {
            showAlert("Please enter your name.");
            return;
        }

        if (orderType.equals("Delivery") && TextUtils.isEmpty(address)) {
            showAlert("Please enter delivery address.");
            return;
        }

        if (orderType.equals("Pickup")) {
            address = "N/A";
        }

        Bundle bundle = new Bundle();
        bundle.putString("customerName", name);
        bundle.putString("orderType", orderType);
        bundle.putString("address", address);
        bundle.putString("payment", payment);
        bundle.putSerializable("selectedItems", selectedItems);
        bundle.putDouble("total", total);

        Toast.makeText(requireContext(), "Order confirmed! Loading summary...", Toast.LENGTH_SHORT).show();

        if (listener != null) listener.onOrderPlaced(bundle);
    }

    private void confirmClearOrder() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Clear Order")
                .setMessage("Are you sure you want to clear the order?")
                .setPositiveButton("Yes", (dialog, which) -> clearOrder())
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void clearOrder() {
        etName.setText("");
        etAddress.setText("N/A");
        rgOrderType.check(R.id.rb_pickup);
        rgPayment.check(R.id.rb_cash);
        etAddress.setEnabled(false);

        for (FoodItem item : foodList) {
            item.setQuantity(0);
            item.setSelected(false);
        }
        adapter.notifyDataSetChanged();

        Toast.makeText(requireContext(), "Order cleared.", Toast.LENGTH_SHORT).show();
    }

    private void showAlert(String msg) {
        new AlertDialog.Builder(requireContext())
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }
}
