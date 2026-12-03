package br.edu.uemg.meudiariodeviagens;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Toast;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;

import br.edu.uemg.meudiariodeviagens.DAO.ViagemDAO;
import br.edu.uemg.meudiariodeviagens.Model.ViagemModel;

public class MapaViagens extends AppCompatActivity {

    //Argumentos
    MapView mapView;
    ViagemDAO viagemDAO;
    ArrayList<ViagemModel> listaViagens;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mapa);

        //Recomendações do OSMDROID
        Configuration.getInstance().setUserAgentValue(getPackageName());
        mapView = (MapView) findViewById(R.id.mapView);

        //Configurações iniciais do mapa
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setBuiltInZoomControls(true);
        mapView.setMultiTouchControls(true);

        //busco as viagens salvas no banco
        viagemDAO = new ViagemDAO(MapaViagens.this);
        listaViagens = viagemDAO.listarViagens();
        viagemDAO.close();

        GeoPoint pontoCentral = null;
        for(ViagemModel viagem : listaViagens){
            //só entram no mapa as viagens que tiveram o GPS capturado
            if(viagem.getLatitude() != 0 || viagem.getLongitude() != 0){
                GeoPoint ponto = new GeoPoint(viagem.getLatitude(), viagem.getLongitude());
                Marker marker = new Marker(mapView);
                marker.setPosition(ponto);
                marker.setTitle(viagem.getLocal());
                marker.setSnippet(viagem.getData());
                mapView.getOverlays().add(marker);
                if(pontoCentral == null){
                    pontoCentral = ponto; //a primeira da lista é a mais recente
                }
            }
        }
        if(pontoCentral != null){
            mapView.getController().setZoom(12.0);
            mapView.getController().setCenter(pontoCentral);
        }else{
            mapView.getController().setZoom(4.0);
            Toast.makeText(this, "Nenhuma viagem com localização salva",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }
}