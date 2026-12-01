package br.edu.uemg.meudiariodeviagens.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

import br.edu.uemg.meudiariodeviagens.Model.ViagemModel;

public class ViagemDAO extends SQLiteOpenHelper {
    private static final String DATABASE = "diarioviagens";
    private static final int VERSION = 1;
    public String msmErro = "";
    public ViagemDAO(Context context){
        super(context, DATABASE, null, VERSION);
        msmErro = "";
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        //latitude, longitude e caminhofoto já ficam prontas para usar depois
        String sql = "CREATE TABLE viagens(" +
                "id          INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "local       TEXT    NOT NULL, " +
                "observacoes TEXT    NOT NULL, " +
                "data        TEXT    NOT NULL, " +
                "latitude    REAL    NOT NULL DEFAULT 0, " +
                "longitude   REAL    NOT NULL DEFAULT 0, " +
                "caminhofoto TEXT    NOT NULL DEFAULT '');";
        sqLiteDatabase.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion) {
        if(oldVersion != newVersion){
            String sql = "DROP TABLE IF EXISTS viagens";
            sqLiteDatabase.execSQL(sql);
            onCreate(sqLiteDatabase);
        }
    }

    public boolean salvarViagem(ViagemModel viagemModel){
        try{
            ContentValues values = new ContentValues();
            values.put("local", viagemModel.getLocal());
            values.put("observacoes", viagemModel.getObservacoes());
            values.put("data", viagemModel.getData());
            values.put("latitude", viagemModel.getLatitude());
            values.put("longitude", viagemModel.getLongitude());
            values.put("caminhofoto", viagemModel.getCaminhoFoto());
            getWritableDatabase().insert("viagens", null, values);
            return true;
        }catch (Exception e){
            msmErro = e.getMessage();
            return false;
        }
    }

    public boolean alterarViagem(ViagemModel viagemModel){
        try{
            ContentValues values = new ContentValues();
            values.put("local", viagemModel.getLocal());
            values.put("observacoes", viagemModel.getObservacoes());
            values.put("data", viagemModel.getData());
            values.put("latitude", viagemModel.getLatitude());
            values.put("longitude", viagemModel.getLongitude());
            values.put("caminhofoto", viagemModel.getCaminhoFoto());
            //o id diz qual registro vai ser alterado
            String[] args = {viagemModel.getId().toString()};
            getWritableDatabase().update("viagens", values, "id=?", args);
            return true;
        }catch (Exception e){
            msmErro = e.getMessage();
            return false;
        }
    }

    public boolean deletarViagem(ViagemModel viagemModel){
        try{
            String[] args = {viagemModel.getId().toString()};
            getWritableDatabase().delete("viagens", "id=?", args);
            return true;
        }catch (Exception e){
            msmErro = e.getMessage();
            return false;
        }
    }

    //retornar a lista de viagens (mais recentes primeiro)
    public ArrayList<ViagemModel> listarViagens(){
        String[] colunas = {"id", "local", "observacoes", "data",
                "latitude", "longitude", "caminhofoto"};
        Cursor cursor = getWritableDatabase().query("viagens", colunas,
                null, null, null, null, "id DESC");
        ArrayList<ViagemModel> resposta = new ArrayList<>();
        while(cursor.moveToNext()){
            ViagemModel v = new ViagemModel();
            v.setId(cursor.getLong(0));
            v.setLocal(cursor.getString(1));
            v.setObservacoes(cursor.getString(2));
            v.setData(cursor.getString(3));
            v.setLatitude(cursor.getDouble(4));
            v.setLongitude(cursor.getDouble(5));
            v.setCaminhoFoto(cursor.getString(6));
            resposta.add(v);
        }
        cursor.close();
        return resposta;
    }
}