package com.comparticar.api.model;

import com.comparticar.api.model.enums.TipoVistoria;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "vistoria")
public class Vistoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reserva_id", nullable = false)
    private Reserva reserva;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoVistoria tipo;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora = LocalDateTime.now();

    @Column(nullable = false)
    private int quilometragem;

    @Column(name = "nivel_combustivel", nullable = false, length = 40)
    private String nivelCombustivel;

    @Column(length = 1000)
    private String observacoes;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Reserva getReserva() { return reserva; }
    public void setReserva(Reserva reserva) { this.reserva = reserva; }

    public TipoVistoria getTipo() { return tipo; }
    public void setTipo(TipoVistoria tipo) { this.tipo = tipo; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public int getQuilometragem() { return quilometragem; }
    public void setQuilometragem(int quilometragem) { this.quilometragem = quilometragem; }

    public String getNivelCombustivel() { return nivelCombustivel; }
    public void setNivelCombustivel(String nivelCombustivel) { this.nivelCombustivel = nivelCombustivel; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
}
