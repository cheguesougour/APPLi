package com.enastic.appli;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.List;

public class ChapitreAdapter extends BaseAdapter {

    private Context context;
    private List<Chapitre> chapitres;
    private OnFavoriClickListener favoriClickListener;

    public interface OnFavoriClickListener {
        void onFavoriClick(int position);
    }

    public ChapitreAdapter(Context context, List<Chapitre> chapitres, OnFavoriClickListener listener) {
        this.context = context;
        this.chapitres = chapitres;
        this.favoriClickListener = listener;
    }

    @Override
    public int getCount() {
        return chapitres.size();
    }

    @Override
    public Object getItem(int position) {
        return chapitres.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_chapitre, parent, false);
        }

        Chapitre chapitre = chapitres.get(position);

        TextView titreChapitre = convertView.findViewById(R.id.titreChapitre);
        TextView etoileFavori = convertView.findViewById(R.id.etoileFavori);

        titreChapitre.setText(chapitre.getTitre());

        if (chapitre.isFavori()) {
            etoileFavori.setText("★");
        } else {
            etoileFavori.setText("☆");
        }

        etoileFavori.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (favoriClickListener != null) {
                    favoriClickListener.onFavoriClick(position);
                }
            }
        });

        return convertView;
    }

    public void setChapitres(List<Chapitre> nouvelleListe) {
        this.chapitres = nouvelleListe;
        notifyDataSetChanged();
    }
}