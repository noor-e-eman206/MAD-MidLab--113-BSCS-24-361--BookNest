package com.example.booknest.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.booknest.R;
import com.example.booknest.utils.BookRepository;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

/**
 * Shows the categories as coloured cards in a grid.
 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    /** The fragment decides what happens when a category is tapped. */
    public interface OnCategoryClickListener {
        void onCategoryClick(String categoryName);
    }

    // Card colours repeat in this order
    private static final int[] CARD_COLORS = {R.color.plum, R.color.olive, R.color.plum_dark};

    private final List<String> categories;
    private final OnCategoryClickListener listener;

    public CategoryAdapter(List<String> categories, OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        holder.bind(categories.get(position), position);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView card;
        private final TextView tvName;
        private final TextView tvCount;

        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardCategory);
            tvName = itemView.findViewById(R.id.tvCategoryName);
            tvCount = itemView.findViewById(R.id.tvCategoryCount);
        }

        void bind(String name, int position) {
            Context context = itemView.getContext();
            int bookCount = BookRepository.getBooksByCategory(context, name).size();

            tvName.setText(name);
            tvCount.setText(context.getResources()
                    .getQuantityString(R.plurals.category_book_count, bookCount, bookCount));
            card.setCardBackgroundColor(
                    ContextCompat.getColor(context, CARD_COLORS[position % CARD_COLORS.length]));
            card.setOnClickListener(v -> listener.onCategoryClick(name));
        }
    }
}
