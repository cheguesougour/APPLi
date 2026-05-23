package com.enastic.appli;

public class Chapitre {
    private String titre;
    private int videoResId; // ID de la vidéo dans raw
    private boolean favori;

    public Chapitre(String titre, int videoResId) {
        this.titre = titre;
        this.videoResId = videoResId;
        this.favori = false;
    }

    public String getTitre() {
        return titre;
    }

    public int getVideoResId() {
        return videoResId;
    }

    public boolean isFavori() {
        return favori;
    }

    public void setFavori(boolean favori) {
        this.favori = favori;
    }
}