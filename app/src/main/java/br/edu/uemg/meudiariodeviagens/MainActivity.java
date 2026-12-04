package br.edu.uemg.meudiariodeviagens;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.FileProvider;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;

import br.edu.uemg.meudiariodeviagens.DAO.ViagemDAO;
import br.edu.uemg.meudiariodeviagens.Model.ViagemModel;

public class MainActivity extends AppCompatActivity {

    //Argumentos
    ListView lstViagens;
    ViagemDAO viagemDAO;
    ArrayList<ViagemModel> listaViagens;
    ViagemModel viagemModel;
    ArrayAdapter adapter;
    Button btnCadastrar;
    Button btnMapa;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnCadastrar = (Button) findViewById(R.id.btnCadastrar); //link entre XML e Java
        btnCadastrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //de onde estou para onde vou
                Intent intent = new Intent(MainActivity.this, Viagens.class);
                startActivity(intent); //abre a tela de cadastro
            }
        });
        btnMapa = (Button) findViewById(R.id.btnMapa);
        btnMapa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, MapaViagens.class);
                startActivity(intent); //abre a tela do mapa
            }
        });
        lstViagens = (ListView) findViewById(R.id.listaViagens);
        lstViagens.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view,
                                    int position, long id) {
                ViagemModel selectViagem = (ViagemModel)
                        adapterView.getItemAtPosition(position);
                Intent intent = new Intent(MainActivity.this, Viagens.class);
                //Parâmetro para passar a viagem selecionada para a tela de edição
                intent.putExtra("selectViagem", selectViagem);
                startActivity(intent);
            }
        });
        lstViagens.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> adapterView, View view,
                                           int position, long id) {
                viagemModel = (ViagemModel) adapterView.getItemAtPosition(position);
                return false;
            }
        });
        //context menu
        registerForContextMenu(lstViagens);

    }

    public void carregarListaViagens(){
        viagemDAO = new ViagemDAO(MainActivity.this);
        listaViagens = viagemDAO.listarViagens();
        viagemDAO.close();
        if(listaViagens != null){
            adapter = new ArrayAdapter<ViagemModel>
                    (MainActivity.this, android.R.layout.simple_list_item_1, listaViagens);
            lstViagens.setAdapter(adapter);
        }
    }

    //monta o texto (e a foto, se tiver) e abre a lista de aplicativos para enviar
    public void compartilharViagem(ViagemModel viagem){
        String texto = "Viagem: " + viagem.getLocal() + "\nData: " + viagem.getData()
                + "\n" + viagem.getObservacoes();
        if(viagem.getLatitude() != 0 || viagem.getLongitude() != 0){
            texto += "\nLocalização: https://www.openstreetmap.org/?mlat=" + viagem.getLatitude()
                    + "&mlon=" + viagem.getLongitude() + "#map=15/" + viagem.getLatitude()
                    + "/" + viagem.getLongitude();
        }
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.putExtra(Intent.EXTRA_TEXT, texto);
        String caminho = viagem.getCaminhoFoto();
        if(caminho != null && !caminho.isEmpty() && new File(caminho).exists()){
            //com foto: entrego o arquivo pelo FileProvider
            Uri uriFoto = FileProvider.getUriForFile(MainActivity.this,
                    "br.edu.uemg.meudiariodeviagens.fileprovider", new File(caminho));
            intent.setType("image/jpeg");
            intent.putExtra(Intent.EXTRA_STREAM, uriFoto);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }else{
            intent.setType("text/plain");
        }
        startActivity(Intent.createChooser(intent, "Compartilhar viagem"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarListaViagens();
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        MenuItem menuShare = menu.add("Compartilhar viagem");
        menuShare.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(@NonNull MenuItem menuItem) {
                compartilharViagem(viagemModel);
                return true;
            }
        });
        MenuItem menuDelete = menu.add("Deletar viagem");
        menuDelete.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(@NonNull MenuItem menuItem) {
                //apago o arquivo da foto antes de apagar a viagem
                String caminho = viagemModel.getCaminhoFoto();
                if(caminho != null && !caminho.isEmpty()){
                    File arquivoFoto = new File(caminho);
                    if(arquivoFoto.exists()){
                        arquivoFoto.delete();
                    }
                }
                viagemDAO = new ViagemDAO(MainActivity.this);
                viagemDAO.deletarViagem(viagemModel);
                viagemDAO.close();
                carregarListaViagens();
                Toast.makeText(MainActivity.this, "Viagem excluída", Toast.LENGTH_SHORT).show();
                return true;
            }
        });
    }
}