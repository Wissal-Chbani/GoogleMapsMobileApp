package com.example.googlemaps;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.example.googlemaps.databinding.ActivityMapsBinding;

import java.util.ArrayList;

public class MapsActivity extends AppCompatActivity implements OnMapReadyCallback, GoogleMap.OnMapLongClickListener, GoogleMap.OnMarkerClickListener {

    private GoogleMap mMap;
    private ActivityMapsBinding binding;
    private static final int PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION = 1;
    private ArrayList<LatLng> markerPositions = new ArrayList<>();
    private LatLng pendingPosition;
    private static final int REQUEST_MARKER_INFO = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        // relire la liste des markers
        if (savedInstanceState != null) {
            markerPositions = savedInstanceState.getParcelableArrayList("markers");
            if (markerPositions == null) {
                markerPositions = new ArrayList<>();
            }
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // recréer les markers dans onMapReady
        for (LatLng position : markerPositions) {
            mMap.addMarker(
                    new MarkerOptions()
                            .position(position)
                            .title("Lat: " + position.latitude + ", Lng: " + position.longitude)
            );
        }

        // Marker à IMT Atlantique Brest
        LatLng imtBrest = new LatLng(48.359285, -4.569933);
        mMap.addMarker(new MarkerOptions().position(imtBrest).title("IMT Atlantique Brest"));
        mMap.moveCamera(CameraUpdateFactory.newLatLng(imtBrest));

        // Interactions de base demandées
        mMap.getUiSettings().setZoomGesturesEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(true);

        // associer à la carte une instance de la classe qui implemente GoogleMap.OnMapLongClickListener à l’aide de la méthode
        mMap.setOnMapLongClickListener(this);

        // Affichage de la position courante
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    PERMISSIONS_REQUEST_ACCESS_FINE_LOCATION
            );
        }
        // associer le listener
        mMap.setOnMarkerClickListener(this);
    }

    // cree le menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.map_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_normal) {
            mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
            return true;
        } else if (id == R.id.menu_hybrid) {
            mMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
            return true;
        } else if (id == R.id.menu_satellite) {
            mMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    //Ajouter dynamiquement des markers sur la carte
    @Override
    public void onMapLongClick(@NonNull LatLng latLng) {

        // mémoriser la position
        pendingPosition = latLng;

        // lancer l'activité de saisie
        Intent intent = new Intent(this, MarkerInfoActivity.class);
        startActivityForResult(intent, REQUEST_MARKER_INFO);
    }

    // sauvegarder la liste makerPositions avant destruction
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putParcelableArrayList("markers", markerPositions);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_MARKER_INFO && resultCode == RESULT_OK && data != null) {
            String title = data.getStringExtra("title");

            mMap.addMarker(
                    new MarkerOptions()
                            .position(pendingPosition)
                            .title(title)
            );

            // ✅ IMPORTANT pour la persistance
            markerPositions.add(pendingPosition);
        }
    }

    @Override
    public boolean onMarkerClick(@NonNull com.google.android.gms.maps.model.Marker marker) {

        Intent intent = new Intent(this, MarkerDetailActivity.class);
        intent.putExtra("title", marker.getTitle());

        startActivity(intent);

        return false;
    }
}