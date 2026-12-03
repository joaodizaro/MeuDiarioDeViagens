package br.edu.uemg.meudiariodeviagens.Model;

import java.io.Serializable;

public class ViagemModel implements Serializable {

    private Long id;
    private String local;
    private String observacoes;
    private String data;
    private double latitude;
    private double longitude;
    private String caminhoFoto;

    public ViagemModel(Long id, String local, String observacoes, String data,
                       double latitude, double longitude, String caminhoFoto) {
        this.id = id;
        this.local = local;
        this.observacoes = observacoes;
        this.data = data;
        this.latitude = latitude;
        this.longitude = longitude;
        this.caminhoFoto = caminhoFoto;
    }
    public ViagemModel() {} //construtor vazio

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getCaminhoFoto() {
        return caminhoFoto;
    }

    public void setCaminhoFoto(String caminhoFoto) {
        this.caminhoFoto = caminhoFoto;
    }

    //é o que aparece escrito em cada item da lista
    @Override
    public String toString() {
        String info = local + "\n" + data;
        if(latitude != 0 || longitude != 0){
            info += "  •  GPS";
        }
        if(caminhoFoto != null && !caminhoFoto.isEmpty()){
            info += "  •  Foto";
        }
        return info;
    }
}