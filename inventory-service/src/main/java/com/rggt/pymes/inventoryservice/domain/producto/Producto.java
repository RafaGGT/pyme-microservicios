package com.rggt.pymes.inventoryservice.domain.producto;

import com.rggt.pymes.inventoryservice.domain.categoria.Categoria;
import com.rggt.pymes.inventoryservice.domain.producto.dto.ModificarProductoDTO;
import com.rggt.pymes.inventoryservice.domain.producto.dto.RegistrarProductoDTO;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    private String descripcion;

    @Column(nullable = false, unique = true)
    private String sku;

    @Column(nullable = false)
    private BigDecimal precioCosto;

    @Column(nullable = false)
    private BigDecimal precioVenta;

    @Column(nullable = false)
    private int stockActual;

    @Column(nullable = false)
    private int stockMinimo;

    private String proveedor;

    @Column(nullable = false)
    private boolean activo = true;

    // Varios productos pueden pertenecer a una misma categoría.
    // FetchType.LAZY: no trae la categoría completa de la BD hasta que
    // alguien realmente llame a getCategoria() -- evita cargar datos de más
    // cada vez que traes una lista de productos.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    // Constructor: arma un Producto nuevo a partir del DTO de registro.
// stockActual siempre arranca en 0 -- el stock inicial entra como un
// MovimientoStock de tipo ENTRADA, no como un número que el cliente
// escribe directo al crear el producto.
    public Producto(RegistrarProductoDTO datos, Categoria categoria) {
        this.nombre = datos.nombre();
        this.descripcion = datos.descripcion();
        this.sku = datos.sku();
        this.precioCosto = datos.precioCosto();
        this.precioVenta = datos.precioVenta();
        this.stockActual = 0;
        this.stockMinimo = datos.stockMinimo();
        this.proveedor = datos.proveedor();
        this.activo = true;
        this.categoria = categoria;
    }

    // Actualización parcial: solo pisa los campos que vengan no-nulos en el DTO.
// No incluye sku (id de negocio, no editable) ni categoria (esa se resuelve
// aparte en el controller, porque requiere buscarla en categoriaRepository).
    public void actualizarDatos(ModificarProductoDTO datos) {
        if (datos.nombre() != null) {
            this.nombre = datos.nombre();
        }
        if (datos.descripcion() != null) {
            this.descripcion = datos.descripcion();
        }
        if (datos.precioCosto() != null) {
            this.precioCosto = datos.precioCosto();
        }
        if (datos.precioVenta() != null) {
            this.precioVenta = datos.precioVenta();
        }
        if (datos.stockMinimo() != null) {
            this.stockMinimo = datos.stockMinimo();
        }
        if (datos.proveedor() != null) {
            this.proveedor = datos.proveedor();
        }
    }
}
