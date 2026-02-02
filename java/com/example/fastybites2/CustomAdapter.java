package com.example.fastybites2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import java.util.ArrayList;

public class CustomAdapter extends BaseAdapter {

    public interface QuantityChangeListener {
        void onQuantityChanged();
    }

    private Context context;
    private ArrayList<FoodItem> items;
    private LayoutInflater inflater;
    private QuantityChangeListener qcListener;

    public CustomAdapter(Context context, ArrayList<FoodItem> items, QuantityChangeListener listener) {
        this.context = context;
        this.items = items;
        this.qcListener = listener;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() { return items.size(); }

    @Override
    public Object getItem(int position) { return items.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    static class ViewHolder {
        CheckBox cbSelect;
        ImageView ivPic;
        TextView tvNamePrice, tvQty;
        Button btnPlus, btnMinus;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        final ViewHolder vh;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.list_item_menu, parent, false);
            vh = new ViewHolder();
            vh.cbSelect = convertView.findViewById(R.id.item_box);
            vh.ivPic = convertView.findViewById(R.id.item_image);
            vh.tvNamePrice = convertView.findViewById(R.id.item_name_price);
            vh.tvQty = convertView.findViewById(R.id.item_quantity);
            vh.btnPlus = convertView.findViewById(R.id.btn_plus);
            vh.btnMinus = convertView.findViewById(R.id.btn_minus);
            convertView.setTag(vh);
        } else {
            vh = (ViewHolder) convertView.getTag();
        }

        final FoodItem item = items.get(position);

        vh.ivPic.setImageResource(item.getImageResId());
        vh.tvNamePrice.setText(String.format("%s  —  $%.2f", item.getName(), item.getPrice()));
        vh.tvQty.setText(String.valueOf(item.getQuantity()));

        vh.cbSelect.setOnCheckedChangeListener(null);
        vh.cbSelect.setChecked(item.isSelected());
        vh.cbSelect.setOnCheckedChangeListener((buttonView, isChecked) -> item.setSelected(isChecked));

        vh.btnPlus.setOnClickListener(v -> {
            item.setQuantity(item.getQuantity() + 1);
            vh.tvQty.setText(String.valueOf(item.getQuantity()));
            if (qcListener != null) qcListener.onQuantityChanged();
        });

        vh.btnMinus.setOnClickListener(v -> {
            if (item.getQuantity() > 0) {
                item.setQuantity(item.getQuantity() - 1);
                vh.tvQty.setText(String.valueOf(item.getQuantity()));
                if (qcListener != null) qcListener.onQuantityChanged();
            }
        });

        return convertView;
    }
}
