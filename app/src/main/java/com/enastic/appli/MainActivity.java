package com.enastic.appli;

import android.annotation.SuppressLint;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.VideoView;
import androidx.appcompat.app.AppCompatActivity;
import android.media.MediaPlayer;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements ChapitreAdapter.OnFavoriClickListener {

    private VideoView lecteur;
    private Button btnLire, btnPause, btnRetour, btnAvance, btnVoirFavoris;
    private Button btnPleinEcran;
    private ListView listeChapitres;
    private List<Chapitre> chapitres;
    private List<Chapitre> chapitresFavoris;
    private ChapitreAdapter adapter;
    private int videoEnCours;
    private boolean afficherFavoris = false;
    private LinearLayout layoutControles;

    // Variables pour la SeekBar
    private SeekBar seekBarVideo;
    private TextView tempsActuel, tempsTotal;
    private Handler handler = new Handler();
    private Runnable runnable;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Lier les vues
        lecteur = findViewById(R.id.monLecteur);
        lecteur.setZOrderOnTop(true);

        btnLire = findViewById(R.id.btnLire);
        btnPause = findViewById(R.id.btnPause);
        btnRetour = findViewById(R.id.btnRetour);
        btnAvance = findViewById(R.id.btnAvance);
        btnVoirFavoris = findViewById(R.id.btnVoirFavoris);
        btnPleinEcran = findViewById(R.id.btnPleinEcran);
        listeChapitres = findViewById(R.id.listeChapitres);
        layoutControles = findViewById(R.id.layoutControles);

        // Lier la SeekBar et les TextView de temps
        seekBarVideo = findViewById(R.id.seekBarVideo);
        tempsActuel = findViewById(R.id.tempsActuel);
        tempsTotal = findViewById(R.id.tempsTotal);

        // Créer la liste de chapitres
        creerListeChapitres();
        chapitresFavoris = new ArrayList<>();

        // Configurer l'adaptateur
        adapter = new ChapitreAdapter(this, chapitres, this);
        listeChapitres.setAdapter(adapter);

        // Charger la première vidéo
        if (!chapitres.isEmpty()) {
            chargerVideo(chapitres.get(0).getVideoResId());
        }

        // Initialiser la SeekBar
        initialiserSeekBar();

        // === CONTRÔLES DE LECTURE ===

        btnLire.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                lecteur.start();
                mettreAJourSeekBar();
            }
        });

        btnPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                lecteur.pause();
                handler.removeCallbacks(runnable);
            }
        });


        btnRetour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int position = lecteur.getCurrentPosition();
                lecteur.seekTo(Math.max(position - 10000, 0));
            }
        });

        btnAvance.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int position = lecteur.getCurrentPosition();
                int duree = lecteur.getDuration();
                lecteur.seekTo(Math.min(position + 10000, duree));
            }
        });

        // === CLIC SUR UN CHAPITRE ===
        listeChapitres.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                List<Chapitre> listeActive = afficherFavoris ? chapitresFavoris : chapitres;
                Chapitre chapitre = listeActive.get(position);
                chargerVideo(chapitre.getVideoResId());
                lecteur.start();
                mettreAJourSeekBar();
            }
        });

        // === BOUTON VOIR FAVORIS ===
        btnVoirFavoris.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                afficherFavoris = !afficherFavoris;

                if (afficherFavoris) {
                    chapitresFavoris.clear();
                    for (Chapitre c : chapitres) {
                        if (c.isFavori()) {
                            chapitresFavoris.add(c);
                        }
                    }
                    adapter.setChapitres(chapitresFavoris);
                    btnVoirFavoris.setText("📚 VOIR TOUS LES CHAPITRES");
                } else {
                    adapter.setChapitres(chapitres);
                    btnVoirFavoris.setText("⭐ VOIR LES FAVORIS");
                }
            }
        });

        // === BOUTON PLEIN ÉCRAN ===
        btnPleinEcran.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activerPleinEcran();
            }
        });

        // === TOUCHER LE LECTEUR POUR SORTIR DU PLEIN ÉCRAN ===
        lecteur.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                desactiverPleinEcran();
            }
        });
    }

    private void chargerVideo(int videoResId) {
        videoEnCours = videoResId;
        String chemin = "android.resource://" + getPackageName() + "/" + videoResId;
        lecteur.setVideoURI(Uri.parse(chemin));

        lecteur.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                int duree = lecteur.getDuration();
                seekBarVideo.setMax(duree);
                tempsTotal.setText(formaterTemps(duree));
            }
        });
    }

    // === BARRE DE PROGRESSION ===
    private void initialiserSeekBar() {
        seekBarVideo.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    lecteur.seekTo(progress);
                }
                tempsActuel.setText(formaterTemps(progress));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                handler.removeCallbacks(runnable);
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (lecteur.isPlaying()) {
                    mettreAJourSeekBar();
                }
            }
        });
    }

    private void mettreAJourSeekBar() {
        runnable = new Runnable() {
            @Override
            public void run() {
                if (lecteur != null && lecteur.isPlaying()) {
                    int position = lecteur.getCurrentPosition();
                    int duree = lecteur.getDuration();

                    if (duree > 0) {
                        seekBarVideo.setProgress(position);
                        tempsActuel.setText(formaterTemps(position));
                    }
                }
                handler.postDelayed(this, 500);
            }
        };
        handler.postDelayed(runnable, 500);
    }

    private String formaterTemps(int millisecondes) {
        int secondes = millisecondes / 1000;
        int minutes = secondes / 60;
        secondes = secondes % 60;
        return String.format("%02d:%02d", minutes, secondes);
    }

    // === PLEIN ÉCRAN ===
    private void activerPleinEcran() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );

        lecteur.getLayoutParams().height = ViewGroup.LayoutParams.MATCH_PARENT;
        lecteur.requestLayout();

        findViewById(R.id.titreApp).setVisibility(View.GONE);
        layoutControles.setVisibility(View.GONE);
        listeChapitres.setVisibility(View.GONE);
        btnVoirFavoris.setVisibility(View.GONE);
        seekBarVideo.setVisibility(View.GONE);
        tempsActuel.setVisibility(View.GONE);
        tempsTotal.setVisibility(View.GONE);
    }

    private void desactiverPleinEcran() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);

        int hauteurDp = 220;
        float densite = getResources().getDisplayMetrics().density;
        int hauteurPx = (int) (hauteurDp * densite);

        lecteur.getLayoutParams().height = hauteurPx;
        lecteur.requestLayout();

        findViewById(R.id.titreApp).setVisibility(View.VISIBLE);
        layoutControles.setVisibility(View.VISIBLE);
        listeChapitres.setVisibility(View.VISIBLE);
        btnVoirFavoris.setVisibility(View.VISIBLE);
        seekBarVideo.setVisibility(View.VISIBLE);
        tempsActuel.setVisibility(View.VISIBLE);
        tempsTotal.setVisibility(View.VISIBLE);
    }

    private void creerListeChapitres() {
        chapitres = new ArrayList<>();
        chapitres.add(new Chapitre("Introduction", R.raw.introduction));
        chapitres.add(new Chapitre("Chapitre 1 : Les bases", R.raw.chapitre1));
        chapitres.add(new Chapitre("Chapitre 2 : ", R.raw.chapitre2));
        chapitres.add(new Chapitre("Conclusion", R.raw.conclusion));
        chapitres.add(new Chapitre("Vidéo tutoriel", R.raw.tuto_video));
    }

    @Override
    public void onFavoriClick(int position) {
        List<Chapitre> listeActive = afficherFavoris ? chapitresFavoris : chapitres;
        Chapitre chapitre = listeActive.get(position);

        chapitre.setFavori(!chapitre.isFavori());

        if (afficherFavoris) {
            chapitresFavoris.clear();
            for (Chapitre c : chapitres) {
                if (c.isFavori()) {
                    chapitresFavoris.add(c);
                }
            }
            adapter.setChapitres(chapitresFavoris);
        } else {
            adapter.setChapitres(chapitres);
        }
    }

    @Override
    public void onBackPressed() {
        if (findViewById(R.id.titreApp).getVisibility() == View.GONE) {
            desactiverPleinEcran();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
    }
}