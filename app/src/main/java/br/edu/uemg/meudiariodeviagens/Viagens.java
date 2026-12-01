package br.edu.uemg.meudiariodeviagens;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import br.edu.uemg.meudiariodeviagens.DAO.ViagemDAO;
import br.edu.uemg.meudiariodeviagens.Model.ViagemModel;

public class Viagens extends AppCompatActivity {

    EditText txtLocalViagem;
    EditText txtObservacoesViagem;
    Button btnModificar;

    ViagemModel viagemModel, editarViagemModel;
    ViagemDAO viagemDAO;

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
        //agora defino se é para salvar ou alterar
        if(editarViagemModel != null){
            //alterar
            btnModificar.setText("Atualizar");
            txtLocalViagem.setText(editarViagemModel.getLocal());
            txtObservacoesViagem.setText(editarViagemModel.getObservacoes());
            //copio o objeto inteiro para não perder data, foto e GPS
            viagemModel = editarViagemModel;
        }else{
            //salvar
            btnModificar.setText("Cadastrar");
            //a data de hoje entra automaticamente
            SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            viagemModel.setData(formato.format(new Date()));
            viagemModel.setCaminhoFoto("");
        }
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
}