package com.transaccion.fintech.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("transactions")
public class EntidadTransaccion {

    @Id
    private Long id;

    @Column("amount")
    private BigDecimal monto; // amount → monto

    @Column("commission")
    private BigDecimal comision; // commission → comisión

    @Column("created_at")
    private LocalDateTime fechaCreacion; // createdAt → fechaCreacion
}