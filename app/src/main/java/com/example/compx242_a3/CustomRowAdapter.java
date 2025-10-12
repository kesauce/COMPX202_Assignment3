package com.example.compx242_a3;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.ArrayList;


public class CustomRowAdapter extends ArrayAdapter<PlaceData> {
    private final Context context;
    private final ArrayList<PlaceData> placeDataArray;

    public CustomRowAdapter(Context context, ArrayList<PlaceData> data) {
        super(context, R.layout.row_listview, data);
        this.context = context;
        placeDataArray = data;
    }

    @NonNull
    @SuppressLint("ViewHolder")
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {

        LayoutInflater inflater = LayoutInflater.from(getContext());
        convertView = inflater.inflate(R.layout.row_listview, parent, false);

        PlaceData placeData = placeDataArray.get(position);

        TextView title = convertView.findViewById(R.id.tv_row_title);
        title.setText(placeData.title);

        TextView tv_data = convertView.findViewById(R.id.tv_data);
        LinearLayout ll_rating = convertView.findViewById(R.id.ll_rating);

        //If the row to be displayed is the ratings row
        if (placeData.data == null) {

            RatingBar rb_rating = convertView.findViewById(R.id.rb_rating);
            TextView tv_rating = convertView.findViewById(R.id.tv_rating);

            //Display ratings row
            tv_data.setVisibility(View.GONE);
            ll_rating.setVisibility(View.VISIBLE);

            //Set views
            rb_rating.setRating((float) placeData.rating);
            tv_rating.setText(String.format(context.getString(R.string.lv_ratings_text), placeData.rating, placeData.ratingCount));
        } else {
            //Display text row
            ll_rating.setVisibility(View.GONE);
            tv_data.setText(placeData.data);
        }

        return convertView;
    }
}
