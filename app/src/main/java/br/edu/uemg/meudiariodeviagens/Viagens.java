package br.edu.uemg.meudiariodeviagens;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import android.content.Intent;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import br.edu.uemg.meudiariodeviagens.DAO.ViagemDAO;
import br.edu.uemg.meudiariodeviagens.Model.ViagemModel;

public class Viagens extends AppCompatActivity {

    EditText txtLocalViagem;
    EditText txtObservacoesViagem;
    Button btnModificar;
    Button btnFoto;
    ImageView imgFoto;
    String caminhoFotoAtual = "";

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
        btnModificar         = (Button)   findViewById(R.id.btnModificar);
        btnFoto              = (Button)   findViewById(R.id.btnFoto);
        imgFoto              = (ImageView) findViewById(R.id.imgFoto);
        //agora defino se é para salvar ou alterar
        if(editarViagemModel != null){
            //alterar
            btnModificar.setText("Atualizar");
            txtLocalViagem.setText(editarViagemModel.getLocal());
            txtObservacoesViagem.setText(editarViagemModel.getObservacoes());
            //copio o objeto inteiro para não perder data, foto e GPS
            viagemModel = editarViagemModel;
            mostrarFoto(viagemModel.getCaminhoFoto());
        }else{
            //salvar
            btnModificar.setText("Cadastrar");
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
                }else{
                    viagemDAO.alterarViagem(viagemModel);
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
        imgFoto.setImageBitmap(BitmapFactory.decodeFile(caminho, opcoes));
    }
}