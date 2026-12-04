package br.edu.uemg.meudiariodeviagens;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.media.ExifInterface;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import br.edu.uemg.meudiariodeviagens.DAO.ViagemDAO;
import br.edu.uemg.meudiariodeviagens.Model.ViagemModel;

public class Viagens extends AppCompatActivity implements LocationListener {

    private static final int PERMISSION_REQUEST = 1001;

    EditText txtLocalViagem;
    EditText txtObservacoesViagem;
    TextView txtLocalizacao;
    TextView txtTituloTela;
    Button btnModificar;
    Button btnFoto;
    Button btnGps;
    ImageView imgFoto;
    String caminhoFotoAtual = "";
    LocationManager locationManager;

    ViagemModel viagemModel, editarViagemModel;
    ViagemDAO viagemDAO;

    //resposta da câmera: se a foto foi tirada eu guardo o caminho e mostro na tela
    ActivityResultLauncher<Uri> tirarFoto = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            new ActivityResultCallback<Boolean>() {
                @Override
                public void onActivityResult(Boolean foiTirada) {
                    if(foiTirada){
                        viagemModel.setCaminhoFoto(caminhoFotoAtual);
                        mostrarFoto(caminhoFotoAtual);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viagens);

        viagemModel = new ViagemModel();
        viagemDAO = new ViagemDAO(Viagens.this);
        Intent intent = getIntent();
        editarViagemModel    = (ViagemModel) intent.getSerializableExtra("selectViagem");
        txtLocalViagem       = (EditText) findViewById(R.id.localViagem);
        txtObservacoesViagem = (EditText) findViewById(R.id.observacoesViagem);
        txtLocalizacao       = (TextView) findViewById(R.id.txtLocalizacao);
        txtTituloTela        = (TextView) findViewById(R.id.txtTituloTela);
        btnModificar         = (Button)   findViewById(R.id.btnModificar);
        btnFoto              = (Button)   findViewById(R.id.btnFoto);
        btnGps               = (Button)   findViewById(R.id.btnGps);
        imgFoto              = (ImageView) findViewById(R.id.imgFoto);
        //GPS
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        //agora defino se é para salvar ou alterar
        if(editarViagemModel != null){
            //alterar
            btnModificar.setText("Atualizar");
            txtTituloTela.setText("Editar viagem");
            txtLocalViagem.setText(editarViagemModel.getLocal());
            txtObservacoesViagem.setText(editarViagemModel.getObservacoes());
            //copio o objeto inteiro para não perder data, foto e GPS
            viagemModel = editarViagemModel;
            mostrarFoto(viagemModel.getCaminhoFoto());
            if(viagemModel.getLatitude() != 0 || viagemModel.getLongitude() != 0){
                mostrarLocalizacao(viagemModel.getLatitude(), viagemModel.getLongitude());
            }
        }else{
            //salvar
            btnModificar.setText("Cadastrar");
            txtTituloTela.setText("Nova viagem");
            //a data de hoje entra automaticamente
            SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            viagemModel.setData(formato.format(new Date()));
            viagemModel.setCaminhoFoto("");
        }
        btnFoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //crio o arquivo vazio onde a câmera vai gravar a foto
                File pasta = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
                File arquivo = new File(pasta, "viagem_" + System.currentTimeMillis() + ".jpg");
                caminhoFotoAtual = arquivo.getAbsolutePath();
                Uri uriFoto = FileProvider.getUriForFile(Viagens.this,
                        "br.edu.uemg.meudiariodeviagens.fileprovider", arquivo);
                tirarFoto.launch(uriFoto); //abre a câmera
            }
        });
        btnGps.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //checar se tenho a permissão de localização
                if(ActivityCompat.checkSelfPermission(Viagens.this,
                        Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED){
                    ActivityCompat.requestPermissions(Viagens.this, new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION}, PERMISSION_REQUEST);
                }else{
                    pegarLocalizacao();
                }
            }
        });
        btnModificar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //o trim() remove os espaços em branco do início e do fim
                String local = txtLocalViagem.getText().toString().trim();
                String observacoes = txtObservacoesViagem.getText().toString().trim();
                if(local.isEmpty()){
                    txtLocalViagem.setError("Digite o local visitado");
                    txtLocalViagem.requestFocus();
                    return; //mato a execução do metodo
                }
                if(observacoes.isEmpty()){
                    txtObservacoesViagem.setError("Digite uma observação");
                    txtObservacoesViagem.requestFocus();
                    return; //mato a execução do metodo
                }
                viagemModel.setLocal(local);
                viagemModel.setObservacoes(observacoes);
                if(btnModificar.getText().toString().toUpperCase().equals("CADASTRAR")){
                    viagemDAO.salvarViagem(viagemModel);
                    Toast.makeText(Viagens.this, "Viagem salva!", Toast.LENGTH_SHORT).show();
                }else{
                    viagemDAO.alterarViagem(viagemModel);
                    Toast.makeText(Viagens.this, "Viagem atualizada!", Toast.LENGTH_SHORT).show();
                }
                viagemDAO.close();
                finish();
            }
        });

    }

    public void mostrarFoto(String caminho){
        if(caminho == null || caminho.isEmpty()){
            return; //mato a execução do metodo
        }
        BitmapFactory.Options opcoes = new BitmapFactory.Options();
        opcoes.inSampleSize = 4; //diminui a foto para não pesar na memória
        Bitmap foto = BitmapFactory.decodeFile(caminho, opcoes);
        if(foto == null){
            return; //mato a execução do metodo
        }
        try{
            //a câmera guarda a rotação da foto dentro do arquivo
            ExifInterface exif = new ExifInterface(caminho);
            int orientacao = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL);
            int graus = 0;
            if(orientacao == ExifInterface.ORIENTATION_ROTATE_90){
                graus = 90;
            }else if(orientacao == ExifInterface.ORIENTATION_ROTATE_180){
                graus = 180;
            }else if(orientacao == ExifInterface.ORIENTATION_ROTATE_270){
                graus = 270;
            }
            if(graus != 0){
                Matrix matrix = new Matrix();
                matrix.postRotate(graus);
                foto = Bitmap.createBitmap(foto, 0, 0,
                        foto.getWidth(), foto.getHeight(), matrix, true);
            }
        }catch (Exception e){
            //se não conseguir ler a rotação, mostra a foto do jeito que está
        }
        imgFoto.setImageBitmap(foto);
    }

    public void pegarLocalizacao(){
        if(ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED){
            return; //mato a execução do metodo
        }
        if(!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)){
            Toast.makeText(this, "Ative o GPS do aparelho", Toast.LENGTH_SHORT).show();
            return; //mato a execução do metodo
        }
        txtLocalizacao.setText("Buscando localização...");
        //pede a posição para o GPS (0, 0 = sem limite de tempo e de distância)
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, this);
    }

    public void mostrarLocalizacao(double latitude, double longitude){
        txtLocalizacao.setText(String.format(Locale.getDefault(),
                "Latitude: %.6f\nLongitude: %.6f", latitude, longitude));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if(requestCode == PERMISSION_REQUEST){
            if(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                pegarLocalizacao();
            }else{
                Toast.makeText(this, "Permissão de localização negada",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        viagemModel.setLatitude(location.getLatitude());
        viagemModel.setLongitude(location.getLongitude());
        mostrarLocalizacao(location.getLatitude(), location.getLongitude());
        locationManager.removeUpdates(this); //já peguei a posição, paro de procurar
    }

    @Override
    protected void onPause() {
        super.onPause();
        locationManager.removeUpdates(this);
    }
}